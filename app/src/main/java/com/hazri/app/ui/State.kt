package com.hazri.app.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import com.hazri.app.Graph
import com.hazri.app.data.Db
import com.hazri.app.data.Employee
import com.hazri.app.data.Mark
import com.hazri.app.data.Payment
import com.hazri.app.data.newId
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth

enum class Tab { ATT, MONEY, MONTH, STAFF, SET }

enum class KeyMode { ADD, PIN }

data class ToastMsg(val text: String, val undo: (() -> Unit)? = null, val id: Long = System.nanoTime())

class EditorState(val id: String?, name: String, photo: String?, face: Int) {
    var name by mutableStateOf(name)
    var photo by mutableStateOf(photo)
    var face by mutableIntStateOf(face)
    var error by mutableStateOf(false)
}

/** What's on screen right now (not saved). */
class UiState {
    var tab by mutableStateOf(Tab.ATT)
    var day: LocalDate by mutableStateOf(LocalDate.now())
    var sel by mutableStateOf<String?>(null)
    val cur = mutableStateListOf<Int>()
    var month: YearMonth by mutableStateOf(YearMonth.now())
    /** Open employee in the month view; "*" means the first one. */
    var open by mutableStateOf<String?>("*")
    var trashView by mutableStateOf(false)
    var purgeArm by mutableStateOf<String?>(null)
    var restoreArm by mutableStateOf(false)
    var editor by mutableStateOf<EditorState?>(null)
    var keypad by mutableStateOf<KeyMode?>(null)
    var keyValue by mutableStateOf("")
    var toast by mutableStateOf<ToastMsg?>(null)
    var shakeWorkers by mutableIntStateOf(0)
    var shakeNotes by mutableIntStateOf(0)
    var shakeLock by mutableIntStateOf(0)
    var shakeKeys by mutableIntStateOf(0)
    var shakeName by mutableIntStateOf(0)
}

val LocalUi = staticCompositionLocalOf<UiState> { error("no UiState") }
val LocalAct = staticCompositionLocalOf<Actions> { error("no Actions") }

/** Everything a tap can do: change the records, play a sound, speak, show a message. */
class Actions(private val ui: UiState) {
    private val store get() = Graph.store
    private val sounds get() = Graph.sounds

    private fun say(text: String, s: Str) = Graph.voice.say(text, s.lang)

    fun locked(): Boolean = !Graph.prefs.now.allowPast && ui.day.isBefore(LocalDate.now())

    private fun lockFeedback(s: Str) {
        sounds.err()
        say(s.lockMsg, s)
        ui.shakeLock++
        ui.toast = ToastMsg(s.lockHelp)
    }

    private fun needWorker(s: Str) {
        sounds.err()
        say(s.pickFirst, s)
        ui.shakeWorkers++
    }

    private fun setDeleted(id: String, day: String?) = store.update { db ->
        db.copy(employees = db.employees.map { if (it.id == id) it.copy(deletedOn = day) else it })
    }

    // ------------------------------------------------------------------ attendance

    fun mark(e: Employee, v: Int, s: Str) {
        if (locked()) return lockFeedback(s)
        val k = ui.day.toString()
        var result = Mark.NONE
        store.update { db ->
            val m = db.att[k].orEmpty().toMutableMap()
            if (m[e.id] == v) m.remove(e.id) else m[e.id] = v
            result = m[e.id] ?: Mark.NONE
            db.copy(att = db.att + (k to m))
        }
        when (result) {
            Mark.PRESENT -> {
                sounds.ok(); say(s.spokenMark(e.name, true), s)
            }
            Mark.ABSENT -> {
                sounds.no(); say(s.spokenMark(e.name, false), s)
            }
            else -> sounds.tick()
        }
    }

    fun allPresent(s: Str) {
        if (locked()) return lockFeedback(s)
        val k = ui.day.toString()
        val before = store.now.att[k].orEmpty()
        store.update { db ->
            val m = before.toMutableMap()
            db.active.forEach { if (m[it.id] == null) m[it.id] = Mark.PRESENT }
            db.copy(att = db.att + (k to m))
        }
        sounds.ok()
        say(s.allPresent, s)
        ui.toast = ToastMsg(s.allPresent) { store.update { it.copy(att = it.att + (k to before)) } }
    }

    fun goDay(d: LocalDate) {
        val today = LocalDate.now()
        ui.day = if (d.isAfter(today)) today else d
        sounds.tick()
    }

    // ------------------------------------------------------------------ pocket money

    fun select(e: Employee, s: Str) {
        ui.sel = if (ui.sel == e.id) null else e.id
        sounds.tick()
        if (ui.sel != null) say(e.name, s)
    }

    fun tapNote(v: Int, s: Str) {
        if (locked()) return lockFeedback(s)
        if (ui.sel == null) return needWorker(s)
        ui.cur.add(v)
        sounds.coin()
    }

    fun openOther(s: Str) {
        if (locked()) return lockFeedback(s)
        if (ui.sel == null) return needWorker(s)
        ui.keyValue = ""
        ui.keypad = KeyMode.ADD
    }

    fun undoTap() {
        if (ui.cur.isEmpty()) return
        ui.cur.removeAt(ui.cur.lastIndex)
        sounds.tick()
    }

    fun clearTaps() {
        if (ui.cur.isEmpty()) return
        ui.cur.clear()
        sounds.tick()
    }

    fun savePay(s: Str) {
        if (locked()) return lockFeedback(s)
        val id = ui.sel ?: return needWorker(s)
        val sum = ui.cur.sum()
        if (sum <= 0) {
            sounds.err()
            ui.shakeNotes++
            return
        }
        val e = store.now.employees.firstOrNull { it.id == id } ?: return
        val t = LocalTime.now()
        val p = Payment(newId(), id, ui.day.toString(), sum, t.hour * 60 + t.minute)
        store.update { it.copy(pay = it.pay + p) }
        sounds.ok()
        say(s.spokenPay(e.name, sum), s)
        ui.cur.clear()
        ui.sel = null
        ui.toast = ToastMsg("${e.name}: ${s.amountPlain(sum)}") {
            store.update { db -> db.copy(pay = db.pay.filter { it.id != p.id }) }
        }
    }

    fun deletePay(p: Payment, s: Str) {
        if (Graph.prefs.now.allowPast.not() && LocalDate.parse(p.day).isBefore(LocalDate.now())) return lockFeedback(s)
        store.update { db -> db.copy(pay = db.pay.filter { it.id != p.id }) }
        sounds.tick()
        ui.toast = ToastMsg("${s.amountPlain(p.amount)} ${s.removed}") { store.update { it.copy(pay = it.pay + p) } }
    }

    // ------------------------------------------------------------------ keypad and money buttons

    fun openPin() {
        ui.keyValue = ""
        ui.keypad = KeyMode.PIN
    }

    fun keypadPress(k: String, s: Str) {
        when (k) {
            "b" -> ui.keyValue = ui.keyValue.dropLast(1)
            "ok", "pin" -> {
                val v = ui.keyValue.toIntOrNull() ?: 0
                if (v <= 0) {
                    sounds.err()
                    ui.shakeKeys++
                    return
                }
                if (k == "ok" && ui.keypad == KeyMode.ADD) {
                    ui.cur.add(v)
                    sounds.coin()
                    ui.keypad = null
                } else {
                    pin(v, s)
                }
                return
            }
            else -> if (ui.keyValue.length < 6 && !(ui.keyValue.isEmpty() && k == "0")) ui.keyValue += k
        }
        sounds.tick()
    }

    private fun pin(v: Int, s: Str) {
        if (NoteColors.none { it.first == v }) {
            store.update { db -> if (v in db.buttons) db else db.copy(buttons = (db.buttons + v).sorted()) }
        }
        ui.keypad = null
        sounds.ok()
        ui.toast = ToastMsg(s.saved)
    }

    fun removeButton(v: Int) {
        store.update { it.copy(buttons = it.buttons - v) }
        sounds.tick()
    }

    // ------------------------------------------------------------------ employees

    fun openEditor(e: Employee?) {
        ui.toast = null
        ui.editor = if (e == null) EditorState(null, "", null, (0..9999).random())
        else EditorState(e.id, e.name, e.photo, e.face)
    }

    fun saveEditor(s: Str) {
        val ed = ui.editor ?: return
        val name = ed.name.trim()
        if (name.isEmpty()) {
            ed.error = true
            sounds.err()
            ui.shakeName++
            return
        }
        if (ed.id == null) {
            store.update {
                it.copy(employees = it.employees + Employee(newId(), name, ed.photo, ed.face, created = System.currentTimeMillis()))
            }
        } else {
            store.update { db ->
                db.copy(employees = db.employees.map { if (it.id == ed.id) it.copy(name = name, photo = ed.photo, face = ed.face) else it })
            }
        }
        ui.editor = null
        sounds.ok()
        say(name, s)
        ui.toast = ToastMsg(s.saved)
    }

    fun trash(e: Employee, s: Str) {
        setDeleted(e.id, LocalDate.now().toString())
        if (ui.sel == e.id) ui.sel = null
        sounds.tick()
        ui.toast = ToastMsg("${e.name}: ${s.movedToTrash}") { setDeleted(e.id, null) }
    }

    fun restore(e: Employee, s: Str) {
        setDeleted(e.id, null)
        ui.purgeArm = null
        sounds.ok()
        say(e.name, s)
        ui.toast = ToastMsg("${e.name}: ${s.restored}")
    }

    /** First tap arms, second tap deletes the employee and all their records (Undo still works for a moment). */
    fun purge(e: Employee, s: Str) {
        if (ui.purgeArm != e.id) {
            ui.purgeArm = e.id
            sounds.err()
            return
        }
        val before: Db = store.now
        store.update { db ->
            db.copy(
                employees = db.employees.filter { it.id != e.id },
                att = db.att.mapValues { (_, m) -> m - e.id }.filterValues { it.isNotEmpty() },
                pay = db.pay.filter { it.emp != e.id },
            )
        }
        ui.purgeArm = null
        sounds.tick()
        ui.toast = ToastMsg("${e.name}: ${s.deletedForever}") {
            store.update { now ->
                val att = now.att.toMutableMap()
                for ((k, m) in before.att) {
                    val v = m[e.id] ?: continue
                    att[k] = att[k].orEmpty() + (e.id to v)
                }
                now.copy(employees = now.employees + e, att = att, pay = now.pay + before.pay.filter { it.emp == e.id })
            }
        }
    }

    // ------------------------------------------------------------------ settings

    fun setLang(l: String) {
        Graph.prefs.update { it.copy(lang = l) }
        sounds.tick()
        Graph.voice.say(if (l == "ur") UrStr.app else EnStr.app, l)
    }

    fun setDark(d: Boolean) {
        Graph.prefs.update { it.copy(dark = d) }
        sounds.tick()
    }

    fun setSound(on: Boolean) {
        Graph.prefs.update { it.copy(sound = on) }
        sounds.ok()
    }

    fun setAllowPast(a: Boolean) {
        Graph.prefs.update { it.copy(allowPast = a) }
        sounds.ok()
    }

    fun switchTab(t: Tab) {
        if (ui.tab == t) return
        ui.tab = t
        ui.purgeArm = null
        ui.restoreArm = false
        ui.toast = null
        sounds.tick()
    }
}
