package com.hazri.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.hazri.app.Graph
import com.hazri.app.data.Db
import com.hazri.app.data.Employee
import com.hazri.app.data.Mark
import com.hazri.app.data.Payment
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun MonthScreen(db: Db) {
    val ui = LocalUi.current
    val s = LocalStr.current
    val p = LocalPal.current
    val act = LocalAct.current
    val m = ui.month
    val thisMonth = YearMonth.now()
    val today = LocalDate.now()
    val prefix = "$m-" // "2026-12-"
    val pays = db.pay.filter { it.day.startsWith(prefix) }
    val list = db.active
    val openId = if (ui.open == "*") list.firstOrNull()?.id else ui.open

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
        item {
            NavStrip(
                title = s.monthYear(m),
                canNext = m.isBefore(thisMonth),
                onPrev = {
                    ui.month = m.minusMonths(1)
                    Graph.sounds.tick()
                },
                onNext = {
                    if (m.isBefore(thisMonth)) {
                        ui.month = m.plusMonths(1)
                        Graph.sounds.tick()
                    }
                },
            )
        }
        item {
            Row(
                Modifier.padding(horizontal = 16.dp, vertical = 4.dp).fillMaxWidth().clip(RoundedCornerShape(20.dp))
                    .background(p.band).padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Ico("cash", 36.dp, 1.8f, Color.White)
                Column {
                    Txt(s.monthTotal, 14, color = Color.White.copy(alpha = 0.88f))
                    Amount(pays.sumOf { it.amount }, 31, Color.White)
                }
            }
        }
        if (list.isEmpty()) {
            item { EmptyState(s.noEmployees) { act.openEditor(null) } }
        }
        items(list, key = { it.id }) { e ->
            val isOpen = openId == e.id
            MonthCard(e, m, db, pays.filter { it.emp == e.id }, today, isOpen) {
                ui.open = if (isOpen) null else e.id
                Graph.sounds.tick()
            }
        }
    }
}

@Composable
private fun MonthCard(
    e: Employee,
    m: YearMonth,
    db: Db,
    pays: List<Payment>,
    today: LocalDate,
    open: Boolean,
    onToggle: () -> Unit,
) {
    val p = LocalPal.current
    val s = LocalStr.current
    val days = m.lengthOfMonth()
    val marks = (1..days).map { d -> db.att[m.atDay(d).toString()]?.get(e.id) ?: Mark.NONE }
    val present = marks.count { it == Mark.PRESENT }
    val absent = marks.count { it == Mark.ABSENT }

    Column(
        Modifier.padding(horizontal = 16.dp, vertical = 5.dp).fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(p.card),
    ) {
        Row(
            Modifier.fillMaxWidth().clickable(onClick = onToggle).padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Avatar(e, 54.dp)
            Column(Modifier.weight(1f)) {
                Txt(e.name, 18, FontWeight.Medium, maxLines = 1)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Pill("check", present, p.ok, p.okT, small = true)
                    Pill("x", absent, p.no, p.noT, small = true)
                }
            }
            Amount(pays.sumOf { it.amount }, 19)
        }
        if (open) {
            // The calendar always reads left to right, 1 to 31.
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Column(Modifier.padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    (1..days).chunked(7).forEach { week ->
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            week.forEach { d ->
                                DayCell(d, marks[d - 1], m.atDay(d).isAfter(today), Modifier.weight(1f))
                            }
                            repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
            Column(Modifier.padding(12.dp)) {
                if (pays.isEmpty()) {
                    Txt(s.noneGiven, 14, color = p.mute)
                } else {
                    pays.sortedBy { it.day }.forEach { x ->
                        Divider()
                        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Txt(s.date(LocalDate.parse(x.day)), 15, modifier = Modifier.weight(1f), maxLines = 1)
                            Amount(x.amount, 16)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(day: Int, mark: Int, future: Boolean, modifier: Modifier) {
    val p = LocalPal.current
    val (bg, fg) = when (mark) {
        Mark.PRESENT -> p.ok to p.onFill
        Mark.ABSENT -> p.no to p.onFill
        else -> p.bg to p.mute
    }
    Box(
        modifier.alpha(if (future) 0.35f else 1f).aspectRatio(1f).clip(RoundedCornerShape(9.dp)).background(bg),
        contentAlignment = Alignment.Center,
    ) { Txt(day.toString(), 14, FontWeight.Medium, fg, num = true) }
}
