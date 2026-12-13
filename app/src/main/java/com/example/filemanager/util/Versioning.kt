package com.example.filemanager.util

object Versioning {
    fun versionCode(major: Int, minor: Int, patch: Int): Int =
        major * 10_000 + minor * 100 + patch
}
