package com.hazri.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hazri.app.data.Db
import com.hazri.app.data.Employee
import com.hazri.app.data.Payment
import com.hazri.app.data.Settings
import java.time.LocalDate

/** An amount: "Rs 1,200" in English, "1,200 روپے" in Urdu. */
@Composable
fun Amount(v: Int, size: Int, color: Color = Color.Unspecified, weight: FontWeight = FontWeight.Bold) {
    val s = LocalStr.current
    val text = buildAnnotatedString {
        if (s.isUrdu) {
            append(fmtNum(v))
            append(" ")
            withStyle(SpanStyle(fontFamily = Nastaliq, fontSize = (size * 0.55f).sp, fontWeight = FontWeight.Medium)) { append("روپے") }
        } else {
            withStyle(SpanStyle(fontSize = (size * 0.6f).sp, fontWeight = FontWeight.Medium)) { append("Rs ") }
            append(fmtNum(v))
        }
    }
    val base = ts(size, weight, color, num = true)
    Text(text, style = if (s.isUrdu) base.copy(lineHeight = (size * 1.6f).sp, textDirection = androidx.compose.ui.text.style.TextDirection.Rtl) else base, maxLines = 1)
}

@Composable
fun MoneyScreen(db: Db, st: Settings) {
    val ui = LocalUi.current
    val s = LocalStr.current
    val p = LocalPal.current
    val act = LocalAct.current
    val today = LocalDate.now()
    val k = ui.day.toString()
    val locked = !st.allowPast && ui.day.isBefore(today)
    val list = db.active
    val sum = ui.cur.sum()
    val pays = db.pay.filter { it.day == k }.sortedByDescending { it.minute }
    val byId = db.employees.associateBy { it.id }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
        item { DayStrip(ui.day, today) }
        if (list.isEmpty()) {
            item { EmptyState(s.noEmployees) { act.openEditor(null) } }
        } else {
            item {
                if (locked) {
                    LockBanner(ui.shakeLock)
                } else if (ui.sel == null) {
                    Row(
                        Modifier.shake(ui.shakeWorkers).padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Ico("point", 20.dp, 2.5f, p.brand)
                        Txt(s.pickFirst, 15, FontWeight.Medium, p.brand)
                    }
                }
            }
            item {
                LazyRow(
                    Modifier.shake(ui.shakeWorkers),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(list, key = { it.id }) { e -> WorkerTile(e, ui.sel == e.id) { act.select(e, s) } }
                }
            }
            item { TotalBox(sum) }
            item { NotesGrid(db.buttons, locked) }
            item {
                BigButton(
                    s.save, "check", p.ok, p.onFill, { act.savePay(s) },
                    Modifier.padding(horizontal = 16.dp),
                    dim = locked || ui.sel == null || sum == 0,
                )
            }
            item {
                Txt(
                    s.given, 16, FontWeight.Medium, p.mute,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 22.dp, bottom = 4.dp),
                )
            }
            if (pays.isEmpty()) {
                item { Txt(s.noneGiven, 14, color = p.mute, modifier = Modifier.padding(horizontal = 16.dp)) }
            }
            items(pays, key = { it.id }) { pay -> PayRow(pay, byId[pay.emp]) { act.deletePay(pay, s) } }
        }
    }
}

@Composable
private fun WorkerTile(e: Employee, on: Boolean, onClick: () -> Unit) {
    val p = LocalPal.current
    val shape = RoundedCornerShape(18.dp)
    Column(
        Modifier.width(84.dp).clip(shape).background(if (on) p.tab else Color.Transparent)
            .border(2.5.dp, if (on) p.brand else Color.Transparent, shape)
            .clickable(onClick = onClick).padding(vertical = 6.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Avatar(e, 60.dp)
        Txt(e.name, 14, if (on) FontWeight.Medium else FontWeight.Normal, maxLines = 1)
    }
}

@Composable
private fun TotalBox(sum: Int) {
    val ui = LocalUi.current
    val p = LocalPal.current
    val s = LocalStr.current
    val act = LocalAct.current
    Row(
        Modifier.padding(horizontal = 16.dp, vertical = 6.dp).fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(p.card).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SquareBtn("undo", { act.undoTap() }, dim = ui.cur.isEmpty(), desc = s.undo)
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Amount(sum, 40)
            Txt(if (ui.cur.size > 1) ui.cur.joinToString(" + ") { fmtNum(it) } else " ", 14, color = p.mute, num = true)
        }
        SquareBtn("x", { act.clearTaps() }, dim = ui.cur.isEmpty(), desc = s.clearAmount)
    }
}

@Composable
private fun NotesGrid(custom: List<Int>, locked: Boolean) {
    val ui = LocalUi.current
    val s = LocalStr.current
    val act = LocalAct.current
    val notes = buildList<Pair<Int, Color>?> {
        addAll(NoteColors)
        custom.forEach { add(it to CustomNote) }
        add(null)
    }
    Column(
        Modifier.shake(ui.shakeNotes).alpha(if (locked) 0.35f else 1f).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        notes.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { n ->
                    if (n == null) {
                        OtherButton(Modifier.weight(1f)) { act.openOther(s) }
                    } else {
                        NoteButton(n.first, n.second, Modifier.weight(1f)) { act.tapNote(n.first, s) }
                    }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** A banknote-coloured button with the amount on it. */
@Composable
private fun NoteButton(v: Int, color: Color, modifier: Modifier, onClick: () -> Unit) {
    val s = LocalStr.current
    val ink = if (v == 5000) Color(0xFF2B1F00) else Color.White
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Box(
        modifier.height(74.dp).clip(RoundedCornerShape(10.dp)).background(color).drawBehind {
            val i = 5.dp.toPx()
            drawRoundRect(
                Color.White.copy(alpha = 0.55f),
                topLeft = Offset(i, i),
                size = Size(size.width - 2 * i, size.height - 2 * i),
                cornerRadius = CornerRadius(6.dp.toPx()),
                style = Stroke(width = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))),
            )
            drawCircle(
                Color.White.copy(alpha = 0.15f),
                radius = 18.dp.toPx(),
                center = Offset(if (rtl) -2.dp.toPx() else size.width + 2.dp.toPx(), size.height / 2),
            )
        }.clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Txt(fmtNum(v), 27, FontWeight.Bold, ink, num = true)
            Txt(s.rupees, 12, color = ink.copy(alpha = 0.9f))
        }
    }
}

@Composable
private fun OtherButton(modifier: Modifier, onClick: () -> Unit) {
    val p = LocalPal.current
    val s = LocalStr.current
    Box(
        modifier.height(74.dp).clip(RoundedCornerShape(10.dp)).dashedBorder(p.brand, 10.dp).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Ico("keypad", 26.dp, 2f, p.brand)
            Txt(s.otherAmount, 13, color = p.brand, maxLines = 1)
        }
    }
}

@Composable
private fun PayRow(pay: Payment, e: Employee?, onDelete: () -> Unit) {
    val p = LocalPal.current
    val s = LocalStr.current
    Column(Modifier.padding(horizontal = 16.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (e != null) Avatar(e, 46.dp)
            Column(Modifier.weight(1f)) {
                Amount(pay.amount, 21)
                Txt((e?.name ?: "") + " · " + s.time(pay.minute), 14, color = p.mute, maxLines = 1)
            }
            Box(
                Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).clickable(onClick = onDelete),
                contentAlignment = Alignment.Center,
            ) { Ico("trash", 26.dp, 2f, p.no, s.delete) }
        }
        Divider()
    }
}
