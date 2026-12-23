package com.aitezgahi.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val mdHeadingRegex = Regex("^(#{1,6})\\s+(.*)$")
private val mdBulletRegex = Regex("^(\\s*)[*\\-•]\\s+(.*)$")
private val mdOrderedRegex = Regex("^(\\s*)(\\d+\\.)\\s+(.*)$")
private val mdRuleRegex = Regex("^[-*_]{3,}$")

private sealed interface MdBlock {
    data object Blank : MdBlock
    data object Rule : MdBlock
    data class Heading(val level: Int, val text: String) : MdBlock
    data class Bullet(val indent: Int, val text: String) : MdBlock
    data class Ordered(val indent: Int, val prefix: String, val text: String) : MdBlock
    data class Quote(val text: String) : MdBlock
    data class Code(val text: String) : MdBlock
    data class Paragraph(val text: String) : MdBlock
}

private fun parseMarkdownBlocks(raw: String): List<MdBlock> {
    val lines = raw.replace("\r\n", "\n").split('\n')
    val blocks = ArrayList<MdBlock>(lines.size)
    var inCode = false
    val codeBuf = StringBuilder()

    for (rawLine in lines) {
        val trimmed = rawLine.trim()
        if (trimmed.startsWith("```")) {
            if (inCode) {
                blocks.add(MdBlock.Code(codeBuf.toString().trimEnd('\n')))
                codeBuf.clear()
                inCode = false
            } else {
                inCode = true
            }
            continue
        }
        if (inCode) {
            codeBuf.append(rawLine).append('\n')
            continue
        }
        when {
            trimmed.isEmpty() -> blocks.add(MdBlock.Blank)
            mdRuleRegex.matches(trimmed) -> blocks.add(MdBlock.Rule)
            else -> {
                val h = mdHeadingRegex.matchEntire(trimmed)
                val b = mdBulletRegex.matchEntire(rawLine)
                val o = mdOrderedRegex.matchEntire(rawLine)
                when {
                    h != null -> blocks.add(MdBlock.Heading(h.groupValues[1].length, h.groupValues[2]))
                    b != null -> blocks.add(MdBlock.Bullet((b.groupValues[1].length / 2).coerceIn(0, 3), b.groupValues[2]))
                    o != null -> blocks.add(MdBlock.Ordered((o.groupValues[1].length / 2).coerceIn(0, 3), o.groupValues[2], o.groupValues[3]))
                    trimmed.startsWith("> ") -> blocks.add(MdBlock.Quote(trimmed.removePrefix("> ")))
                    else -> blocks.add(MdBlock.Paragraph(trimmed))
                }
            }
        }
    }
    if (inCode && codeBuf.isNotEmpty()) {
        blocks.add(MdBlock.Code(codeBuf.toString().trimEnd('\n')))
    }
    return blocks
}

private fun parseInlineMarkdown(
    input: String,
    baseColor: Color,
    boldColor: Color = TextPrimary,
    codeColor: Color = CyanAccent
): AnnotatedString = buildAnnotatedString {
    var i = 0
    val n = input.length
    while (i < n) {
        when {
            input.startsWith("***", i) -> {
                val end = input.indexOf("***", i + 3)
                if (end > i + 3) {
                    withStyle(
                        SpanStyle(
                            fontWeight = FontWeight.Bold,
                            fontStyle = FontStyle.Italic,
                            color = boldColor
                        )
                    ) {
                        append(input.substring(i + 3, end))
                    }
                    i = end + 3
                } else {
                    append(input[i])
                    i++
                }
            }
            input.startsWith("**", i) -> {
                val end = input.indexOf("**", i + 2)
                if (end > i + 2) {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = boldColor)) {
                        append(input.substring(i + 2, end))
                    }
                    i = end + 2
                } else {
                    append(input[i])
                    i++
                }
            }
            input.startsWith("__", i) -> {
                val end = input.indexOf("__", i + 2)
                if (end > i + 2) {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = boldColor)) {
                        append(input.substring(i + 2, end))
                    }
                    i = end + 2
                } else {
                    append(input[i])
                    i++
                }
            }
            input[i] == '`' -> {
                val end = input.indexOf('`', i + 1)
                if (end > i + 1) {
                    withStyle(
                        SpanStyle(
                            fontFamily = FontFamily.Monospace,
                            color = codeColor,
                            background = BgDark.copy(alpha = 0.7f)
                        )
                    ) {
                        append(" ${input.substring(i + 1, end)} ")
                    }
                    i = end + 1
                } else {
                    append('`')
                    i++
                }
            }
            input[i] == '*' && i + 1 < n && !input[i + 1].isWhitespace() -> {
                val end = input.indexOf('*', i + 1)
                if (end > i + 1 && !input[end - 1].isWhitespace()) {
                    withStyle(SpanStyle(fontStyle = FontStyle.Italic, color = baseColor)) {
                        append(input.substring(i + 1, end))
                    }
                    i = end + 1
                } else {
                    append('*')
                    i++
                }
            }
            else -> {
                append(input[i])
                i++
            }
        }
    }
}

@Composable
fun AiMarkdownText(
    markdown: String,
    modifier: Modifier = Modifier,
    color: Color = TextPrimary,
    fontSize: TextUnit = 14.sp,
    lineHeight: TextUnit = 21.sp
) {
    val blocks = remember(markdown) { parseMarkdownBlocks(markdown) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        blocks.forEach { block ->
            when (block) {
                MdBlock.Blank -> Spacer(Modifier.height(3.dp))
                MdBlock.Rule -> {
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(BorderSubtle)
                    )
                    Spacer(Modifier.height(4.dp))
                }
                is MdBlock.Heading -> {
                    val hColor = if (block.level <= 3) CyanAccent else AmberAccent
                    val hSize = when (block.level) {
                        1 -> (fontSize.value + 4f).sp
                        2 -> (fontSize.value + 3f).sp
                        3 -> (fontSize.value + 2f).sp
                        else -> (fontSize.value + 1f).sp
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = parseInlineMarkdown(block.text, hColor, boldColor = hColor, codeColor = AmberAccent),
                        color = hColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = hSize,
                        lineHeight = (hSize.value + 6f).sp
                    )
                }
                is MdBlock.Bullet -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = (block.indent * 12).dp)
                    ) {
                        Text(
                            text = "•  ",
                            color = CyanAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = fontSize,
                            lineHeight = lineHeight
                        )
                        Text(
                            text = parseInlineMarkdown(block.text, color),
                            color = color,
                            fontSize = fontSize,
                            lineHeight = lineHeight,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                is MdBlock.Ordered -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = (block.indent * 12).dp)
                    ) {
                        Text(
                            text = "${block.prefix} ",
                            color = AmberAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = fontSize,
                            lineHeight = lineHeight
                        )
                        Text(
                            text = parseInlineMarkdown(block.text, color),
                            color = color,
                            fontSize = fontSize,
                            lineHeight = lineHeight,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                is MdBlock.Quote -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(BgDark.copy(alpha = 0.6f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = parseInlineMarkdown(block.text, TextMuted),
                            color = TextMuted,
                            fontStyle = FontStyle.Italic,
                            fontSize = fontSize,
                            lineHeight = lineHeight
                        )
                    }
                }
                is MdBlock.Code -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(BgDark)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = block.text,
                            color = CyanAccent,
                            fontFamily = FontFamily.Monospace,
                            fontSize = (fontSize.value - 1f).coerceAtLeast(11f).sp,
                            lineHeight = (lineHeight.value - 2f).coerceAtLeast(15f).sp
                        )
                    }
                }
                is MdBlock.Paragraph -> {
                    Text(
                        text = parseInlineMarkdown(block.text, color),
                        color = color,
                        fontSize = fontSize,
                        lineHeight = lineHeight
                    )
                }
            }
        }
    }
}
