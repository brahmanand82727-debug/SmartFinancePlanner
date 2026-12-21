package com.smartfinance.planner.presentation.prep

import androidx.room.Room
import com.smartfinance.planner.data.local.database.AppDatabase
import com.smartfinance.planner.data.repository.MeetingPrepRepositoryImpl
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MeetingPrepRepositoryTest {

    private lateinit var db: AppDatabase
    private lateinit var repo: MeetingPrepRepositoryImpl

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            RuntimeEnvironment.getApplication(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        repo = MeetingPrepRepositoryImpl(db.personDao(), db.talkingPointDao())
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun `add person Ram with multiple talking points and toggle pending to discussed`() = runBlocking {
        val ramId = repo.addPerson("Ram", "Manager")
        assertTrue(ramId > 0)

        val p1 = repo.addTalkingPoint(ramId, "Discuss Q3 roadmap")
        val p2 = repo.addTalkingPoint(ramId, "Review budget")
        val p3 = repo.addTalkingPoint(ramId, "Align on timeline")
        assertTrue(p1 > 0 && p2 > 0 && p3 > 0)

        // Initially all Pending (isDiscussed = false)
        val points = repo.observePersonWithPoints(ramId)?.first()?.talkingPoints
        assertNotNull(points)
        assertEquals(3, points!!.size)
        points.forEach { assertFalse(it.isDiscussed) }

        // Toggle the first point Pending -> Discussed
        repo.toggleDiscussed(p1, isDiscussed = true)
        val after = repo.observePersonWithPoints(ramId)?.first()?.talkingPoints
        assertNotNull(after)
        assertEquals(3, after!!.size)
        assertTrue(after.first { it.id == p1 }.isDiscussed)
        assertFalse(after.first { it.id == p2 }.isDiscussed)

        // Pending count should be 2
        val pending = repo.observePendingCounts().first()[ramId]
        assertEquals(2, pending)
    }

    @Test
    fun `search by person name matches`() = runBlocking {
        repo.addPerson("Ram", "")
        repo.addPerson("Ramesh", "")
        repo.addPerson("Sita", "")

        val results = repo.observePeopleSearch("Ram").first()
        val names = results.map { it.name }
        assertTrue(names.contains("Ram"))
        assertTrue(names.contains("Ramesh"))
        assertFalse(names.contains("Sita"))

        // Blank search returns everyone
        assertEquals(3, repo.observePeopleSearch("").first().size)
    }

    @Test
    fun `person list exposes pending counts per person`() = runBlocking {
        val ramId = repo.addPerson("Ram")
        repo.addTalkingPoint(ramId, "point A")
        repo.addTalkingPoint(ramId, "point B")
        repo.addTalkingPoint(ramId, "point C")

        assertEquals(3, repo.observePendingCounts().first()[ramId])

        val firstPointId = repo.observePersonWithPoints(ramId)?.first()?.talkingPoints?.first()?.id
        repo.toggleDiscussed(firstPointId ?: -1, true)
        assertEquals(2, repo.observePendingCounts().first()[ramId])
    }

    @Test
    fun `deleting a person cascades talking points`() = runBlocking {
        val ramId = repo.addPerson("Ram")
        repo.addTalkingPoint(ramId, "point A")
        repo.addTalkingPoint(ramId, "point B")

        assertEquals(2, repo.observePersonWithPoints(ramId)?.first()?.talkingPoints?.size)

        repo.deletePerson(ramId)

        // Person gone; points cascade-deleted (FK ON DELETE CASCADE)
        assertNull(repo.observePersonWithPoints(ramId).first())
    }

    @Test
    fun `domain person mapping trims name and preserves note`() = runBlocking {
        val id = repo.addPerson("  Priya  ", " note ")
        val priya = repo.observePeople().first().first { it.id == id }
        assertEquals("Priya", priya.name) // trimmed
        assertEquals(" note ", priya.note) // note preserved as-is
        assertNotNull(priya.updatedAt)
    }
}