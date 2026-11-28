package skill.template

// BCP 47 language identifiers, not display strings.
enum class LanguageMode(val tag: String) {
    SYSTEM(""), ARABIC("ar"), ENGLISH("en"); // technical-literal: locale-tag

    companion object {
        fun fromTag(tag: String?): LanguageMode =
            when (tag?.substringBefore('-')) { // technical-literal: locale-tag
                ARABIC.tag -> ARABIC
                ENGLISH.tag -> ENGLISH
                else -> SYSTEM
            }
    }
}
