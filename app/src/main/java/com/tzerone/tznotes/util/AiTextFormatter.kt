package com.tzerone.tznotes.util

object AiTextFormatter {
    private val CODE_INLINE = Regex("`([^`]+)`")
    private val BOLD_ASTERISK = Regex("\\*\\*([\\s\\S]*?)\\*\\*")
    private val BOLD_UNDER = Regex("__([\\s\\S]*?)__")
    private val ITALIC_ASTERISK = Regex("(^|[\\s(])\\*([^\\s*][^*]*?)\\*(?=[\\s).,;:!?]|$)")
    private val ITALIC_UNDER = Regex("(^|[\\s(])_([^\\s_][^_]*?)_(?=[\\s).,;:!?]|$)")
    private val STRIKE = Regex("~~([\\s\\S]*?)~~")
    private val MD_LINK = Regex("\\[([^\\]]+)\\]\\(([^)]+)\\)")
    private val MULTI_SPACE = Regex(" {2,}")

    private val INTRO_RE = Regex(
        "^(sure|certainly|of course|here(?:'s| is) (?:a|the|an|your)|below is|let me know if|i hope this helps|feel free to ask)",
        RegexOption.IGNORE_CASE
    )
    private val OUTRO_RE = Regex(
        "^(let me know if|hope this helps|if you(?:'d| would) like|feel free to)",
        RegexOption.IGNORE_CASE
    )
    private val HR_RE = Regex("^\\s*([-*_])\\1{2,}\\s*$")
    private val FENCE_RE = Regex("^```[a-zA-Z0-9_-]*\\s*$")
    private val MD_HEADING_RE = Regex("^#{1,6}\\s+(.+)$")
    private val BOLD_HEADER_RE = Regex("^\\*\\*([^*]{2,72})\\*\\*:?$")
    private val BULLET_RE = Regex("^(\\s*)[*\\-+•◦▪]\\s+(.+)$")
    private val NUM_RE = Regex("^(\\s*)(\\d+)[.)]\\s+(.+)$")
    private val TITLE_COLON_RE = Regex("^[A-Z][^.!?\\n]{1,50}:$")
    private val MULTI_NEWLINE = Regex("\n{3,}")

    fun stripInlineMarkdown(s: String): String {
        var r = s
        r = CODE_INLINE.replace(r, "$1")
        r = BOLD_ASTERISK.replace(r, "$1")
        r = BOLD_UNDER.replace(r, "$1")
        r = ITALIC_ASTERISK.replace(r, "$1$2")
        r = ITALIC_UNDER.replace(r, "$1$2")
        r = STRIKE.replace(r, "$1")
        r = MD_LINK.replace(r, "$1 ($2)")
        r = MULTI_SPACE.replace(r, " ")
        return r.trim()
    }

    fun cleanAIText(raw: String): String {
        if (raw.isEmpty()) return ""
        val normalized = raw.replace("\r\n", "\n").replace("\r", "\n").trim()
        val linesRaw = normalized.split("\n").toMutableList()

        while (linesRaw.size > 1 && INTRO_RE.containsMatchIn(linesRaw.first().trim())) {
            linesRaw.removeAt(0)
        }
        while (linesRaw.size > 1 && OUTRO_RE.containsMatchIn(linesRaw.last().trim())) {
            linesRaw.removeAt(linesRaw.lastIndex)
        }

        val blocks = mutableListOf<String>()
        var currentType: String? = null

        fun pushBlank() {
            if (blocks.isNotEmpty() && blocks.last() != "") {
                blocks.add("")
            }
        }

        for (rawLine in linesRaw) {
            val line = rawLine.replace("\t", "  ").trimEnd()
            val trimmed = line.trim()

            if (HR_RE.matches(trimmed) || FENCE_RE.matches(trimmed)) {
                continue
            }

            if (trimmed.isEmpty()) {
                pushBlank()
                currentType = null
                continue
            }

            val mdHeading = MD_HEADING_RE.matchEntire(trimmed)
            if (mdHeading != null) {
                val headingText = stripInlineMarkdown(mdHeading.groupValues[1]).trimEnd(':')
                pushBlank()
                blocks.add(headingText)
                pushBlank()
                currentType = "heading"
                continue
            }

            val boldHeader = BOLD_HEADER_RE.matchEntire(trimmed)
            if (boldHeader != null) {
                pushBlank()
                blocks.add(stripInlineMarkdown(boldHeader.groupValues[1]).trimEnd(':') + ":")
                currentType = "heading"
                continue
            }

            val bulletMatch = BULLET_RE.matchEntire(line)
            if (bulletMatch != null) {
                if (currentType != null && currentType != "list" && currentType != "heading") {
                    pushBlank()
                }
                val indent = if (bulletMatch.groupValues[1].length >= 2) "  " else ""
                val item = stripInlineMarkdown(bulletMatch.groupValues[2])
                blocks.add("${indent}• $item")
                currentType = "list"
                continue
            }

            val numMatch = NUM_RE.matchEntire(line)
            if (numMatch != null) {
                if (currentType != null && currentType != "list" && currentType != "heading") {
                    pushBlank()
                }
                val indent = if (numMatch.groupValues[1].length >= 2) "  " else ""
                val num = numMatch.groupValues[2]
                val item = stripInlineMarkdown(numMatch.groupValues[3])
                blocks.add("${indent}$num. $item")
                currentType = "list"
                continue
            }

            val withoutQuote = trimmed.replaceFirst(Regex("^>\\s?"), "")
            val cleanedLine = stripInlineMarkdown(withoutQuote)
            if (cleanedLine.isEmpty()) continue

            if (TITLE_COLON_RE.matches(cleanedLine)) {
                pushBlank()
                blocks.add(cleanedLine)
                currentType = "heading"
                continue
            }

            if (currentType == "list") pushBlank()
            blocks.add(cleanedLine)
            currentType = "para"
        }

        return MULTI_NEWLINE.replace(blocks.joinToString("\n"), "\n\n").trim()
    }
}
