package org.mpc.web.ui

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.dom.Br
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Img
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import org.mpc.domain.model.AppSettings
import org.mpc.domain.model.AppThemeMode
import org.mpc.domain.model.TimetableColorMode
import org.mpc.presentation.viewModel.AppSettingsViewModel
import org.mpc.web.ui.mpc.MpcActionList
import org.mpc.web.ui.mpc.MpcCard
import org.mpc.web.ui.mpc.MpcIcon
import org.mpc.web.ui.mpc.MpcListAction
import org.mpc.web.ui.mpc.MpcRadioGroup
import org.mpc.web.ui.mpc.MpcSwitchRow

/** Compose's SettingsScreen preferences (no Portal section), Lite's 隱藏週末, then Lite's about sections. */
@Composable
internal fun SettingsContent(
    settings: AppSettings,
    viewModel: AppSettingsViewModel,
) {
    Div({ classes("sheet-body") }) {
        Div({ classes("section-label") }) { Text("外觀") }
        Div({ classes("muted") }) { Text("選擇 App 使用系統、淺色或深色配色。") }
        MpcRadioGroup(
            name = "theme",
            choices = AppThemeMode.entries,
            selected = settings.themeMode,
            label = AppThemeMode::label,
            supporting = AppThemeMode::supporting,
            onSelect = viewModel::setThemeMode,
        )
        Div({ classes("section-label") }) { Text("課表配色") }
        Div({ classes("muted") }) { Text("選擇課表中課程的配色方式。") }
        MpcRadioGroup(
            name = "colors",
            choices = TimetableColorMode.entries,
            selected = settings.timetableColorMode,
            label = TimetableColorMode::label,
            supporting = TimetableColorMode::supporting,
            onSelect = viewModel::setTimetableColorMode,
        )
        MpcSwitchRow(
            icon = "weekend",
            title = "隱藏週末",
            supporting = if (settings.hidesWeekend) "只顯示週一到週五" else "顯示整週",
            checked = settings.hidesWeekend,
            onCheckedChange = viewModel::setHidesWeekend,
        )
        LiteAboutSections()
    }
}

private fun AppThemeMode.label(): String = when (this) {
    AppThemeMode.SYSTEM -> "跟隨系統"
    AppThemeMode.LIGHT -> "淺色"
    AppThemeMode.DARK -> "深色"
}

private fun AppThemeMode.supporting(): String = when (this) {
    AppThemeMode.SYSTEM -> "使用裝置目前的外觀設定"
    AppThemeMode.LIGHT -> "固定使用淺色配色"
    AppThemeMode.DARK -> "固定使用深色配色"
}

private fun TimetableColorMode.label(): String = when (this) {
    TimetableColorMode.CATEGORY -> "依課程類別"
    TimetableColorMode.SHUFFLED -> "隨機配色"
}

private fun TimetableColorMode.supporting(): String = when (this) {
    TimetableColorMode.CATEGORY -> "依課程類別使用對應的配色。"
    TimetableColorMode.SHUFFLED -> "隨機為每門課程指定固定顏色；同一門課每次上課及畫面重繪都維持相同顏色。"
}

private class LinkTile(val icon: String, val title: String, val subtitle: String, val url: String)

/** Lite's settings sections below the preferences: 專案資訊, 追蹤…, 特別感謝 and the license footer. */
@Composable
private fun LiteAboutSections() {
    Div({ classes("settings-heading") }) { Text("專案資訊") }
    MpcCard(filled = true) {
        Div({ classes("card-body") }) {
            Div({ classes("card-title") }) {
                Span({ classes("project-name") }) {
                    Span({ classes("accent") }) { MpcIcon("info") }
                    Text("神奇松果 Lite")
                }
                Span({ classes("muted") }) { Text("v0.2.4") }
            }
            Div({ classes("muted") }) {
                Text(
                    "神奇松果是由學生社群 Google Developers on Campus NCU 正在開發中的軟體。期望能夠將零碎的校務資訊、" +
                        "分散的系統功能整合起來，為中大學生提供一個一站式的服務。目前的試行版本（Lite）提供以下功能：",
                )
            }
            listOf("定期同步最新課程資訊", "在本機儲存選課資訊，並支援與他人分享", "基本的RWD，手機電腦皆適用").forEach { item ->
                Div({ classes("status-row", "muted") }) {
                    Span({ classes("accent") }) { MpcIcon("check_circle") }
                    Text(item)
                }
            }
            // The main app's README credits the icon the same way.
            Div({ classes("status-row", "muted", "icon-credit") }) {
                Img("icons/logo.png", alt = "", attrs = { classes("credit-logo") })
                Text("應用程式圖示由吳芮葶設計")
            }
        }
    }
    LinkSection(
        "追蹤神奇松果 & GDGoC NCU",
        listOf(
            LinkTile("code", "GitHub", "追蹤神奇松果的進度或是參與開發，點個 Star 也不錯！:D", "https://github.com/magic-pinecone/magic-pinecone-lite"),
            LinkTile("photo_camera", "Instagram", "追蹤GDGoC NCU的IG，獲得最新的活動資訊！", "https://www.instagram.com/gdscncu/"),
            LinkTile("thumb_up", "Facebook", "追蹤GDGoC NCU的FB粉專，獲得最新的活動資訊！", "https://www.facebook.com/GDSCNCU"),
        ),
    )
    LinkSection(
        "特別感謝",
        listOf(
            LinkTile(
                "volunteer_activism",
                "OpenTPI（昕力資訊）",
                "與昕力資訊 OpenTPI 開放原始碼專案計畫於2025-2026年度的合作，是促成神奇松果的起點。",
                "https://tpi.dev/",
            ),
            LinkTile(
                "code",
                "Course Finder Fetcher",
                "課程資料擷取流程參考 NCU Course Finder 的 DataFetcher 專案。",
                "https://github.com/zetaraku/NCU-Course-Finder-DataFetcher-v2",
            ),
        ),
    )
    Div({ classes("license", "muted") }) {
        Text("Licensed under the MIT License")
        Br()
        Text("Copyright (c) 2026 Yu-Hsiang Lin, Yi-Chung Chang and Jing-Lun Huang")
        Br()
        Text("@GDGoC NCU")
        Br()
        Text("This project is neither affiliated nor endorsed by National Central University.")
    }
}

@Composable
private fun LinkSection(title: String, tiles: List<LinkTile>) {
    Div({ classes("settings-heading") }) { Text(title) }
    MpcCard(filled = true) {
        MpcActionList {
            tiles.forEach { tile ->
                MpcListAction(tile.title, tile.subtitle, leadingIcon = tile.icon, trailingIcon = "open_in_new", href = tile.url)
            }
        }
    }
}
