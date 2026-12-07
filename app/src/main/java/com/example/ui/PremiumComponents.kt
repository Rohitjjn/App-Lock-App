package com.example.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R

@Composable
fun SafeLockMark(
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.primary,
    contentDescription: String? = null
) {
    Icon(
        painter = painterResource(R.drawable.ic_safelock_mark),
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier
    )
}

/**
 * The idiom plate: a keyhole window on a ruled ground. Two vertical rules stand
 * for the ledger's column margin, a third rule crosses them, and a brass keyhole
 * sits in the opening. No gradients — colour is a stamp, not a wash.
 */
@Composable
fun ProtectionIllustration(
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.primary,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer
) {
    // Read every theme value before the draw scope: MaterialTheme is
    // @Composable and the Canvas onDraw lambda is not.
    val ruleColor = MaterialTheme.colorScheme.outlineVariant
    val paper = MaterialTheme.colorScheme.surface
    val tickColor = MaterialTheme.colorScheme.tertiary
    val transition = rememberInfiniteTransition(label = "idiom_plate")
    val breathe by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3_200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "keyhole_breathe"
    )

    Canvas(
        modifier = modifier.semantics {
            contentDescription = "Drawing of a keyhole window on a ruled page"
        }
    ) {
        val unit = minOf(size.width, size.height)
        val left = (size.width - unit) / 2f
        val top = (size.height - unit) / 2f
        val centerX = size.width / 2f
        val centerY = size.height / 2f

        // The window: one wash of the accent container, square cut.
        drawRect(
            color = containerColor,
            topLeft = androidx.compose.ui.geometry.Offset(left + unit * 0.12f, top + unit * 0.10f),
            size = androidx.compose.ui.geometry.Size(unit * 0.76f, unit * 0.80f)
        )

        // Column rules, drawn like ledger ruling rather than decoration.
        val ruleWidth = unit * 0.012f
        drawLine(
            color = ruleColor,
            start = androidx.compose.ui.geometry.Offset(centerX - unit * 0.20f, top + unit * 0.10f),
            end = androidx.compose.ui.geometry.Offset(centerX - unit * 0.20f, top + unit * 0.90f),
            strokeWidth = ruleWidth
        )
        drawLine(
            color = ruleColor,
            start = androidx.compose.ui.geometry.Offset(centerX + unit * 0.20f, top + unit * 0.10f),
            end = androidx.compose.ui.geometry.Offset(centerX + unit * 0.20f, top + unit * 0.90f),
            strokeWidth = ruleWidth
        )
        drawLine(
            color = ruleColor,
            start = androidx.compose.ui.geometry.Offset(left + unit * 0.12f, top + unit * 0.66f),
            end = androidx.compose.ui.geometry.Offset(left + unit * 0.88f, top + unit * 0.66f),
            strokeWidth = ruleWidth
        )

        // Keyhole: a turned disc and a tapered stem, in the accent.
        val discRadius = unit * 0.105f * breathe
        drawCircle(color = accent, radius = discRadius, center = androidx.compose.ui.geometry.Offset(centerX, centerY - unit * 0.08f))
        drawCircle(
            color = paper,
            radius = discRadius * 0.42f,
            center = androidx.compose.ui.geometry.Offset(centerX, centerY - unit * 0.08f)
        )
        val stem = Path().apply {
            val stemTop = centerY - unit * 0.05f
            val stemBottom = centerY + unit * 0.17f
            moveTo(centerX - unit * 0.035f, stemTop)
            lineTo(centerX + unit * 0.035f, stemTop)
            lineTo(centerX + unit * 0.055f, stemBottom)
            lineTo(centerX - unit * 0.055f, stemBottom)
            close()
        }
        drawPath(path = stem, color = accent)

        // A single gold tick marks the open edge of the window.
        drawLine(
            color = tickColor,
            start = androidx.compose.ui.geometry.Offset(left + unit * 0.12f, top + unit * 0.10f),
            end = androidx.compose.ui.geometry.Offset(left + unit * 0.12f, top + unit * 0.42f),
            strokeWidth = unit * 0.03f
        )
    }
}

/**
 * A feature plate: the keyhole window with a stamped icon sitting on its rail,
 * rather than a floating shadowed tile.
 */
@Composable
fun FeatureIllustration(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.primary
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        ProtectionIllustration(
            modifier = Modifier.size(176.dp),
            accent = accent,
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
        Surface(
            color = MaterialTheme.colorScheme.surface,
            contentColor = accent,
            shape = MaterialTheme.shapes.small,
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant
            ),
            modifier = Modifier.size(64.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(30.dp))
            }
        }
    }
}

/** Compatibility shim: status now renders as a ledger stamp. */
@Composable
fun ProtectionStatusPill(
    label: String,
    positive: Boolean,
    modifier: Modifier = Modifier
) {
    LedgerStamp(
        label = label,
        tone = if (positive) StampTone.On else StampTone.Paused,
        modifier = modifier
    )
}

/**
 * Screen-opening rule. The old tracked, all-caps eyebrow is gone: the page name
 * is carried by the serif headline below it, and this rule names the register
 * the page belongs to without shouting.
 */
@Composable
fun PageEyebrow(text: String, modifier: Modifier = Modifier) {
    LedgerSectionRule(text = text, modifier = modifier)
}

@Composable
fun SettingsSectionTitle(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outlineVariant)
        )
    }
}

/** Compatibility alias: the ledger's entry card. */
@Composable
fun PremiumCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable () -> Unit
) {
    LedgerCard(modifier = modifier, containerColor = containerColor) {
        content()
    }
}
