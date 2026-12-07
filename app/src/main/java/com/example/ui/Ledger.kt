package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The shared ledger vocabulary: a ruled sheet, a column margin, entry cards,
 * section rules and small stamps. Screens compose these instead of drawing one
 * more rounded card, so the whole app reads as one register.
 */

/** Horizontal margin every ledger page uses, so headers line up across screens. */
val LedgerMargin: Dp = 22.dp

/** The colour of a rule that separates entries inside a column. */
@Composable
fun ledgerRuleColor(): Color = MaterialTheme.colorScheme.outlineVariant

/**
 * A section rule: a short green tick, the section name in quiet sans, then a
 * hairline that runs to the right edge of the page. Replaces the old eyebrow.
 */
@Composable
fun LedgerSectionRule(
    text: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { heading() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(width = 14.dp, height = 2.dp)
                .background(MaterialTheme.colorScheme.primary)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(ledgerRuleColor())
        )
        if (trailing != null) {
            Spacer(modifier = Modifier.width(10.dp))
            trailing()
        }
    }
}

/**
 * An entry card: a lift of paper, cut square, with a hairline. When highlighted,
 * a green rule runs along its top edge to mark it as the page's focus. Content
 * padding is left to the caller because rows carry their own insets.
 */
@Composable
fun LedgerCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    border: BorderStroke? = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = containerColor,
        border = border
    ) {
        Column {
            if (highlighted) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(MaterialTheme.colorScheme.primary)
                )
            }
            Column(content = content)
        }
    }
}

/** A hairline that stops short of the page margin, the way a ruled line does. */
@Composable
fun LedgerRule(modifier: Modifier = Modifier, startInset: Dp = 0.dp) {
    Row(modifier = modifier.fillMaxWidth()) {
        if (startInset > 0.dp) Spacer(modifier = Modifier.width(startInset))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(ledgerRuleColor())
        )
    }
}

/**
 * A stamp: the app's only filled, coloured chip. Green means shielding is on,
 * clay means it is paused, gold means something needs attention.
 */
enum class StampTone { On, Paused, Attention, Quiet }

@Composable
fun LedgerStamp(
    label: String,
    tone: StampTone,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val container = when (tone) {
        StampTone.On -> scheme.primaryContainer
        StampTone.Paused -> scheme.secondaryContainer
        StampTone.Attention -> scheme.tertiaryContainer
        StampTone.Quiet -> scheme.surfaceVariant
    }
    val content = when (tone) {
        StampTone.On -> scheme.onPrimaryContainer
        StampTone.Paused -> scheme.onSecondaryContainer
        StampTone.Attention -> scheme.onTertiaryContainer
        StampTone.Quiet -> scheme.onSurfaceVariant
    }
    Surface(modifier = modifier, shape = RoundedCornerShape(3.dp), color = container) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = content,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

/** A figure with its column label, the way a ledger totals a column. */
@Composable
fun LedgerFigure(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    emphasis: Boolean = true
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
            text = value,
            style = if (emphasis) MaterialTheme.typography.displaySmall else MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
