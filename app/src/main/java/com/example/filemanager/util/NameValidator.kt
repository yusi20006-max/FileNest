package com.example.filemanager.util

object NameValidator {

    private val forbidden = setOf('/', '\\', ':', '*', '?', '"', '<', '>', '|')

    /** Returns a Persian error message, or null when the name is valid. */
    fun error(name: String): String? {
        val n = name.trim()
        if (n.isEmpty()) return "نام نمی‌تواند خالی باشد"
        if (n.length > 80) return "نام طولانی است (حداکثر ۸۰ کاراکتر)"
        if (n.any { it in forbidden }) return "این کاراکترها مجاز نیستند: / \\ : * ? \" < > |"
        if (n == "." || n == "..") return "نام معتبر نیست"
        if (n.endsWith('.')) return "نام نباید با نقطه پایان یابد"
        return null
    }

    fun isValid(name: String): Boolean = error(name) == null
}
