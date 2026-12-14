package com.hazri.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.auth.api.identity.Identity
import com.hazri.app.Graph
import com.hazri.app.backup.DriveBackup
import com.hazri.app.backup.RestoreResult
import com.hazri.app.data.Settings
import kotlinx.coroutines.launch

/**
 * Returns a function that opens Google's account and Drive permission screen. When the owner
 * agrees, [onToken] gets an access token. Problems show as a message.
 */
@Composable
fun rememberGoogleSignIn(onToken: suspend (String) -> Unit): () -> Unit {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val ui = LocalUi.current
    val s = LocalStr.current
    val callback by rememberUpdatedState(onToken)
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { res ->
        try {
            val r = Identity.getAuthorizationClient(ctx).getAuthorizationResultFromIntent(res.data)
            val token = r.accessToken
            if (token != null) scope.launch { callback(token) } else ui.toast = ToastMsg(s.err("cancelled"))
        } catch (e: Exception) {
            ui.toast = ToastMsg(s.err(DriveBackup.code(e)))
        }
    }
    return {
        Identity.getAuthorizationClient(ctx)
            .authorize(DriveBackup.request(null))
            .addOnSuccessListener { r ->
                val pending = r.pendingIntent
                if (r.hasResolution() && pending != null) {
                    launcher.launch(IntentSenderRequest.Builder(pending.intentSender).build())
                } else {
                    val token = r.accessToken
                    if (token != null) scope.launch { callback(token) }
                }
            }
            .addOnFailureListener { e -> ui.toast = ToastMsg(s.err(DriveBackup.code(e))) }
    }
}

private fun statusLine(st: Settings, busy: Boolean, s: Str): String = when {
    busy -> s.working
    st.driveStatus.isNotEmpty() -> s.err(st.driveStatus)
    st.driveLastMs > 0 -> s.lastBackup(s.whenMs(st.driveLastMs))
    else -> s.noBackupYet
}

/** Settings › Google Drive backup. */
@Composable
fun DriveCard(st: Settings) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val s = LocalStr.current
    val p = LocalPal.current
    val ui = LocalUi.current
    val busy by DriveBackup.busy.collectAsStateWithLifecycle()
    val signIn = rememberGoogleSignIn { token ->
        try {
            val email = DriveBackup.connect(ctx, token)
            Graph.sounds.ok()
            ui.toast = ToastMsg(s.connectedAs(email))
        } catch (e: Exception) {
            ui.toast = ToastMsg(s.err(DriveBackup.code(e)))
        }
    }

    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(p.card).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (st.driveEmail.isEmpty()) {
            Txt(s.driveIntro, 15)
            BigButton(s.connectDrive, "cloudUp", p.brand, p.onFill, signIn)
        } else {
            Txt(s.connectedAs(st.driveEmail), 16, FontWeight.Medium, maxLines = 1)
            Txt(statusLine(st, busy, s), 14, color = if (st.driveStatus.isNotEmpty() && !busy) p.no else p.mute)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SmallBtn(s.backupNow, "cloudUp", Modifier.weight(1f), strong = true) {
                    ui.restoreArm = false
                    scope.launch {
                        when (DriveBackup.backup(ctx)) {
                            DriveBackup.Outcome.OK -> {
                                Graph.sounds.ok()
                                ui.toast = ToastMsg(s.backedUp)
                            }
                            DriveBackup.Outcome.NOTHING -> ui.toast = ToastMsg(s.nothingToBackUp)
                            DriveBackup.Outcome.SIGN_IN -> signIn()
                            DriveBackup.Outcome.RETRY -> ui.toast = ToastMsg(s.notBackedUp)
                        }
                    }
                }
                SmallBtn(s.restoreBackup, "cloudDown", Modifier.weight(1f), danger = ui.restoreArm) {
                    if (!ui.restoreArm) {
                        ui.restoreArm = true
                        Graph.sounds.err()
                    } else {
                        ui.restoreArm = false
                        scope.launch {
                            val r = DriveBackup.restoreLatest(ctx)
                            if (r is RestoreResult.Done) {
                                ui.sel = null
                                ui.cur.clear()
                                ui.open = "*"
                                Graph.sounds.ok()
                            }
                            ui.toast = ToastMsg(s.restoreResult(r))
                        }
                    }
                }
            }
            if (ui.restoreArm) Txt(s.restoreConfirm, 14, FontWeight.Medium, p.no)
            if (st.driveStatus == "signin" || st.driveStatus == "setup") {
                SmallBtn(s.connectAgain, "refresh", Modifier.fillMaxWidth(), strong = true, onClick = signIn)
            }
            SmallBtn(s.disconnect, "logout", Modifier.fillMaxWidth().padding(top = 2.dp)) {
                DriveBackup.signOut(ctx)
                ui.restoreArm = false
                ui.toast = ToastMsg(s.disconnected)
            }
        }
    }
}
