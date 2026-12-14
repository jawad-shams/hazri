package com.hazri.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hazri.app.BuildConfig
import com.hazri.app.data.Db
import com.hazri.app.data.Settings

@Composable
fun SettingsScreen(db: Db, st: Settings) {
    val s = LocalStr.current
    val p = LocalPal.current
    val act = LocalAct.current
    val dark = st.dark ?: isSystemInDarkTheme()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
        PageTitle(s.settings)
        Column(Modifier.padding(horizontal = 16.dp)) {
            Label(s.language)
            SegRow {
                Seg("اردو", s.isUrdu, { act.setLang("ur") }, family = Nastaliq)
                Seg("English", !s.isUrdu, { act.setLang("en") }, family = Rubik)
            }
            Label(s.look)
            SegRow {
                Seg(s.light, !dark, { act.setDark(false) }, icon = "sun")
                Seg(s.dark, dark, { act.setDark(true) }, icon = "moon")
            }
            Label(s.sound)
            SegRow {
                Seg(s.on, st.sound, { act.setSound(true) }, icon = "volume")
                Seg(s.off, !st.sound, { act.setSound(false) }, icon = "mute")
            }
            Label(s.pastDays)
            SegRow {
                Seg(s.locked, !st.allowPast, { act.setAllowPast(false) }, icon = "lock")
                Seg(s.allowed, st.allowPast, { act.setAllowPast(true) }, icon = "lockOpen")
            }
            Txt(s.pastHelp, 14, color = p.mute, modifier = Modifier.padding(top = 6.dp))

            Label(s.extraButtons)
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                db.buttons.forEach { v ->
                    Row(
                        Modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(12.dp)).background(CustomNote)
                            .padding(start = 14.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Txt(fmtNum(v), 19, FontWeight.Medium, Color.White, num = true)
                        Box(
                            Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).clickable { act.removeButton(v) },
                            contentAlignment = Alignment.Center,
                        ) { Ico("x", 18.dp, 2.6f, Color.White, s.delete) }
                    }
                }
                SmallBtn(s.addButton, "plus") { act.openPin() }
            }

            Label(s.drive)
            DriveCard(st)
            Txt(s.phoneBackup, 14, color = p.mute, modifier = Modifier.padding(top = 10.dp))
            Txt("Hazri " + BuildConfig.VERSION_NAME, 13, color = p.mute, num = true, modifier = Modifier.padding(top = 18.dp))
        }
    }
}
