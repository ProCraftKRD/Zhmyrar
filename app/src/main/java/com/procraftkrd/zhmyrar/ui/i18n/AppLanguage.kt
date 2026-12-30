package com.procraftkrd.zhmyrar.ui.i18n

enum class AppLanguage(val code: String, val nativeLabel: String, val isRtl: Boolean) {
    KURDISH_SORANI("ckb", "کوردى", true),
    ARABIC("ar", "العربية", true),
    ENGLISH("en", "English", false);

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: KURDISH_SORANI
    }
}
