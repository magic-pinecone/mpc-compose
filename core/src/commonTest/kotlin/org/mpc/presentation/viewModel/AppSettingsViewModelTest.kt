package org.mpc.presentation.viewModel

import de.infix.testBalloon.framework.core.testSuite
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.mpc.domain.model.AppSettings
import org.mpc.domain.model.AppThemeMode
import org.mpc.domain.model.PortalAuthenticationMode
import org.mpc.domain.model.TimetableColorMode
import org.mpc.domain.repository.AppSettingsRepository
import org.mpc.domain.repository.SettingsWriteException
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private class FakeSettingsRepository : AppSettingsRepository {
    override val settings = MutableStateFlow(AppSettings())
    var failWrites = false

    override suspend fun setThemeMode(themeMode: AppThemeMode) = write { copy(themeMode = themeMode) }

    override suspend fun setPortalAuthenticationMode(authenticationMode: PortalAuthenticationMode) = write { copy(portalAuthenticationMode = authenticationMode) }

    override suspend fun setTimetableColorMode(colorMode: TimetableColorMode) = write { copy(timetableColorMode = colorMode) }

    override suspend fun setHidesWeekend(hidesWeekend: Boolean) = write { copy(hidesWeekend = hidesWeekend) }

    private fun write(change: AppSettings.() -> AppSettings) {
        if (failWrites) throw SettingsWriteException(IllegalStateException("storage full"))
        settings.value = settings.value.change()
    }
}

private fun settingsTest(body: suspend TestScope.(AppSettingsViewModel, FakeSettingsRepository) -> Unit) = runTest {
    Dispatchers.setMain(StandardTestDispatcher(testScheduler))
    try {
        val repository = FakeSettingsRepository()
        body(AppSettingsViewModel(repository), repository)
    } finally {
        Dispatchers.resetMain()
    }
}

val appSettingsViewModelTests by testSuite {
    test("a stored setting shows up in the settings") {
        settingsTest { viewModel, _ ->
            viewModel.setThemeMode(AppThemeMode.DARK)
            testScheduler.advanceUntilIdle()
            assertEquals(AppThemeMode.DARK, viewModel.settings.value.themeMode)
            assertFalse(viewModel.settingsWriteFailed.value)
        }
    }

    test("a failed write is reported until a later write succeeds") {
        settingsTest { viewModel, repository ->
            repository.failWrites = true
            viewModel.setTimetableColorMode(TimetableColorMode.SHUFFLED)
            testScheduler.advanceUntilIdle()
            assertTrue(viewModel.settingsWriteFailed.value)
            assertEquals(TimetableColorMode.CATEGORY, viewModel.settings.value.timetableColorMode)

            repository.failWrites = false
            viewModel.setTimetableColorMode(TimetableColorMode.SHUFFLED)
            testScheduler.advanceUntilIdle()
            assertFalse(viewModel.settingsWriteFailed.value)
            assertEquals(TimetableColorMode.SHUFFLED, viewModel.settings.value.timetableColorMode)
        }
    }
}
