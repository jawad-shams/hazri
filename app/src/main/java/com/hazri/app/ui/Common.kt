package com.hazri.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.hazri.app.Graph
import kotlinx.coroutines.delay

/** Shakes sideways each time [key] goes up: "look here". */
@Composable
fun Modifier.shake(key: Int): Modifier {
    val off = remember { Animatable(0f) }
    LaunchedEffect(key) {
        if (key > 0) for (x in listOf(-10f, 10f, -8f, 8f, -4f, 0f)) off.animateTo(x, tween(45))
    }
    return this.offset { IntOffset(off.value.dp.roundToPx(), 0) }
}

fun Modifier.dashedBorder(color: Color, radius: Dp, width: Dp = 2.dp): Modifier = this.drawBehind {
    val w = width.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(w / 2, w / 2),
        size = Size(size.width - w, size.height - w),
        cornerRadius = CornerRadius(radius.toPx()),
        style = Stroke(width = w, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 7f))),
    )
}

@Composable
fun Ico(name: String, size: Dp = 24.dp, stroke: Float = 2f, tint: Color = LocalPal.current.ink, desc: String? = null) {
    Icon(Ic.get(name, stroke), desc, tint = tint, modifier = Modifier.size(size))
}

@Composable
fun Txt(
    text: String,
    size: Int,
    weight: FontWeight = FontWeight.Normal,
    color: Color = Color.Unspecified,
    num: Boolean = false,
    modifier: Modifier = Modifier,
    align: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    family: FontFamily? = null,
) {
    Text(
        text = text,
        modifier = modifier,
        style = ts(size, weight, color, num, family),
        textAlign = align,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
fun PageTitle(text: String) {
    Txt(text, 28, FontWeight.Bold, modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 10.dp))
}

@Composable
fun Label(text: String) {
    Txt(text, 16, FontWeight.Medium, LocalPal.current.mute, modifier = Modifier.padding(top = 22.dp, bottom = 8.dp))
}

@Composable
fun Divider(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(1.dp).background(LocalPal.current.line))
}

@Composable
fun RoundIconButton(icon: String, onClick: () -> Unit, enabled: Boolean = true, desc: String? = null) {
    val p = LocalPal.current
    Box(
        Modifier.alpha(if (enabled) 1f else 0.3f).size(54.dp).clip(CircleShape).background(p.card)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Ico(icon, 30.dp, 2.5f, p.ink, desc) }
}

/** Previous / title / next, for days and months. */
@Composable
fun NavStrip(
    title: String,
    canNext: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    below: (@Composable () -> Unit)? = null,
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RoundIconButton("chevL", onPrev, desc = "previous")
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Txt(title, 20, FontWeight.Medium, align = TextAlign.Center)
            below?.invoke()
        }
        RoundIconButton("chevR", onNext, enabled = canNext, desc = "next")
    }
}

@Composable
fun SquareBtn(
    icon: String,
    onClick: () -> Unit,
    tint: Color = LocalPal.current.ink,
    dim: Boolean = false,
    filled: Color? = null,
    desc: String? = null,
) {
    val p = LocalPal.current
    val shape = RoundedCornerShape(14.dp)
    Box(
        Modifier.alpha(if (dim) 0.35f else 1f).size(52.dp).clip(shape).background(filled ?: p.bg)
            .border(1.5.dp, filled ?: p.line, shape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Ico(icon, 24.dp, 2f, if (filled != null) p.onFill else tint, desc) }
}

@Composable
fun Pill(icon: String, count: Int, fg: Color, bg: Color, small: Boolean = false) {
    Row(
        Modifier.clip(RoundedCornerShape(50)).background(bg)
            .padding(horizontal = if (small) 8.dp else 12.dp, vertical = if (small) 2.dp else 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (small) 3.dp else 6.dp),
    ) {
        Ico(icon, if (small) 16.dp else 20.dp, 3f, fg)
        Txt(count.toString(), if (small) 15 else 19, FontWeight.Medium, fg, num = true)
    }
}

@Composable
fun LockBanner(shake: Int) {
    val p = LocalPal.current
    Row(
        Modifier.shake(shake).padding(horizontal = 16.dp, vertical = 4.dp).fillMaxWidth()
            .clip(RoundedCornerShape(14.dp)).background(p.warnB).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Ico("lock", 22.dp, 2f, p.warn)
        Txt(LocalStr.current.lockMsg, 15, FontWeight.Medium, p.warn)
    }
}

/** The big filled button (Save). [dim] shows it isn't ready, but it still responds. */
@Composable
fun BigButton(
    text: String,
    icon: String,
    bg: Color,
    fg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    dim: Boolean = false,
) {
    Row(
        modifier.alpha(if (dim) 0.45f else 1f).fillMaxWidth().heightIn(min = 66.dp).clip(RoundedCornerShape(20.dp))
            .background(bg).clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Ico(icon, 30.dp, 3f, fg)
        Spacer(Modifier.width(10.dp))
        Txt(text, 21, FontWeight.Bold, fg)
    }
}

/** A dashed button for adding things. */
@Composable
fun WideButton(text: String, icon: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val p = LocalPal.current
    Row(
        modifier.fillMaxWidth().heightIn(min = 58.dp).clip(RoundedCornerShape(16.dp)).dashedBorder(p.brand, 16.dp)
            .clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Ico(icon, 26.dp, 2f, p.brand)
        Spacer(Modifier.width(10.dp))
        Txt(text, 17, FontWeight.Medium, p.brand)
    }
}

/** A smaller button with an icon. [strong] fills it with the brand colour. */
@Composable
fun SmallBtn(
    text: String,
    icon: String,
    modifier: Modifier = Modifier,
    strong: Boolean = false,
    danger: Boolean = false,
    onClick: () -> Unit,
) {
    val p = LocalPal.current
    val shape = RoundedCornerShape(14.dp)
    val fg = when {
        strong -> p.onFill
        danger -> p.no
        else -> p.ink
    }
    Row(
        modifier.heightIn(min = 50.dp).clip(shape).background(if (strong) p.brand else p.bg)
            .border(1.5.dp, if (strong) p.brand else if (danger) p.no else p.line, shape)
            .clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Ico(icon, 22.dp, 2f, fg)
        Spacer(Modifier.width(8.dp))
        Txt(text, 15, FontWeight.Medium, fg, maxLines = 1)
    }
}

@Composable
fun SegRow(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), content = content)
}

/** One choice of a two-way switch. */
@Composable
fun RowScope.Seg(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    icon: String? = null,
    count: Int? = null,
    family: FontFamily? = null,
) {
    val p = LocalPal.current
    val shape = RoundedCornerShape(16.dp)
    val c = if (selected) p.brand else p.ink
    Row(
        Modifier.weight(1f).heightIn(min = 58.dp).clip(shape).background(p.card)
            .border(2.5.dp, if (selected) p.brand else Color.Transparent, shape)
            .clickable(onClick = onClick).padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Ico(icon, 22.dp, 2f, c)
            Spacer(Modifier.width(8.dp))
        }
        Txt(text, 16, if (selected) FontWeight.Medium else FontWeight.Normal, c, family = family, maxLines = 1)
        if (count != null) {
            Spacer(Modifier.width(8.dp))
            Box(Modifier.clip(RoundedCornerShape(50)).background(p.bg).padding(horizontal = 9.dp, vertical = 1.dp)) {
                Txt(count.toString(), 14, FontWeight.Medium, c, num = true)
            }
        }
    }
}

@Composable
fun EmptyState(text: String, icon: String = "users", onAdd: (() -> Unit)? = null) {
    val p = LocalPal.current
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Ico(icon, 52.dp, 1.6f, p.mute)
        Spacer(Modifier.size(10.dp))
        Txt(text, 16, color = p.mute, align = TextAlign.Center)
        if (onAdd != null) WideButton(LocalStr.current.addEmployee, "uplus", onAdd, Modifier.padding(top = 18.dp))
    }
}

/** The dark message strip at the top, with Undo when the action can be taken back. */
@Composable
fun ToastHost(ui: UiState, modifier: Modifier = Modifier) {
    val t = ui.toast ?: return
    val p = LocalPal.current
    val s = LocalStr.current
    LaunchedEffect(t.id) {
        delay(if (t.undo != null) 5000 else 2600)
        if (ui.toast?.id == t.id) ui.toast = null
    }
    Row(
        modifier.padding(horizontal = 16.dp, vertical = 8.dp).fillMaxWidth().clip(RoundedCornerShape(18.dp))
            .background(p.ink).padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Txt(t.text, 16, color = p.bg, modifier = Modifier.weight(1f).padding(vertical = 6.dp))
        val undo = t.undo
        if (undo != null) {
            Box(
                Modifier.clip(RoundedCornerShape(12.dp)).background(p.bg).clickable {
                    ui.toast = null
                    undo()
                    Graph.sounds.tick()
                }.padding(horizontal = 14.dp, vertical = 10.dp),
            ) { Txt(s.undo, 16, FontWeight.Medium) }
        }
    }
}

/** A panel that slides up from the bottom over a dark backdrop. */
@Composable
fun Sheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val p = LocalPal.current
    BackHandler(onBack = onDismiss)
    Box(
        Modifier.fillMaxSize().background(Color(0x8C040712))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss),
    ) {
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)).background(p.bg)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                .navigationBarsPadding().imePadding()
                .verticalScroll(rememberScrollState()).padding(16.dp),
            content = content,
        )
    }
}

@Composable
fun SheetHead(title: String, onClose: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Txt(title, 23, FontWeight.Bold, modifier = Modifier.weight(1f))
        SquareBtn("x", onClose, desc = LocalStr.current.close)
    }
}
