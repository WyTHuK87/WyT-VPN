package com.www.wythuk.domain.repository

import com.www.wythuk.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow

/**
 * All settings as one snapshot, so a screen loads from a single flow instead of combining one per
 * table. Emits once every table has been read, and again whenever any of them changes.
 */
interface SettingsStore {
    val flow: Flow<AppSettings>
}
