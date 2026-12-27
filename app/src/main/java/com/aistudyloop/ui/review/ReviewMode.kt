package com.aistudyloop.ui.review

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aistudyloop.ui.components.*
import com.aistudyloop.ui.theme.NotebookTheme

/** The four ways to review, shown on the Review tab and as shortcuts on Today. */
enum class ReviewMode(val label: String, val icon: ImageVector) {
    Cards("Thẻ nhớ", NotebookIcons.Cards),
    Mistakes("Câu sai", NotebookIcons.Retry),
    Practice("Luyện tập", NotebookIcons.Bolt),
    Library("Thư viện", NotebookIcons.Book),
}

@Composable
internal fun ReviewIcon(mode: ReviewMode) {
    val colors = NotebookTheme.colors
    val tint = when (mode) {
        ReviewMode.Cards -> colors.accent
        ReviewMode.Mistakes -> colors.redPen
        ReviewMode.Practice -> if (colors.isDark) Color(0xFFFFCA72) else Color(0xFF9B5300)
        ReviewMode.Library -> colors.greenPen
    }
    Box(
        Modifier.size(46.dp).background(tint.copy(alpha = if (colors.isDark) 0.18f else 0.11f), RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(mode.icon, null, tint = tint, modifier = Modifier.size(24.dp))
    }
}

@Composable
fun ReviewShortcuts(onSelect: (ReviewMode) -> Unit) {
    val colors = NotebookTheme.colors
    val columns = if (isLargeFontScale()) 2 else 4
    Column(Modifier.fillMaxWidth().background(colors.card, TagShape).padding(6.dp)) {
        ReviewMode.entries.chunked(columns).forEach { modes ->
            Row(Modifier.fillMaxWidth()) {
                modes.forEach { mode ->
                    Column(
                        Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                            .clickable(role = Role.Button) { onSelect(mode) }.padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ReviewIcon(mode)
                        Text(mode.label, style = NotebookTheme.type.label, color = colors.ink, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}
