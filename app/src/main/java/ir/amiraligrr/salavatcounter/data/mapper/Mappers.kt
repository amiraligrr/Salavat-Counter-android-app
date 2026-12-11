package ir.amiraligrr.salavatcounter.data.mapper

import ir.amiraligrr.salavatcounter.data.local.entity.CounterStateEntity
import ir.amiraligrr.salavatcounter.data.local.entity.DhikrEntity
import ir.amiraligrr.salavatcounter.data.local.entity.GoalEntity
import ir.amiraligrr.salavatcounter.data.local.entity.SessionEntity
import ir.amiraligrr.salavatcounter.domain.model.CounterState
import ir.amiraligrr.salavatcounter.domain.model.Dhikr
import ir.amiraligrr.salavatcounter.domain.model.Goal
import ir.amiraligrr.salavatcounter.domain.model.Session

fun DhikrEntity.toDomain(): Dhikr = Dhikr(
    id = id,
    arabicName = arabicName,
    persianName = persianName,
    englishName = englishName,
    descriptionFa = descriptionFa,
    descriptionEn = descriptionEn,
    defaultTarget = defaultTarget,
    isCustom = isCustom,
    sortOrder = sortOrder,
    createdAt = createdAt,
)

fun CounterStateEntity.toDomain(): CounterState = CounterState(
    dhikrId = dhikrId,
    count = count,
    target = target,
    startedAt = startedAt,
    lastUpdatedAt = lastUpdatedAt,
    lastIncrementEpochDay = lastIncrementEpochDay,
    targetReachedAt = targetReachedAt,
)

fun SessionEntity.toDomain(): Session = Session(
    id = id,
    dhikrId = dhikrId,
    dhikrArabicName = dhikrArabicName,
    dhikrPersianName = dhikrPersianName,
    dhikrEnglishName = dhikrEnglishName,
    startedAt = startedAt,
    endedAt = endedAt,
    count = count,
    target = target,
    completed = completed,
)

fun GoalEntity.toDomain(): Goal = Goal(
    id = id,
    dhikrId = dhikrId,
    target = target,
    enabled = enabled,
)
