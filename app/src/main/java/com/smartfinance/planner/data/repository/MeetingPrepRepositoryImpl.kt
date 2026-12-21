package com.smartfinance.planner.data.repository

import com.smartfinance.planner.data.local.dao.PersonDao
import com.smartfinance.planner.data.local.dao.TalkingPointDao
import com.smartfinance.planner.data.local.entity.PersonEntity
import com.smartfinance.planner.data.local.entity.TalkingPointEntity
import com.smartfinance.planner.data.model.toDomain
import com.smartfinance.planner.data.model.toEntity
import com.smartfinance.planner.domain.prep.model.Person
import com.smartfinance.planner.domain.prep.model.PersonWithPoints
import com.smartfinance.planner.domain.prep.model.TalkingPoint
import com.smartfinance.planner.domain.prep.repository.MeetingPrepRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MeetingPrepRepositoryImpl @Inject constructor(
    private val personDao: PersonDao,
    private val pointDao: TalkingPointDao
) : MeetingPrepRepository {

    override fun observePeople(): Flow<List<Person>> =
        personDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observePeopleSearch(query: String): Flow<List<Person>> =
        personDao.observeSearch(query).map { list -> list.map { it.toDomain() } }

    override fun observePersonWithPoints(personId: Long): Flow<PersonWithPoints?> =
        combine(personDao.observeAll(), pointDao.observeByPerson(personId)) { people, points ->
            val person = people.firstOrNull { it.id == personId }?.toDomain() ?: return@combine null
            PersonWithPoints(
                person = person,
                talkingPoints = points.map { it.toDomain() }
            )
        }

    override fun observePersonWithPointsFiltered(personId: Long, category: String): Flow<PersonWithPoints?> =
        combine(personDao.observeAll(), pointDao.observeByPersonAndCategory(personId, category)) { people, points ->
            val person = people.firstOrNull { it.id == personId }?.toDomain() ?: return@combine null
            PersonWithPoints(
                person = person,
                talkingPoints = points.map { it.toDomain() }
            )
        }

    override fun observePendingCounts(): Flow<Map<Long, Int>> =
        pointDao.observePendingCounts().map { rows -> rows.associate { it.personId to it.pending } }

    override suspend fun addPerson(name: String, note: String): Long =
        personDao.insert(PersonEntity(name = name.trim(), note = note, updatedAt = System.currentTimeMillis()))

    override suspend fun updatePerson(person: Person) =
        personDao.update(person.copy(updatedAt = System.currentTimeMillis()).toEntity())

    override suspend fun deletePerson(id: Long) {
        personDao.deleteById(id) // talking points cascade via FK
    }

    override suspend fun addTalkingPoint(personId: Long, content: String, category: String): Long =
        pointDao.insert(TalkingPointEntity(personId = personId, content = content.trim(), category = category, createdAt = System.currentTimeMillis()))

    override suspend fun updateTalkingPoint(point: TalkingPoint) =
        pointDao.update(point.toEntity())

    override suspend fun toggleDiscussed(pointId: Long, isDiscussed: Boolean) {
        val current = pointDao.getById(pointId) ?: return
        pointDao.update(current.copy(isDiscussed = isDiscussed))
    }

    override suspend fun deleteTalkingPoint(id: Long) =
        pointDao.deleteById(id)
}