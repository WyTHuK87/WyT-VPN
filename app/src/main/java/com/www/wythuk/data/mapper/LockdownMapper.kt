package com.www.wythuk.data.mapper

import com.www.wythuk.data.entity.LockdownSettings as Entity
import com.www.wythuk.domain.model.LockdownSettings as Domain

fun Entity.toDomain(): Domain =
    Domain(
        id = id,
        enabled = enabled,
        bypassLan = bypassLan,
        metered = metered,
        dualStack = dualStack,
    )

fun Domain.toEntity(): Entity =
    Entity(
        id = id,
        enabled = enabled,
        bypassLan = bypassLan,
        metered = metered,
        dualStack = dualStack,
    )
