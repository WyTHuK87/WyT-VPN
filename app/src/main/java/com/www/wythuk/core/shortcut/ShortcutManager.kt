package com.www.wythuk.core.shortcut

interface ShortcutManager {
    suspend fun addShortcuts()

    suspend fun removeShortcuts()
}
