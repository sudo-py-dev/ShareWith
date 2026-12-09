package com.share.with.ui.components


private const val LRI = '\u2066'
private const val PDI = '\u2069'

/** Wraps [text] in a left-to-right isolate so paths and file names keep their order inside RTL text. */
fun isolateLtr(text: String): String = "$LRI$text$PDI"
