package com.hazri.app.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.hazri.app.Graph
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Add or edit an employee: photo (camera or gallery) or a drawn face, and a name. */
@Composable
fun EditorSheet(ed: EditorState) {
    val ctx = LocalContext.current
    val s = LocalStr.current
    val p = LocalPal.current
    val ui = LocalUi.current
    val act = LocalAct.current
    val scope = rememberCoroutineScope()
    val camUri = remember { Photos.camUri(ctx) }

    fun use(uri: Uri?) {
        if (uri == null) return
        scope.launch {
            val name = withContext(Dispatchers.IO) { Photos.save(ctx, uri) }
            if (name != null) {
                ed.photo = name
                Graph.sounds.ok()
            } else {
                ui.toast = ToastMsg(s.photoFailed)
            }
        }
    }

    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok -> if (ok) use(camUri) }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> use(uri) }

    Sheet(onDismiss = { ui.editor = null }) {
        SheetHead(if (ed.id == null) s.addEmployee else s.editEmployee) { ui.editor = null }
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Avatar(ed.photo, ed.face, 124.dp)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SmallBtn(s.camera, "camera", Modifier.weight(1f), strong = true) {
                    try {
                        camera.launch(camUri)
                    } catch (e: Exception) {
                        ui.toast = ToastMsg(s.photoFailed)
                    }
                }
                SmallBtn(s.gallery, "photo", Modifier.weight(1f)) {
                    try {
                        gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    } catch (e: Exception) {
                        ui.toast = ToastMsg(s.photoFailed)
                    }
                }
                if (ed.photo == null) {
                    SmallBtn(s.otherFace, "refresh", Modifier.weight(1f)) {
                        ed.face += 1
                        Graph.sounds.tick()
                    }
                } else {
                    SmallBtn(s.removePhoto, "x", Modifier.weight(1f)) {
                        ed.photo = null
                        Graph.sounds.tick()
                    }
                }
            }
        }
        Txt(s.name, 15, color = p.mute, modifier = Modifier.padding(top = 16.dp, bottom = 4.dp))
        val shape = RoundedCornerShape(16.dp)
        BasicTextField(
            value = ed.name,
            onValueChange = {
                ed.name = it
                ed.error = false
            },
            singleLine = true,
            textStyle = ts(21),
            cursorBrush = SolidColor(p.brand),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            modifier = Modifier.shake(ui.shakeName).fillMaxWidth().clip(shape).background(p.card)
                .border(2.dp, if (ed.error) p.no else p.line, shape).padding(horizontal = 14.dp, vertical = 12.dp),
        )
        if (ed.error) Txt(s.enterName, 14, color = p.no, modifier = Modifier.padding(top = 6.dp))
        BigButton(s.save, "check", p.ok, p.onFill, { act.saveEditor(s) }, Modifier.padding(top = 18.dp))
    }
}

/** A number pad for any other amount, or for a new money button. */
@Composable
fun KeypadSheet() {
    val ui = LocalUi.current
    val s = LocalStr.current
    val p = LocalPal.current
    val act = LocalAct.current
    val mode = ui.keypad ?: return
    Sheet(onDismiss = { ui.keypad = null }) {
        SheetHead(if (mode == KeyMode.PIN) s.addButton else s.otherAmount) { ui.keypad = null }
        Box(
            Modifier.shake(ui.shakeKeys).fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(p.card).padding(10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Txt(ui.keyValue.toIntOrNull()?.let { fmtNum(it) } ?: "0", 46, FontWeight.Bold, num = true)
        }
        Spacer(Modifier.height(12.dp))
        // Phone keypads read left to right in Urdu too.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("b", "0", "ok"),
                ).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { k -> KeyButton(k, Modifier.weight(1f)) { act.keypadPress(k, s) } }
                    }
                }
            }
        }
        if (mode == KeyMode.ADD) {
            WideButton(s.saveAsButton, "pinsq", { act.keypadPress("pin", s) }, Modifier.padding(top = 12.dp))
        }
    }
}

@Composable
private fun KeyButton(k: String, modifier: Modifier, onClick: () -> Unit) {
    val p = LocalPal.current
    Box(
        modifier.height(66.dp).clip(RoundedCornerShape(18.dp)).background(if (k == "ok") p.ok else p.card)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        when (k) {
            "b" -> Ico("back", 30.dp, 2f, p.ink, "backspace")
            "ok" -> Ico("check", 34.dp, 3.2f, p.onFill, LocalStr.current.save)
            else -> Txt(k, 30, FontWeight.Medium, num = true)
        }
    }
}

