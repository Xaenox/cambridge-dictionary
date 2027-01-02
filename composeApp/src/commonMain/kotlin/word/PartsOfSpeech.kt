package word

/** Parts of speech as shown on screen: "noun, verb". */
fun formatPartsOfSpeech(parts: List<String>): String =
    parts.map { it.trim() }.filter { it.isNotEmpty() }.joinToString(", ")

/**
 * Repairs part-of-speech text saved by 1.4.1 and earlier, which added ", " after
 * every item ("noun, " or "noun, , verb, ").
 */
fun cleanPartsOfSpeech(saved: String): String = formatPartsOfSpeech(saved.split(","))
