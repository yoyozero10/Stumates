package com.aistudyloop.ui.quiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudyloop.domain.model.Quiz
import com.aistudyloop.ui.components.InkButton
import com.aistudyloop.ui.components.MarkerProgressBar
import com.aistudyloop.ui.components.NotebookIcons
import com.aistudyloop.ui.components.TagCard
import com.aistudyloop.ui.theme.NotebookTheme

/** Result of answering [quiz]: points or explanation [text]; [loading] while the AI explanation is fetched. */
data class Feedback(val quiz: Quiz, val text: String, val loading: Boolean = false)

/**
 * Feedback shown after a quiz has been answered: a green note when correct, a red-pen remark and
 * the explanation when wrong. Points and explanations arrive via [result]; "Tiếp tục" only
 * invokes [onNext], and stays usable while the AI explanation is loading (offline safe).
 */
@Composable
fun QuizFeedbackCard(result: Feedback, onNext: () -> Unit) {
    val colors = NotebookTheme.colors
    val type = NotebookTheme.type
    val correct = result.quiz.isCorrect == true
    val userChoice = result.quiz.userAnswer?.name ?: "—"
    val bodyText = result.text.ifBlank { result.quiz.explanation }
    // Polite live region: TalkBack re-announces when the AI explanation replaces the stored one.
    Column(
        Modifier.fillMaxWidth().padding(top = 6.dp).semantics { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (correct) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(NotebookIcons.Check, contentDescription = null, tint = colors.greenPen, modifier = Modifier.size(20.dp))
                Text(bodyText, style = type.bodyStrong, color = colors.greenPen)
            }
        } else {
            Text("Gần đúng rồi!", style = type.bodyStrong.copy(fontStyle = FontStyle.Italic, fontSize = 17.sp), color = colors.redPen)
            TagCard(borderColor = colors.outline) {
                Text("Bạn chọn $userChoice • Đáp án đúng ${result.quiz.answer.name}", style = type.label, color = colors.inkMuted)
                Text(bodyText, style = type.body, color = colors.ink, modifier = Modifier.padding(top = 4.dp))
                if (result.loading) Row(
                    Modifier.padding(top = 10.dp).semantics(mergeDescendants = true) {},
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MarkerProgressBar(Modifier.width(48.dp))
                    Text("Đang lấy giải thích AI…", style = type.label, color = colors.inkMuted)
                }
            }
        }
        InkButton("Tiếp tục", onClick = onNext)
    }
}
