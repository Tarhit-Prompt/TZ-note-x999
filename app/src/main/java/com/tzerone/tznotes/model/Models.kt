package com.tzerone.tznotes.model

import androidx.compose.runtime.Immutable

enum class AppView(val title: String) {
    HOME("Notes"),
    PINNED("Pinned"),
    CODE("Code"),
    ARCHIVE("Archive"),
    TRASH("Trash")
}

enum class SortMode(val key: String, val label: String) {
    NEWEST("newest", "Newest first"),
    OLDEST("oldest", "Oldest first"),
    AZ("az", "A to Z"),
    ZA("za", "Z to A");

    companion object {
        fun fromKey(key: String?): SortMode =
            entries.firstOrNull { it.key == key } ?: NEWEST
    }
}

@Immutable
data class NoteLabel(
    val type: String = "custom",
    val text: String = "",
    val color: String = "#FFFFFF",
    val background: String = "rgba(139,92,246,0.18)",
    val border: String = "#8B5CF6"
) {
    fun toMap(): Map<String, Any> = mapOf(
        "type" to type,
        "text" to text,
        "color" to color,
        "background" to background,
        "border" to border
    )

    companion object {
        val ULTRA = NoteLabel("ultra", "Ultra", "#FFFFFF", "rgba(244,199,36,0.18)", "#F4C724")
        val HIGH = NoteLabel("high", "High", "#FFFFFF", "rgba(229,72,77,0.18)", "#E5484D")
        val MEDIUM = NoteLabel("medium", "Medium", "#FFFFFF", "rgba(74,99,231,0.18)", "#5F76FF")
        val LOW = NoteLabel("low", "Low", "#FFFFFF", "rgba(61,214,140,0.16)", "#3DD68C")

        fun forType(type: String): NoteLabel? = when (type) {
            "ultra" -> ULTRA
            "high" -> HIGH
            "medium" -> MEDIUM
            "low" -> LOW
            else -> null
        }

        fun fromMap(map: Map<String, Any?>?): NoteLabel? {
            if (map == null) return null
            val text = (map["text"] as? String)?.trim()?.take(32).orEmpty()
            if (text.isEmpty()) return null
            return NoteLabel(
                type = (map["type"] as? String) ?: "custom",
                text = text,
                color = (map["color"] as? String) ?: "#FFFFFF",
                background = (map["background"] as? String) ?: "rgba(139,92,246,0.18)",
                border = (map["border"] as? String) ?: "#8B5CF6"
            )
        }
    }
}

@Immutable
data class Note(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    val isCode: Boolean = false,
    val codeTop: String = "",
    val codeMiddle: String = "",
    val codeBottom: String = "",
    val pinned: Boolean = false,
    val archived: Boolean = false,
    val trashed: Boolean = false,
    val label: NoteLabel? = null,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
    val uid: String = ""
) {
    fun previewBody(): String {
        return if (isCode) {
            combineCodeParts(codeTop, codeMiddle, codeBottom).ifEmpty { body }
        } else {
            body
        }
    }

    fun toFirestoreMap(): Map<String, Any?> = buildMap {
        put("id", id)
        put("title", title)
        put("body", body)
        put("pinned", pinned)
        put("archived", archived)
        put("trashed", trashed)
        put("label", label?.toMap())
        put("createdAt", createdAt)
        put("updatedAt", updatedAt)
        put("uid", uid)
        if (isCode) {
            put("isCode", true)
            put("codeTop", codeTop)
            put("codeMiddle", codeMiddle)
            put("codeBottom", codeBottom)
        }
    }

    companion object {
        fun combineCodeParts(top: String, middle: String, bottom: String): String {
            return listOf(top, middle, bottom)
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .joinToString("\n\n")
        }

        @Suppress("UNCHECKED_CAST")
        fun fromFirestore(docId: String, data: Map<String, Any?>): Note {
            return Note(
                id = docId,
                title = (data["title"] as? String) ?: "",
                body = (data["body"] as? String) ?: "",
                isCode = (data["isCode"] as? Boolean) ?: false,
                codeTop = (data["codeTop"] as? String) ?: "",
                codeMiddle = (data["codeMiddle"] as? String) ?: "",
                codeBottom = (data["codeBottom"] as? String) ?: "",
                pinned = (data["pinned"] as? Boolean) ?: false,
                archived = (data["archived"] as? Boolean) ?: false,
                trashed = (data["trashed"] as? Boolean) ?: false,
                label = NoteLabel.fromMap(data["label"] as? Map<String, Any?>),
                createdAt = (data["createdAt"] as? Number)?.toLong() ?: 0L,
                updatedAt = (data["updatedAt"] as? Number)?.toLong() ?: 0L,
                uid = (data["uid"] as? String) ?: ""
            )
        }
    }
}

@Immutable
data class AppSettings(
    val navHome: Boolean = true,
    val navPin: Boolean = true,
    val navCode: Boolean = true,
    val fabEdit: Boolean = true,
    val fabPaste: Boolean = true,
    val fabCopy: Boolean = true,
    val aiFormat: Boolean = true,
    val wordCount: Boolean = true,
    val recentEdited: Boolean = true,
    val swipeNav: Boolean = true,
    val pullToRefresh: Boolean = true
) {
    fun enabledSwipeViews(): List<AppView> = buildList {
        if (navPin) add(AppView.PINNED)
        if (navHome) add(AppView.HOME)
        if (navCode) add(AppView.CODE)
    }
}

@Immutable
data class HistoryEntry(
    val ts: Long,
    val isCode: Boolean,
    val title: String,
    val body: String,
    val codeTop: String,
    val codeMiddle: String,
    val codeBottom: String
)

@Immutable
data class EditorSnapshot(
    val isCode: Boolean,
    val title: String,
    val body: String,
    val codeTop: String,
    val codeMiddle: String,
    val codeBottom: String
)

enum class DownloadFormat { PDF, TXT }
enum class PdfTheme { LIGHT, DARK }

@Immutable
data class ToastData(
    val id: Long = System.currentTimeMillis(),
    val message: String,
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null
)
