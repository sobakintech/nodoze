@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package io.github.sobakintech.nodoze

import android.graphics.Matrix
import android.graphics.Path as AndroidPath
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.toPath

enum class Setup(val body: Int) {
    NotAdded(R.string.setup_body),
    Declined(R.string.setup_manual),
    Added(R.string.ready_body),
}

private class MorphPolygonShape(
    private val morph: Morph,
    private val progress: Float,
    private val rotationDegrees: Float,
) : Shape {
    private val androidPath = AndroidPath()
    private val matrix = Matrix()

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        androidPath.rewind()
        morph.toPath(progress.coerceIn(0f, 1f), androidPath)
        matrix.reset()
        if (rotationDegrees != 0f) {
            matrix.postRotate(rotationDegrees, 0.5f, 0.5f)
        }
        matrix.postScale(size.width, size.height)
        androidPath.transform(matrix)
        return Outline.Generic(androidPath.asComposePath())
    }
}

@Composable
fun NodozeTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    MaterialExpressiveTheme(
        colorScheme = if (isSystemInDarkTheme()) {
            dynamicDarkColorScheme(context)
        } else {
            dynamicLightColorScheme(context)
        },
        motionScheme = MotionScheme.expressive(),
        content = content,
    )
}

@Composable
fun SetupScreen(
    setup: Setup,
    awake: Boolean,
    versionName: String,
    onToggle: () -> Unit,
    onAddTile: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onOpenSource: () -> Unit,
) {
    var showInfo by rememberSaveable { mutableStateOf(false) }

    Surface(Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    AwakeToggleBadge(awake = awake, onToggle = onToggle)
                    Spacer(Modifier.height(32.dp))
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.displaySmallEmphasized,
                    )
                    Spacer(Modifier.height(8.dp))
                    val bodyRes = if (awake) R.string.active_body else setup.body
                    val bodyColor by animateColorAsState(
                        targetValue = if (awake) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                        label = "bodyColor",
                    )
                    AnimatedContent(targetState = bodyRes, label = "body") { res ->
                        Text(
                            text = stringResource(res),
                            modifier = Modifier.widthIn(max = 320.dp),
                            style = MaterialTheme.typography.bodyLarge,
                            color = bodyColor,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                AnimatedVisibility(visible = setup != Setup.Added) {
                    val height = ButtonDefaults.MediumContainerHeight
                    Button(
                        onClick = onAddTile,
                        shapes = ButtonDefaults.shapesFor(height),
                        modifier = Modifier
                            .widthIn(max = 480.dp)
                            .fillMaxWidth()
                            .heightIn(min = height),
                        contentPadding = ButtonDefaults.contentPaddingFor(height),
                    ) {
                        Text(
                            text = stringResource(R.string.add_tile),
                            style = ButtonDefaults.textStyleFor(height),
                        )
                    }
                }
            }

            IconButton(
                onClick = { showInfo = true },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_info),
                    contentDescription = stringResource(R.string.info),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    if (showInfo) {
        InfoSheet(
            versionName = versionName,
            onDismiss = { showInfo = false },
            onOpenBatterySettings = {
                showInfo = false
                onOpenBatterySettings()
            },
            onOpenSource = {
                showInfo = false
                onOpenSource()
            },
        )
    }
}

@Composable
private fun AwakeToggleBadge(
    awake: Boolean,
    onToggle: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val morph = remember {
        Morph(MaterialShapes.Circle, MaterialShapes.Cookie9Sided)
    }
    val progress by animateFloatAsState(
        targetValue = if (awake) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "morphProgress",
    )
    val rotation by animateFloatAsState(
        targetValue = if (awake) 20f else 0f,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "badgeRotation",
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "badgeScale",
    )
    val containerColor by animateColorAsState(
        targetValue = if (awake) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainerHighest
        },
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "badgeContainerColor",
    )
    val contentColor by animateColorAsState(
        targetValue = if (awake) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "badgeContentColor",
    )

    val toggleLabel = stringResource(if (awake) R.string.toggle_off else R.string.toggle_on)
    val shape = remember(morph, progress, rotation) {
        MorphPolygonShape(morph, progress, rotation)
    }

    Surface(
        checked = awake,
        onCheckedChange = {
            haptic.performHapticFeedback(
                if (awake) HapticFeedbackType.ToggleOff else HapticFeedbackType.ToggleOn
            )
            onToggle()
        },
        interactionSource = interactionSource,
        modifier = Modifier
            .size(168.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics { contentDescription = toggleLabel },
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(R.drawable.ic_nodoze),
                contentDescription = null,
                modifier = Modifier.size(72.dp),
            )
        }
    }
}

@Composable
private fun InfoSheet(
    versionName: String,
    onDismiss: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onOpenSource: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = MaterialShapes.Cookie9Sided.toShape(),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(R.drawable.ic_nodoze),
                            contentDescription = null,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLargeEmphasized,
                    )
                    if (versionName.isNotEmpty()) {
                        Text(
                            text = stringResource(R.string.info_version, versionName),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.info_summary),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(20.dp))

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                SheetActionItem(
                    icon = R.drawable.ic_battery,
                    title = stringResource(R.string.battery_title),
                    subtitle = stringResource(R.string.battery_subtitle),
                    shape = RoundedCornerShape(
                        topStart = 20.dp,
                        topEnd = 20.dp,
                        bottomStart = 4.dp,
                        bottomEnd = 4.dp,
                    ),
                    onClick = onOpenBatterySettings,
                )
                SheetActionItem(
                    icon = R.drawable.ic_code,
                    title = stringResource(R.string.source_title),
                    subtitle = stringResource(R.string.source_subtitle),
                    shape = RoundedCornerShape(
                        topStart = 4.dp,
                        topEnd = 4.dp,
                        bottomStart = 20.dp,
                        bottomEnd = 20.dp,
                    ),
                    onClick = onOpenSource,
                )
            }
        }
    }
}

@Composable
private fun SheetActionItem(
    icon: Int,
    title: String,
    subtitle: String,
    shape: Shape,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(12.dp))
            Icon(
                painter = painterResource(R.drawable.ic_open_in_new),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
