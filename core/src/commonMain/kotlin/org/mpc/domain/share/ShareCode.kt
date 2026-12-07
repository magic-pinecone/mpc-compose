package org.mpc.domain.share

import org.mpc.domain.model.CourseSerialNo

/** The most courses one Share Code can hold. */
public const val MAX_SHARED_COURSES: Int = 255

private const val SERIAL_BITS = 17
private const val COUNT_BITS = 8
private const val MAX_SERIAL = (1 shl SERIAL_BITS) - 1
private const val SERIAL_DIGITS = 5
private const val BASE62_ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz"

/**
 * The one Share Code format, shared with Lite: codes Lite has already issued must keep decoding.
 *
 * A code is a base62 number whose bits are the course count (8 bits) followed by each Serial No (17 bits each).
 * It carries no Semester; the share link does.
 */
public object ShareCode {
    /** @throws IllegalArgumentException for more than [MAX_SHARED_COURSES] courses or a Serial No that isn't a 17-bit number. */
    public fun encode(serialNos: Iterable<CourseSerialNo>): String {
        val serials = serialNos.map { parseSerialNo(it.value) }
        require(serials.size <= MAX_SHARED_COURSES) { "Only up to $MAX_SHARED_COURSES courses can be shared." }

        val bits = BooleanArray(COUNT_BITS + serials.size * SERIAL_BITS)
        writeBits(bits, 0, COUNT_BITS, serials.size)
        serials.forEachIndexed { index, serial ->
            writeBits(bits, COUNT_BITS + index * SERIAL_BITS, SERIAL_BITS, serial)
        }
        return toBase62(bits)
    }

    /** @throws IllegalArgumentException when [code] is blank, not base62, or not a valid Share Code. */
    public fun decode(code: String): List<CourseSerialNo> {
        val trimmed = code.trim()
        require(trimmed.isNotEmpty()) { "Share code cannot be empty." }
        val binary = base62ToBinary(trimmed)

        // Lite decodes by trying each count in turn; keep the same rule so every code it accepts still decodes.
        val count =
            (0..MAX_SHARED_COURSES).firstOrNull { count ->
                val bitLength = COUNT_BITS + count * SERIAL_BITS
                binary.length <= bitLength && binary.padStart(bitLength, '0').take(COUNT_BITS).toInt(radix = 2) == count
            } ?: throw IllegalArgumentException("Share code is malformed.")
        val bits = binary.padStart(COUNT_BITS + count * SERIAL_BITS, '0')
        return List(count) { index ->
            val start = COUNT_BITS + index * SERIAL_BITS
            val serial = bits.substring(start, start + SERIAL_BITS).toInt(radix = 2)
            CourseSerialNo(serial.toString().padStart(SERIAL_DIGITS, '0'))
        }
    }

    private fun parseSerialNo(serialNo: String): Int {
        val value = serialNo.trim().toIntOrNull()
        require(value != null && value in 0..MAX_SERIAL) { "Serial number must fit in $SERIAL_BITS bits: $serialNo" }
        return value
    }

    private fun writeBits(
        bits: BooleanArray,
        offset: Int,
        width: Int,
        value: Int,
    ) {
        for (bit in 0 until width) {
            bits[offset + bit] = (value shr (width - 1 - bit)) and 1 == 1
        }
    }

    /** Base62 digits of the number whose bits, most significant first, are [bits]. */
    private fun toBase62(bits: BooleanArray): String {
        val digits = mutableListOf<Int>() // least significant first
        for (bit in bits) {
            var carry = if (bit) 1 else 0
            for (index in digits.indices) {
                val doubled = digits[index] * 2 + carry
                digits[index] = doubled % BASE62_ALPHABET.length
                carry = doubled / BASE62_ALPHABET.length
            }
            if (carry > 0) digits += carry
        }
        if (digits.isEmpty()) return "0"
        return digits.asReversed().joinToString("") { BASE62_ALPHABET[it].toString() }
    }

    /** The code's value in binary, without leading zeros ("0" for zero). */
    private fun base62ToBinary(code: String): String {
        val bits = mutableListOf<Int>() // least significant first
        for (char in code) {
            var carry = BASE62_ALPHABET.indexOf(char)
            require(carry >= 0) { "Share code is not base62." }
            for (index in bits.indices) {
                val value = bits[index] * BASE62_ALPHABET.length + carry
                bits[index] = value and 1
                carry = value shr 1
            }
            while (carry > 0) {
                bits += carry and 1
                carry = carry shr 1
            }
        }
        while (bits.lastOrNull() == 0) bits.removeAt(bits.lastIndex)
        if (bits.isEmpty()) return "0"
        return bits.asReversed().joinToString("")
    }
}
