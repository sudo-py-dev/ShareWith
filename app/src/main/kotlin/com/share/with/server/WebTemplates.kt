package com.share.with.server

import android.content.Context
import com.share.with.R
import com.share.with.state.AppState
import java.util.Locale

object WebTemplates {
    private var styleCss = ""
    private var loginHtml = ""
    private var waitingHtml = ""
    private var rejectedHtml = ""
    private var filesHtml = ""
    private var sprite = ""
    private var loaded = false

    fun loadTemplates(context: Context) {
        loadTemplates { name -> context.assets.open(name).bufferedReader().use { it.readText() } }
    }

    /** Loads the page templates through [read], which returns the text of an asset by file name. */
    fun loadTemplates(read: (String) -> String) {
        if (loaded) return
        try {
            styleCss = read("style.css")
            loginHtml = read("login.html")
            waitingHtml = read("waiting.html")
            rejectedHtml = read("rejected.html")
            sprite = read("sprite.html")
            filesHtml = read("files.html")
            loaded = true
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getStyleCss(): String {
        return styleCss
    }

    private val supportedLanguages = setOf("en", "ar", "fr", "es", "he", "ru")

    /** Picks the first supported language from an Accept-Language header, else [fallback]. */
    fun pickLanguage(
        header: String?,
        fallback: String,
    ): String {
        if (header.isNullOrBlank()) return fallback
        val ranked =
            header.split(",").mapNotNull { part ->
                val pieces = part.trim().split(";")
                val tag = pieces[0].trim().lowercase()
                if (tag.isEmpty() || tag == "*") return@mapNotNull null
                val q = pieces.drop(1).firstOrNull { it.trim().startsWith("q=") }?.substringAfter("=")?.trim()?.toDoubleOrNull() ?: 1.0
                val primary = tag.substringBefore('-').let { if (it == "iw") "he" else it }
                Pair(primary, q)
            }
        return ranked.filter { it.second > 0 }.sortedByDescending { it.second }.firstOrNull { it.first in supportedLanguages }?.first ?: fallback
    }

    fun isRtl(lang: String): Boolean = lang == "he" || lang == "ar"

    /** Text lookup for the served pages, in the language chosen for one request. */
    interface WebStrings {
        val language: String

        fun get(
            id: Int,
            vararg args: Any,
        ): String
    }

    class ContextStrings(private val context: Context) : WebStrings {
        override val language: String = context.resources.configuration.locales[0].language.let { if (it == "iw") "he" else it }

        override fun get(
            id: Int,
            vararg args: Any,
        ): String = context.getString(id, *args)
    }

    /** Context whose resources follow the web client's language. */
    fun localize(
        context: Context,
        acceptLanguage: String?,
    ): Context {
        val lang = pickLanguage(acceptLanguage, AppState.selectedLanguage)
        val config = android.content.res.Configuration(context.resources.configuration)
        config.setLocale(Locale(lang))
        return context.createConfigurationContext(config)
    }

    private fun getDirectionHtml(strings: WebStrings): String {
        val lang = strings.language
        val dir = if (isRtl(lang)) "rtl" else "ltr"
        return "lang=\"${escapeHtml(lang)}\" dir=\"$dir\""
    }

    fun loginPage(
        strings: WebStrings,
        error: String?,
        csrfToken: String,
    ): String {
        val errorHtml = if (error != null) "<div class=\"error-box\">${escapeHtml(error)}</div>" else ""
        return loginHtml
            .replace("{dir}", getDirectionHtml(strings))
            .replace("{title}", escapeHtml(strings.get(R.string.web_login_title)))
            .replace("{appName}", escapeHtml(strings.get(R.string.app_name)))
            .replace("{subtitle}", escapeHtml(strings.get(R.string.web_login_title)))
            .replace("{errorHtml}", errorHtml)
            .replace("{label}", escapeHtml(strings.get(R.string.password_label)))
            .replace("{placeholder}", escapeHtml(strings.get(R.string.web_login_password_placeholder)))
            .replace("{button}", escapeHtml(strings.get(R.string.web_login_button)))
            .replace("{csrfToken}", escapeHtml(csrfToken))
            .replace("{sprite}", sprite)
            .replace("{toggleLabel}", escapeHtml(strings.get(R.string.cd_toggle_password)))
    }

    fun waitingPage(
        strings: WebStrings,
        token: String,
    ): String {
        return waitingHtml
            .replace("{dir}", getDirectionHtml(strings))
            .replace("{title}", escapeHtml(strings.get(R.string.web_waiting_approval_title)))
            .replace("{message}", escapeHtml(strings.get(R.string.web_waiting_approval_message)))
            .replace("{approvedTitle}", escapeHtml(strings.get(R.string.web_approved_title)))
            .replace("{approvedMessage}", escapeHtml(strings.get(R.string.web_approved_message)))
            .replace("{rejectedTitle}", escapeHtml(strings.get(R.string.web_rejected_title)))
            .replace("{rejectedMessage}", escapeHtml(strings.get(R.string.web_rejected_message)))
            .replace("{token}", escapeHtml(token))
    }

    fun rejectedPage(strings: WebStrings): String {
        return rejectedHtml
            .replace("{dir}", getDirectionHtml(strings))
            .replace("{title}", escapeHtml(strings.get(R.string.web_rejected_title)))
            .replace("{message}", escapeHtml(strings.get(R.string.web_rejected_message)))
    }

    data class WebFileEntry(
        val name: String,
        val size: Long,
        val isDirectory: Boolean,
        val browseUrl: String?,
        val downloadUrl: String,
        val path: String? = null,
    )

    fun fileListPage(
        strings: WebStrings,
        files: List<WebFileEntry>,
        breadcrumbs: List<Pair<String, String>>,
        query: String? = null,
    ): String {
        val emptyListLabel = strings.get(R.string.web_file_list_empty)
        val directoryLabel = strings.get(R.string.web_directory_label)
        val fileLabel = strings.get(R.string.web_file_label)
        val downloadFolderNote = strings.get(R.string.web_download_folder_note)
        val sizeLabel = strings.get(R.string.web_size_label)
        val downloadButtonLabel = strings.get(R.string.web_download_button)
        val previewButtonLabel = strings.get(R.string.web_preview_button)
        val openButtonLabel = strings.get(R.string.web_open_button)
        val headerName = strings.get(R.string.web_header_name)
        val headerActions = strings.get(R.string.web_header_actions)
        val upLabel = strings.get(R.string.web_up_button)
        val zipLabel = strings.get(R.string.web_zip_button)
        val searchPlaceholder = strings.get(R.string.web_search_placeholder)
        val emptySearchText = strings.get(R.string.web_empty_search_results)

        val itemsHtml = StringBuilder()
        if (files.isEmpty()) {
            itemsHtml.append("<li class=\"empty-state\">${escapeHtml(emptyListLabel)}</li>")
        } else {
            for (file in files.sortedByDescending { it.isDirectory }) {
                val isDir = file.isDirectory
                val extension = file.name.substringAfterLast('.', "").lowercase()
                val kind = fileKind(isDir, extension)
                val sizeText = if (isDir) "" else formatFileSize(file.size, sizeLabel)
                val typeName = if (isDir) directoryLabel else fileLabel
                val metaText = if (isDir) typeName else "$typeName, $sizeText"
                val downloadFilename = if (isDir) "${file.name}.zip" else file.name

                val nameHtml =
                    if (isDir && file.browseUrl != null) {
                        "<a class=\"file-name\" href=\"${escapeHtml(file.browseUrl)}\" title=\"${escapeHtml(file.name)}\">${escapeHtml(file.name)}</a>"
                    } else {
                        "<span class=\"file-name\" title=\"${escapeHtml(file.name)}\">${escapeHtml(file.name)}</span>"
                    }

                val previewBtn =
                    if (!isDir && extension in previewable) {
                        "<button type=\"button\" class=\"btn btn-outline\" data-preview=\"1\" " +
                            "data-name=\"${escapeHtml(file.name)}\" data-url=\"${escapeHtml(file.downloadUrl)}&amp;preview=true\" " +
                            "data-ext=\"${escapeHtml(extension)}\" aria-label=\"${escapeHtml(previewButtonLabel)}: ${escapeHtml(file.name)}\" " +
                            "title=\"${escapeHtml(previewButtonLabel)}\">${icon("eye")}<span class=\"btn-label\">${escapeHtml(previewButtonLabel)}</span></button>"
                    } else {
                        ""
                    }
                val downloadLabel = if (isDir) zipLabel else downloadButtonLabel
                val downloadBtn =
                    "<a class=\"btn btn-tonal\" href=\"${escapeHtml(file.downloadUrl)}\" download=\"${escapeHtml(downloadFilename)}\" " +
                        "aria-label=\"${escapeHtml(downloadLabel)}: ${escapeHtml(file.name)}\" title=\"${escapeHtml(downloadLabel)}\">" +
                        "${icon("download")}<span class=\"btn-label\">${escapeHtml(downloadLabel)}</span></a>"

                val pathHtml =
                    if (!file.path.isNullOrEmpty()) "<span class=\"file-path\">${escapeHtml(file.path)}</span>" else ""

                itemsHtml.append(
                    "<li class=\"file-item $kind\">" +
                        "<div class=\"file-info\"><span class=\"file-icon\">${icon(kindIcon(kind))}</span>" +
                        "<div class=\"file-text\">$nameHtml$pathHtml<span class=\"file-meta\">${escapeHtml(metaText)}</span></div></div>" +
                        "<span class=\"file-size\">${escapeHtml(sizeText)}</span>" +
                        "<div class=\"file-actions\">$previewBtn$downloadBtn</div></li>",
                )
            }
        }

        val last = breadcrumbs.lastIndex
        val breadcrumbsHtml =
            breadcrumbs.withIndex().joinToString("") { (i, crumb) ->
                val (name, url) = crumb
                val label = escapeHtml(name)
                val home = if (i == 0) icon("home") else ""
                if (i == last || url.isEmpty()) {
                    "<li><span aria-current=\"page\">$label</span></li>"
                } else {
                    "<li><a href=\"${escapeHtml(url)}\">$home$label</a></li>"
                }
            }

        val upTarget = breadcrumbs.getOrNull(breadcrumbs.lastIndex - 1)?.second
        val upHtml =
            if (!upTarget.isNullOrEmpty()) {
                "<a class=\"icon-btn\" href=\"${escapeHtml(upTarget)}\" aria-label=\"${escapeHtml(upLabel)}\" title=\"${escapeHtml(upLabel)}\">${icon("up")}</a>"
            } else {
                ""
            }

        val searchBarHtml =
            if (files.isNotEmpty() || query != null) {
                "<form class=\"search\" role=\"search\" onsubmit=\"performSearch(event)\">${icon("search")}" +
                    "<input type=\"search\" id=\"searchInput\" placeholder=\"${escapeHtml(searchPlaceholder)}\" " +
                    "aria-label=\"${escapeHtml(searchPlaceholder)}\" value=\"${escapeHtml(query ?: "")}\" oninput=\"filterFiles()\"></form>"
            } else {
                ""
            }

        return filesHtml
            .replace("{dir}", getDirectionHtml(strings))
            .replace("{sprite}", sprite)
            .replace("{closeLabel}", escapeHtml(strings.get(R.string.close_button)))
            .replace("{pathLabel}", escapeHtml(strings.get(R.string.web_path_label)))
            .replace("{title}", escapeHtml(strings.get(R.string.web_file_list_title)))
            .replace("{appName}", escapeHtml(strings.get(R.string.app_name)))
            .replace("{upHtml}", upHtml)
            .replace("{breadcrumbsHtml}", breadcrumbsHtml)
            .replace("{searchBarHtml}", searchBarHtml)
            .replace("{itemsHtml}", itemsHtml.toString())
            .replace("{headerName}", escapeHtml(headerName))
            .replace("{headerSize}", escapeHtml(sizeLabel))
            .replace("{headerActions}", escapeHtml(headerActions))
            .replace("{emptySearchText}", jsLiteral(emptySearchText))
            .replace("{loadingLabel}", jsLiteral(strings.get(R.string.web_loading)))
            .replace("{loadErrorLabel}", jsLiteral(strings.get(R.string.web_load_error)))
    }

    private val previewable = setOf("jpg", "jpeg", "png", "gif", "webp", "svg", "txt", "md", "json", "xml", "html", "js", "ts", "kt", "css", "log")

    private fun fileKind(
        isDir: Boolean,
        ext: String,
    ): String =
        when {
            isDir -> "dir"
            ext in setOf("jpg", "jpeg", "png", "gif", "webp", "svg", "bmp", "heic") -> "image"
            ext in setOf("mp4", "mkv", "avi", "mov", "webm") -> "video"
            ext in setOf("mp3", "wav", "flac", "ogg", "m4a") -> "audio"
            ext in setOf("zip", "rar", "tar", "gz", "7z", "iso", "apk") -> "archive"
            ext in setOf("pdf", "txt", "md", "json", "xml", "html", "js", "ts", "kt", "css", "log", "doc", "docx", "xls", "xlsx", "ppt", "pptx") -> "doc"
            else -> "other"
        }

    private fun kindIcon(kind: String): String =
        when (kind) {
            "dir" -> "folder"
            "image" -> "image"
            "video" -> "video"
            "audio" -> "audio"
            "archive" -> "archive"
            "doc" -> "doc"
            else -> "file"
        }

    private fun icon(name: String): String = "<svg class=\"icon\" aria-hidden=\"true\"><use href=\"#i-$name\"/></svg>"

    private fun escapeHtml(str: String): String {
        return str.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#x27;")
    }

    private fun jsLiteral(str: String): String {
        return str.replace("\\", "\\\\")
            .replace("'", "\\'")
            .replace("\"", "\\\"")
            .replace("\n", " ")
            .replace("<", "\\u003c")
    }

    private fun formatFileSize(
        size: Long,
        sizeLabel: String,
    ): String {
        if (size <= 0) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        val digitGroups = (Math.log10(size.toDouble()) / Math.log10(1024.0)).toInt().coerceIn(0, units.size - 1)
        val formattedValue = String.format(Locale.US, "%.2f", size / Math.pow(1024.0, digitGroups.toDouble()))
        return "$formattedValue ${units[digitGroups]}"
    }
}
