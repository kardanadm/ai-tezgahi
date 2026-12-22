package com.aitezgahi.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aitezgahi.app.data.AiResponse
import com.aitezgahi.app.data.GlossaryTerm
import java.util.Locale

val SlateBg = Color(0xFF0B1120)
val SlateSurface = Color(0xFF151E32)
val SlateSurfaceAlt = Color(0xFF1E293B)
val CyanAccent = Color(0xFF06B6D4)
val AmberAccent = Color(0xFFF59E0B)
val EmeraldAccent = Color(0xFF10B981)
val RoseAccent = Color(0xFFF43F5E)
val TextPrimary = Color(0xFFF1F5F9)
val TextSecondary = Color(0xFF94A3B8)

private val LabDarkScheme = darkColorScheme(
    primary = CyanAccent,
    onPrimary = Color(0xFF042F2E),
    secondary = AmberAccent,
    onSecondary = Color(0xFF1C1917),
    tertiary = EmeraldAccent,
    background = SlateBg,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateSurfaceAlt,
    onSurfaceVariant = TextSecondary,
    error = RoseAccent
)

@Composable
fun AiTezgahiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LabDarkScheme,
        content = content
    )
}

@Composable
fun TermBadge(
    labelTr: String,
    termEn: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = SlateSurfaceAlt,
        border = BorderStroke(1.dp, CyanAccent.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$labelTr (\"$termEn\")",
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Default.HelpOutline,
                contentDescription = "Terim açıklaması",
                tint = CyanAccent,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun GlossaryDialog(
    term: GlossaryTerm,
    onDismiss: () -> Unit,
    onOpenModule: ((Int) -> Unit)? = null
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateSurface,
        title = {
            Column {
                Text(
                    text = term.titleTr,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "\"${term.termEn}\"",
                    style = MaterialTheme.typography.labelLarge,
                    color = CyanAccent
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = term.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SlateSurfaceAlt
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Örnek:",
                            style = MaterialTheme.typography.labelMedium,
                            color = AmberAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = term.example,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (onOpenModule != null && (term.linkedModuleId == 1 || term.linkedModuleId == 8)) {
                Button(onClick = {
                    onDismiss()
                    onOpenModule(term.linkedModuleId)
                }) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Modül ${term.linkedModuleId}'de Gör")
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text("Tamam", color = CyanAccent)
                }
            }
        },
        dismissButton = {
            if (onOpenModule != null && (term.linkedModuleId == 1 || term.linkedModuleId == 8)) {
                TextButton(onClick = onDismiss) {
                    Text("Kapat", color = TextSecondary)
                }
            }
        }
    )
}

@Composable
fun TelemetryCard(
    response: AiResponse,
    label: String = "Ölçüm"
) {
    val totalTokens = response.inputTokens + response.outputTokens
    val sec = response.elapsedMs / 1000.0
    val estTag = if (response.isEstimatedTokens) " (tahmini)" else ""

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = SlateSurfaceAlt,
        border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "$label — Jeton & Maliyet$estTag",
                style = MaterialTheme.typography.labelMedium,
                color = EmeraldAccent,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Girdi: ${response.inputTokens} | Çıktı: ${response.outputTokens} | Toplam: $totalTokens",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary,
                    fontFamily = FontFamily.Monospace
                )
            }
            Text(
                text = String.format(
                    Locale.US,
                    "Süre: %.2f sn   •   Tahmini API Maliyeti: $%.6f",
                    sec,
                    response.estimatedCostUsd
                ),
                style = MaterialTheme.typography.bodySmall,
                color = AmberAccent,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
fun BridgeHelperCard(
    title: String,
    generatedPrompt: String,
    pastedReply: String,
    onPastedReplyChange: (String) -> Unit,
    onCopyPrompt: () -> Unit,
    actionLabel: String,
    onUsePasted: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SlateSurfaceAlt),
        border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Köprü Modu — $title",
                style = MaterialTheme.typography.titleSmall,
                color = AmberAccent,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "API anahtarı kullanmadan denemek için hazır istemi kopyala, kendi sohbet uygulamanda çalıştır ve cevabı aşağıya yapıştır.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            OutlinedButton(
                onClick = onCopyPrompt,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Hazır İstemi Kopyala")
            }
            OutlinedTextField(
                value = pastedReply,
                onValueChange = onPastedReplyChange,
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 6,
                label = { Text("Sohbet uygulamasından gelen cevabı yapıştır") }
            )
            Button(
                onClick = onUsePasted,
                enabled = pastedReply.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(actionLabel)
            }
        }
    }
}
