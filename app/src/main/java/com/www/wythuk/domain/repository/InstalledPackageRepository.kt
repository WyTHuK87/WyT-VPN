package com.www.wythuk.domain.repository

import com.www.wythuk.domain.model.InstalledPackage
import kotlinx.coroutines.flow.StateFlow

interface InstalledPackageRepository {
    val installedPackages: StateFlow<List<InstalledPackage>>

    suspend fun getInstalledPackages(): List<InstalledPackage>

    suspend fun refreshInstalledPackages(): List<InstalledPackage>
}
