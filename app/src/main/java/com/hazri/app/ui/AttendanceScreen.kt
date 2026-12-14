package com.hazri.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hazri.app.data.Db
import com.hazri.app.data.Employee
import com.hazri.app.data.Mark
import com.hazri.app.data.Settings
import java.time.LocalDate

/** Previous day / date / next day, with "Today" or a way back to today. */
@Composable
fun DayStrip(day: LocalDate, today: LocalDate) {
    val s = LocalStr.current
    val p = LocalPal.current
    val act = LocalAct.current
    NavStrip(
        title = s.date(day),
        canNext = day.isBefore(today),
        onPrev = { act.goDay(day.minusDays(1)) },
        onNext = { if (day.isBefore(today)) act.goDay(day.plusDays(1)) },
    ) {
        if (day == today) {
            Txt(s.today, 14, FontWeight.Medium, p.brand)
        } else {
            Txt(
                s.backToToday, 14, FontWeight.Medium, p.brand,
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { act.goDay(today) }
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            )
        }
    }
}

@Composable
fun AttendanceScreen(db: Db, st: Settings) {
    val ui = LocalUi.current
    val s = LocalStr.current
    val p = LocalPal.current
    val act = LocalAct.current
    val today = LocalDate.now()
    val marks = db.att[ui.day.toString()].orEmpty()
    val list = db.active
    val locked = !st.allowPast && ui.day.isBefore(today)
    val present = list.count { marks[it.id] == Mark.PRESENT }
    val absent = list.count { marks[it.id] == Mark.ABSENT }
    val left = list.size - present - absent

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
        item { DayStrip(ui.day, today) }
        if (list.isEmpty()) {
            item { EmptyState(s.noEmployees) { act.openEditor(null) } }
        } else {
            item {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Pill("check", present, p.ok, p.okT)
                    Pill("x", absent, p.no, p.noT)
                    Pill("dash", left, p.mute, p.card)
                }
            }
            if (left > 0 && !locked) {
                item {
                    Row(
                        Modifier.padding(horizontal = 16.dp, vertical = 6.dp).fillMaxWidth().heightIn(min = 52.dp)
                            .clip(RoundedCornerShape(14.dp)).border(2.dp, p.ok, RoundedCornerShape(14.dp))
                            .clickable { act.allPresent(s) }.padding(horizontal = 14.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Ico("checks", 24.dp, 2.5f, p.ok)
                        Txt("  " + s.allPresent, 17, FontWeight.Medium, p.ok)
                    }
                }
            }
            if (locked) item { LockBanner(ui.shakeLock) }
            items(list, key = { it.id }) { e -> EmpCard(e, marks[e.id] ?: Mark.NONE, locked) }
        }
    }
}

@Composable
private fun EmpCard(e: Employee, mark: Int, locked: Boolean) {
    val p = LocalPal.current
    val s = LocalStr.current
    val act = LocalAct.current
    val shape = RoundedCornerShape(20.dp)
    val bg = when (mark) {
        Mark.PRESENT -> p.okT
        Mark.ABSENT -> p.noT
        else -> p.card
    }
    val border = when (mark) {
        Mark.PRESENT -> p.ok
        Mark.ABSENT -> p.no
        else -> Color.Transparent
    }
    Row(
        Modifier.padding(horizontal = 16.dp, vertical = 5.dp).fillMaxWidth().clip(shape).background(bg)
            .border(2.dp, border, shape).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Avatar(e, 62.dp)
        Column(Modifier.weight(1f)) {
            Txt(e.name, 20, FontWeight.Medium, maxLines = 1)
            Txt(
                when (mark) {
                    Mark.PRESENT -> s.present
                    Mark.ABSENT -> s.absent
                    else -> s.notMarked
                },
                14,
                color = when (mark) {
                    Mark.PRESENT -> p.ok
                    Mark.ABSENT -> p.no
                    else -> p.mute
                },
                maxLines = 1,
            )
        }
        MarkButton("check", p.ok, mark == Mark.PRESENT, mark != Mark.NONE && mark != Mark.PRESENT, locked, "${e.name}: ${s.present}") {
            act.mark(e, Mark.PRESENT, s)
        }
        MarkButton("x", p.no, mark == Mark.ABSENT, mark != Mark.NONE && mark != Mark.ABSENT, locked, "${e.name}: ${s.absent}") {
            act.mark(e, Mark.ABSENT, s)
        }
    }
}

/** A big round ✓ or ✗. Filled when chosen, faded when the other one is chosen. */
@Composable
private fun MarkButton(
    icon: String,
    color: Color,
    on: Boolean,
    otherChosen: Boolean,
    locked: Boolean,
    desc: String,
    onClick: () -> Unit,
) {
    val p = LocalPal.current
    val a = when {
        on -> 1f
        locked -> 0.18f
        otherChosen -> 0.28f
        else -> 1f
    }
    Box(
        Modifier.alpha(a).size(62.dp).clip(CircleShape).background(if (on) color else Color.Transparent)
            .border(3.dp, color, CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Ico(icon, 32.dp, 3.2f, if (on) p.onFill else color, desc) }
}
