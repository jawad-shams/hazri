package com.hazri.app.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hazri.app.Graph
import com.hazri.app.data.Db
import com.hazri.app.data.Employee
import java.time.LocalDate

/** Employees tab: the list (add, edit, delete) and the trash (restore, delete forever). */
@Composable
fun StaffScreen(db: Db) {
    val ui = LocalUi.current
    val s = LocalStr.current
    val p = LocalPal.current
    val act = LocalAct.current
    val active = db.active
    val trash = db.trash

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
        item { PageTitle(s.staff) }
        item {
            SegRow(Modifier.padding(horizontal = 16.dp)) {
                Seg(s.staff, !ui.trashView, {
                    ui.trashView = false
                    ui.purgeArm = null
                    Graph.sounds.tick()
                }, icon = "users", count = active.size)
                Seg(s.trash, ui.trashView, {
                    ui.trashView = true
                    Graph.sounds.tick()
                }, icon = "trash", count = trash.size)
            }
        }
        if (!ui.trashView) {
            items(active, key = { it.id }) { e -> StaffRow(e) }
            item { WideButton(s.addEmployee, "uplus", { act.openEditor(null) }, Modifier.padding(16.dp)) }
        } else if (trash.isEmpty()) {
            item { EmptyState(s.trashEmpty, icon = "trash") }
        } else {
            item { Txt(s.trashHelp, 14, color = p.mute, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) }
            items(trash, key = { it.id }) { e -> TrashRow(e, ui.purgeArm == e.id) }
        }
    }
}

@Composable
private fun StaffRow(e: Employee) {
    val s = LocalStr.current
    val p = LocalPal.current
    val act = LocalAct.current
    Column(Modifier.padding(horizontal = 16.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Avatar(e, 50.dp)
            Txt(e.name, 18, FontWeight.Medium, modifier = Modifier.weight(1f), maxLines = 1)
            SquareBtn("edit", { act.openEditor(e) }, desc = s.edit)
            SquareBtn("trash", { act.trash(e, s) }, tint = p.no, desc = s.delete)
        }
        Divider()
    }
}

@Composable
private fun TrashRow(e: Employee, armed: Boolean) {
    val s = LocalStr.current
    val p = LocalPal.current
    val act = LocalAct.current
    Column(Modifier.padding(horizontal = 16.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Avatar(e, 46.dp, gone = true)
            Column(Modifier.weight(1f)) {
                Txt(e.name, 18, FontWeight.Medium, maxLines = 1)
                val day = e.deletedOn?.let { runCatching { s.date(LocalDate.parse(it)) }.getOrNull() } ?: ""
                Txt("${s.deletedOn}: $day", 13, color = p.mute)
            }
            Row(
                Modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(14.dp))
                    .border(2.dp, p.brand, RoundedCornerShape(14.dp))
                    .clickable { act.restore(e, s) }.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Ico("undo", 22.dp, 2f, p.brand)
                Spacer(Modifier.width(6.dp))
                Txt(s.restore, 15, FontWeight.Medium, p.brand, maxLines = 1)
            }
            SquareBtn("trash", { act.purge(e, s) }, tint = p.no, filled = if (armed) p.no else null, desc = s.deleteForever)
        }
        if (armed) Txt(s.deleteForever2, 14, FontWeight.Medium, p.no, modifier = Modifier.padding(bottom = 8.dp))
        Divider()
    }
}
