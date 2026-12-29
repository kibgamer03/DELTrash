package com.example.deltrash

import android.os.Build
import androidx.compose.animation.*
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

private const val PerPage = 4

/** Выбор палитры в стиле настроек Android: «Цвета обоев» и «Основные цвета». */
@Composable
fun ColorPicker(onPick: (dynamic: Boolean, index: Int) -> Unit) {
    val dynamicSupported = Build.VERSION.SDK_INT >= 31
    var wallpaperTab by rememberSaveable { mutableStateOf(dynamicSupported && dynamicColorsEnabled) }

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        SourceTab(L("Цвета обоев", "Wallpaper colors", "Fon rasmi ranglari"), wallpaperTab, dynamicSupported,
            Modifier.weight(1f)) { wallpaperTab = true }
        SourceTab(L("Основные цвета", "Basic colors", "Asosiy ranglar"), !wallpaperTab, true,
            Modifier.weight(1f)) { wallpaperTab = false }
    }
    if (!dynamicSupported) Text(
        L("Доступно начиная с Android 12", "Available on Android 12 and newer", "Android 12 va undan yangiroq versiyalarda mavjud"),
        Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(12.dp))

    AnimatedContent(targetState = wallpaperTab, transitionSpec = { fadeThrough() }, label = "color-source") { wallpaper ->
        Swatches(wallpaper, onPick)
    }
}

@Composable
private fun SourceTab(text: String, selected: Boolean, enabled: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val corner by animateDpAsState(if (selected) 28.dp else 16.dp, tween(250), label = "source-corner")
    Surface(
        selected = selected,
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 64.dp),
        shape = RoundedCornerShape(corner),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Box(Modifier.padding(12.dp), contentAlignment = Alignment.Center) {
            Text(text, style = MaterialTheme.typography.titleSmall,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

@Composable
private fun Swatches(wallpaper: Boolean, onPick: (Boolean, Int) -> Unit) {
    val context = LocalContext.current
    // Образцы всегда показаны в светлых тонах, как в системных настройках.
    val schemes = remember(wallpaper, context) {
        if (wallpaper) PaletteStyle.entries.indices.map { wallpaperScheme(context, it, dark = false) }
        else basicSeeds.indices.map { basicScheme(it, dark = false) }
    }
    val selected = when {
        wallpaper != (Build.VERSION.SDK_INT >= 31 && dynamicColorsEnabled) -> -1
        wallpaper -> wallpaperStyle
        else -> basicColor
    }
    val pages = (schemes.size + PerPage - 1) / PerPage
    val pager = rememberPagerState(initialPage = selected.coerceAtLeast(0) / PerPage) { pages }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(state = pager, pageSpacing = 12.dp) { page ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(PerPage) { slot ->
                    val index = page * PerPage + slot
                    if (index < schemes.size) Swatch(
                        scheme = schemes[index],
                        selected = index == selected,
                        label = L("Цвет", "Color", "Rang") + " ${index + 1}",
                        modifier = Modifier.weight(1f)
                    ) { onPick(wallpaper, index) }
                    else Spacer(Modifier.weight(1f))
                }
            }
        }
        // Высота точек занята всегда: переключение вкладок не двигает содержимое ниже.
        Row(Modifier.height(32.dp), horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically) {
            if (pages > 1) repeat(pages) { page ->
                val color = if (pager.currentPage == page) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outlineVariant
                Box(Modifier.size(8.dp).clip(CircleShape).background(color))
            }
        }
    }
}

@Composable
private fun Swatch(scheme: ColorScheme, selected: Boolean, label: String, modifier: Modifier, onClick: () -> Unit) {
    val corner by animateDpAsState(if (selected) 20.dp else 28.dp, tween(250), label = "swatch-corner")
    val shape = RoundedCornerShape(corner)
    Box(
        modifier.aspectRatio(0.95f)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxWidth(0.7f).aspectRatio(1f)) {
            val quarter = Size(size.width, size.height)
            drawArc(scheme.primaryContainer, 180f, 180f, true, Offset.Zero, quarter)
            drawArc(scheme.tertiaryContainer, 90f, 90f, true, Offset.Zero, quarter)
            drawArc(scheme.primary, 0f, 90f, true, Offset.Zero, quarter)
        }
        CheckBadge(selected, scheme)
    }
}

@Composable
private fun CheckBadge(visible: Boolean, scheme: ColorScheme) {
    AnimatedVisibility(
        visible = visible,
        enter = scaleIn(tween(220), initialScale = 0.4f) + fadeIn(tween(150)),
        exit = scaleOut(tween(150), targetScale = 0.4f) + fadeOut(tween(120))
    ) {
        Box(Modifier.size(36.dp).clip(CircleShape).background(scheme.primary), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Check, null, tint = scheme.onPrimary)
        }
    }
}
