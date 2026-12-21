package com.smartfinance.planner.data.model

import com.smartfinance.planner.data.local.entity.PersonEntity
import com.smartfinance.planner.data.local.entity.TalkingPointEntity
import com.smartfinance.planner.domain.prep.model.Person
import com.smartfinance.planner.domain.prep.model.TalkingPoint

fun PersonEntity.toDomain(): Person = Person(id, name, note, updatedAt)
fun Person.toEntity(): PersonEntity = PersonEntity(id, name, note, updatedAt)

fun TalkingPointEntity.toDomain(): TalkingPoint = TalkingPoint(id, personId, content, isDiscussed, category, createdAt)
fun TalkingPoint.toEntity(): TalkingPointEntity = TalkingPointEntity(id, personId, content, isDiscussed, category, createdAt)