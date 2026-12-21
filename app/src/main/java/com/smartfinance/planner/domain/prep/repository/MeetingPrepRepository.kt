package com.smartfinance.planner.domain.prep.repository

import com.smartfinance.planner.domain.prep.model.Person
import com.smartfinance.planner.domain.prep.model.PersonWithPoints
import com.smartfinance.planner.domain.prep.model.TalkingPoint
import kotlinx.coroutines.flow.Flow

interface MeetingPrepRepository {
    fun observePeople(): Flow<List<Person>>
    fun observePeopleSearch(query: String): Flow<List<Person>>
    fun observePersonWithPoints(personId: Long): Flow<PersonWithPoints?>
    fun observePersonWithPointsFiltered(personId: Long, category: String): Flow<PersonWithPoints?>
    fun observePendingCounts(): Flow<Map<Long, Int>>

    suspend fun addPerson(name: String, note: String = ""): Long
    suspend fun updatePerson(person: Person)
    suspend fun deletePerson(id: Long)

    suspend fun addTalkingPoint(personId: Long, content: String, category: String = "General"): Long
    suspend fun updateTalkingPoint(point: TalkingPoint)
    suspend fun toggleDiscussed(pointId: Long, isDiscussed: Boolean)
    suspend fun deleteTalkingPoint(id: Long)
}