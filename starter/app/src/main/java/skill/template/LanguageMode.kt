package skill.template

// BCP 47 language identifiers, not display strings.
enum class LanguageMode(val tag: String) {
    SYSTEM(""), ARABIC("ar"), ENGLISH("en");

    companion object {
        fun fromTag(tag: String?): LanguageMode =
            when (tag?.substringBefore('-')) {
                ARABIC.tag -> ARABIC
                ENGLISH.tag -> ENGLISH
                else -> SYSTEM
            }
    }
}
