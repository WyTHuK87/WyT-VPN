package com.www.wythuk.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.www.wythuk.domain.enums.AppLockMethod

@Entity(tableName = "security_settings")
data class SecuritySettings(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "is_pin_lock_enabled", defaultValue = "0")
    val isPinLockEnabled: Boolean = false,
    @ColumnInfo(name = "screen_recording_security", defaultValue = "1")
    val screenRecordingSecurityEnabled: Boolean = false,
    @ColumnInfo(name = "app_lock_method", defaultValue = "0")
    val appLockMethod: AppLockMethod = AppLockMethod.PIN,
    @ColumnInfo(name = "lock_quick_controls", defaultValue = "1")
    val lockQuickControls: Boolean = true,
)
