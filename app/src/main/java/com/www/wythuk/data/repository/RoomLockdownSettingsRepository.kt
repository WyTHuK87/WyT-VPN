package com.www.wythuk.data.repository

import com.www.wythuk.data.dao.LockdownSettingsDao
import com.www.wythuk.data.entity.LockdownSettings as Entity
import com.www.wythuk.data.mapper.toDomain
import com.www.wythuk.data.mapper.toEntity
import com.www.wythuk.domain.model.LockdownSettings as Domain
import com.www.wythuk.domain.repository.LockdownSettingsRepository
import kotlinx.coroutines.flow.map

class RoomLockdownSettingsRepository(private val lockdownSettingsDao: LockdownSettingsDao) :
    LockdownSettingsRepository {
    override suspend fun upsert(lockdownSettings: Domain) {
        lockdownSettingsDao.upsert(lockdownSettings.toEntity())
    }

    override val flow =
        lockdownSettingsDao.getLockdownSettingsFlow().map { (it ?: Entity()).toDomain() }

    override suspend fun getLockdownSettings(): Domain {
        return (lockdownSettingsDao.getLockdownSettings() ?: Entity()).toDomain()
    }
}
