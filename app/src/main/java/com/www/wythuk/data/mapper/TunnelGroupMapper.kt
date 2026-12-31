package com.www.wythuk.data.mapper

import com.www.wythuk.data.entity.TunnelGroup as Entity
import com.www.wythuk.domain.model.TunnelGroup as Domain

fun Entity.toDomain(): Domain =
    Domain(id = id, name = name, position = position, expanded = expanded)

fun Domain.toEntity(): Entity =
    Entity(id = id, name = name, position = position, expanded = expanded)
