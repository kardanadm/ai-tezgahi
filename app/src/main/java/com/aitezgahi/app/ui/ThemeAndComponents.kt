package com.aitezgahi.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aitezgahi.app.data.AiResponse
import com.aitezgahi.app.data.AppLang
import com.aitezgahi.app.data.GlossaryTerm
import com.aitezgahi.app.data.UiStrings
import java.util.Locale

val BgDark = Color(0xFF0D1117)
val CardDark = Color(0xFF161B22)
val CardAlt = Color(0xFF1C2330)
val CyanAccent = Color(0xFF22D3EE)
val AmberAccent = Color(0xFFF59E0B)
val GreenOk = Color(0xFF10B981)
val RedWarn = Color(0xFFEF4444)
val TextPrimary = Color(0xFFE6EDF3)
val TextMuted = Color(0xFF8B949E)
val BorderSubtle = Color(0xFF30363D)

private val DarkColors = darkColorScheme(
    primary = CyanAccent,
    onPrimary = Color(0xFF062028),
    secondary = AmberAccent,
    background = BgDark,
    surface = CardDark,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    surfaceVariant = CardAlt,
    onSurfaceVariant = TextMuted,
    outline = BorderSubtle
)

@Composable
fun AiTezgahiTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkColors, content = content)
}

fun parseBoldMarkdown(raw: String): AnnotatedString = buildAnnotatedString {
    val parts = raw.split("**")
    parts.forEachIndexed { idx, part ->
        if (idx % 2 == 1) {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = TextPrimary)) {
                append(part)
            }
        } else {
            append(part)
        }
    }
}

@Composable
fun MarkdownCleanText(
    text: String,
    color: Color = TextPrimary,
    fontSize: TextUnit = 13.sp,
    lineHeight: TextUnit = 19.sp,
    modifier: Modifier = Modifier
) {
    Text(
        text = parseBoldMarkdown(text),
        color = color,
        fontSize = fontSize,
        lineHeight = lineHeight,
        modifier = modifier
    )
}

fun formatTermLabel(term: GlossaryTerm, lang: AppLang): String {
    return if (lang == AppLang.EN || term.titleTr.equals(term.termEn, ignoreCase = true)) {
        term.titleTr
    } else {
        "${term.titleTr} (\"${term.termEn}\")"
    }
}

@Composable
fun TermChip(term: GlossaryTerm, lang: AppLang, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = CardAlt,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier.clickable { onClick() }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(
                text = formatTermLabel(term, lang),
                color = TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.width(5.dp))
            Icon(
                imageVector = Icons.Default.HelpOutline,
                contentDescription = null,
                tint = CyanAccent,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
fun LanguageSelector(
    current: AppLang,
    onSelect: (AppLang) -> Unit,
    compact: Boolean = false
) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        AppLang.entries.forEach { lang ->
            val selected = lang == current
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (selected) CyanAccent.copy(alpha = 0.2f) else CardAlt,
                border = BorderStroke(1.dp, if (selected) CyanAccent else BorderSubtle),
                modifier = Modifier.clickable { onSelect(lang) }
            ) {
                Text(
                    text = lang.label,
                    color = if (selected) CyanAccent else TextMuted,
                    fontSize = if (compact) 10.sp else 11.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.padding(horizontal = if (compact) 6.dp else 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun GlossaryPopupDialog(
    term: GlossaryTerm,
    lang: AppLang,
    strings: UiStrings,
    onDismiss: () -> Unit,
    onOpenModule: (Int) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,
        title = {
            Text(formatTermLabel(term, lang), color = CyanAccent, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(term.summary, color = TextPrimary, fontSize = 14.sp, lineHeight = 20.sp)
                Surface(shape = RoundedCornerShape(8.dp), color = CardAlt) {
                    Text(
                        text = term.example,
                        color = TextMuted,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onOpenModule(term.linkedModuleId) }) {
                Text(strings.seeInModule(term.linkedModuleId), color = CyanAccent)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("OK", color = TextMuted)
            }
        }
    )
}

@Composable
fun TokenCostBox(title: String, resp: AiResponse, lang: AppLang) {
    val total = resp.inputTokens + resp.outputTokens
    val estTag = if (resp.isEstimatedTokens) {
        when (lang) {
            AppLang.TR -> " (tahmini)"
            AppLang.EN -> " (est.)"
            AppLang.RU -> " (прибл.)"
        }
    } else ""
    val inLbl = when (lang) { AppLang.TR -> "Girdi"; AppLang.EN -> "In"; AppLang.RU -> "Вход" }
    val outLbl = when (lang) { AppLang.TR -> "Çıktı"; AppLang.EN -> "Out"; AppLang.RU -> "Выход" }
    val totLbl = when (lang) { AppLang.TR -> "Toplam"; AppLang.EN -> "Total"; AppLang.RU -> "Всего" }
    val secLbl = when (lang) { AppLang.TR -> "sn"; AppLang.EN -> "s"; AppLang.RU -> "с" }
    val costLbl = when (lang) { AppLang.TR -> "Tahmini Maliyet"; AppLang.EN -> "Est. Cost"; AppLang.RU -> "Оценка цены" }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = CardAlt,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("$title$estTag", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(
                "$inLbl: ${resp.inputTokens}  |  $outLbl: ${resp.outputTokens}  |  $totLbl: $total",
                color = TextPrimary,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp
            )
            Text(
                String.format(
                    Locale.US,
                    "%.2f %s  •  %s: $%.6f",
                    resp.elapsedMs / 1000.0,
                    secLbl,
                    costLbl,
                    resp.estimatedCostUsd
                ),
                color = AmberAccent,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun BridgePromptCard(
    title: String,
    promptToCopy: String,
    strings: UiStrings,
    onSaveReply: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var pasted by remember { mutableStateOf("") }
    var copied by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = CardAlt,
        border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, color = AmberAccent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            OutlinedButton(
                onClick = {
                    clipboard.setText(AnnotatedString(promptToCopy))
                    copied = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (copied) strings.copiedMsg else strings.copyPrompt)
            }
            OutlinedTextField(
                value = pasted,
                onValueChange = { pasted = it },
                label = { Text(strings.pasteReplyLabel) },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    if (pasted.isNotBlank()) {
                        onSaveReply(pasted.trim())
                        pasted = ""
                    }
                },
                enabled = pasted.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(strings.saveCompareBtn)
            }
        }
    }
}
