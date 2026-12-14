package com.hazri.app.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hazri.app.Graph
import com.hazri.app.data.Db
import com.hazri.app.data.Settings

@Composable
fun HazriRoot() {
    val settings by Graph.prefs.state.collectAsStateWithLifecycle()
    val db by Graph.store.db.collectAsStateWithLifecycle()
    val dark = settings.dark ?: isSystemInDarkTheme()
    val s: Str = if (settings.lang == "ur") UrStr else EnStr
    val p = if (dark) DarkPal else LightPal
    val ui = remember { UiState() }
    val act = remember { Actions(ui) }

    val view = LocalView.current
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = !dark
        }
    }

    CompositionLocalProvider(
        LocalPal provides p,
        LocalStr provides s,
        LocalUi provides ui,
        LocalAct provides act,
        LocalLayoutDirection provides if (s.isUrdu) LayoutDirection.Rtl else LayoutDirection.Ltr,
    ) {
        val scheme = if (dark) {
            darkColorScheme(primary = p.brand, background = p.bg, surface = p.bg)
        } else {
            lightColorScheme(primary = p.brand, background = p.bg, surface = p.bg)
        }
        MaterialTheme(colorScheme = scheme) {
            Box(Modifier.fillMaxSize().background(p.bg)) {
                if (settings.lang == null) LanguagePicker() else MainShell(db, settings)
            }
        }
    }
}

@Composable
fun MainShell(db: Db, st: Settings) {
    val ui = LocalUi.current
    val act = LocalAct.current
    BackHandler(enabled = ui.tab != Tab.ATT && ui.editor == null && ui.keypad == null) { act.switchTab(Tab.ATT) }
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Header(st)
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (ui.tab) {
                    Tab.ATT -> AttendanceScreen(db, st)
                    Tab.MONEY -> MoneyScreen(db, st)
                    Tab.MONTH -> MonthScreen(db)
                    Tab.STAFF -> StaffScreen(db)
                    Tab.SET -> SettingsScreen(db, st)
                }
                ToastHost(ui, Modifier.align(Alignment.TopCenter))
            }
            BottomNav()
        }
        ui.editor?.let { EditorSheet(it) }
        if (ui.keypad != null) KeypadSheet()
    }
}

@Composable
fun Logo(size: Dp) {
    val p = LocalPal.current
    Box(
        Modifier.size(size).clip(RoundedCornerShape(size * 0.3f)).background(Color.White),
        contentAlignment = Alignment.Center,
    ) { Ico("check", size * 0.62f, 3.2f, p.band) }
}

@Composable
private fun HeaderBtn(onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        Modifier.heightIn(min = 46.dp).widthIn(min = 46.dp).clip(RoundedCornerShape(13.dp))
            .background(Color.White.copy(alpha = 0.16f)).clickable(onClick = onClick).padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
fun Header(st: Settings) {
    val p = LocalPal.current
    val s = LocalStr.current
    val act = LocalAct.current
    val dark = st.dark ?: isSystemInDarkTheme()
    Row(
        Modifier.fillMaxWidth().background(p.band).statusBarsPadding()
            .padding(start = 16.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Logo(42.dp)
        Txt(s.app, 25, FontWeight.Bold, Color.White, modifier = Modifier.weight(1f), maxLines = 1)
        HeaderBtn({ act.setLang(if (s.isUrdu) "en" else "ur") }) {
            Txt(
                if (s.isUrdu) "EN" else "اردو", 17, FontWeight.Medium, Color.White,
                family = if (s.isUrdu) Rubik else Nastaliq,
            )
        }
        HeaderBtn({ act.setDark(!dark) }) { Ico(if (dark) "sun" else "moon", 24.dp, 2f, Color.White, s.look) }
    }
}

@Composable
fun BottomNav() {
    val p = LocalPal.current
    val s = LocalStr.current
    val ui = LocalUi.current
    val act = LocalAct.current
    val items = listOf(
        Triple(Tab.ATT, "cal", s.navAtt),
        Triple(Tab.MONEY, "cash", s.navMoney),
        Triple(Tab.MONTH, "chart", s.navMonth),
        Triple(Tab.STAFF, "users", s.navStaff),
        Triple(Tab.SET, "adj", s.navSet),
    )
    Column(Modifier.fillMaxWidth().background(p.bg)) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(p.line))
        Row(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            items.forEach { (tab, icon, label) ->
                val on = ui.tab == tab
                val c = if (on) p.brand else p.mute
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(if (on) p.tab else Color.Transparent)
                        .clickable { act.switchTab(tab) }.padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Ico(icon, 26.dp, 2f, c, label)
                    Txt(label, if (s.isUrdu) 13 else 12, if (on) FontWeight.Medium else FontWeight.Normal, c, maxLines = 1)
                }
            }
        }
    }
}

/** First start: choose Urdu or English with two big buttons. */
@Composable
fun LanguagePicker() {
    val p = LocalPal.current
    val act = LocalAct.current
    Column(
        Modifier.fillMaxSize().background(p.band).systemBarsPadding().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically),
    ) {
        Logo(96.dp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Txt("حاضری", 36, FontWeight.Bold, Color.White, family = Nastaliq)
            Txt("  ·  Hazri", 36, FontWeight.Bold, Color.White, family = Rubik)
        }
        PickButton("اردو", Nastaliq) { act.setLang("ur") }
        PickButton("English", Rubik) { act.setLang("en") }
    }
}

@Composable
private fun PickButton(text: String, family: FontFamily, onClick: () -> Unit) {
    Box(
        Modifier.widthIn(max = 320.dp).fillMaxWidth().heightIn(min = 78.dp).clip(RoundedCornerShape(22.dp))
            .background(Color.White).clickable(onClick = onClick).padding(8.dp),
        contentAlignment = Alignment.Center,
    ) { Txt(text, 28, FontWeight.Bold, Color(0xFF1A2775), family = family) }
}
