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

    @Test
    fun `addTalkingPoint saves category and filters by category`() = runBlocking {
        val ramId = repo.addPerson("Ram")

        repo.addTalkingPoint(ramId, "Pay rent", "Money")
        repo.addTalkingPoint(ramId, "Fix deadline", "Urgent")
        repo.addTalkingPoint(ramId, "Catch up", "General")

        // Default add (no category) -> General
        repo.addTalkingPoint(ramId, "Small talk")

        // Filter: All returns 4
        val all = repo.observePersonWithPointsFiltered(ramId, "All").first()?.talkingPoints
        assertNotNull(all)
        assertEquals(4, all!!.size)

        // Filter: Money returns 1
        val money = repo.observePersonWithPointsFiltered(ramId, "Money").first()?.talkingPoints
        assertEquals(1, money!!.size)
        assertEquals("Pay rent", money.first().content)
        assertEquals("Money", money.first().category)

        // Filter: Urgent returns 1
        val urgent = repo.observePersonWithPointsFiltered(ramId, "Urgent").first()?.talkingPoints
        assertEquals(1, urgent!!.size)
        assertEquals("Fix deadline", urgent.first().content)

        // Filter: General returns 2 (the explicit General + default)
        val general = repo.observePersonWithPointsFiltered(ramId, "General").first()?.talkingPoints
        assertEquals(2, general!!.size)

        // Filter: Personal returns 0
        val personal = repo.observePersonWithPointsFiltered(ramId, "Personal").first()?.talkingPoints
        assertEquals(0, personal!!.size)
    }

    @Test
    fun `pre-existing points default to General category`() = runBlocking {
        val ramId = repo.addPerson("Ram")
        val id = repo.addTalkingPoint(ramId, "Legacy point") // no category -> General
        val point = repo.observePersonWithPointsFiltered(ramId, "All").first()?.talkingPoints?.first { it.id == id }
        assertNotNull(point)
        assertEquals("General", point!!.category)
    }

    @Test
    fun `edit person updates name and note and bumps updatedAt`() = runBlocking {
        val id = repo.addPerson("Ram", "old note")
        val before = repo.observePeople().first().first { it.id == id }

        repo.updatePerson(before.copy(name = "Ramesh", note = "new note"))

        val after = repo.observePeople().first().first { it.id == id }
        assertEquals("Ramesh", after.name)
        assertEquals("new note", after.note)
        assertTrue(after.updatedAt >= before.updatedAt)
    }

    @Test
    fun `delete person removes them and their points`() = runBlocking {
        val id = repo.addPerson("Ram", "")
        repo.addTalkingPoint(id, "point A")
        repo.addTalkingPoint(id, "point B")

        assertNotNull(repo.observePeopleSearch("Ram").first().firstOrNull { it.id == id })

        repo.deletePerson(id)

        assertNull(repo.observePeopleSearch("Ram").first().firstOrNull { it.id == id })
        assertNull(repo.observePersonWithPoints(id).first())
    }

    @Test
    fun `edit talking point updates content and category`() = runBlocking {
        val ramId = repo.addPerson("Ram")
        val id = repo.addTalkingPoint(ramId, "old content", "General")

        val before = repo.observePersonWithPointsFiltered(ramId, "All").first()?.talkingPoints?.first { it.id == id }
        assertNotNull(before)
        repo.updateTalkingPoint(before!!.copy(content = "new content", category = "Money"))

        val after = repo.observePersonWithPointsFiltered(ramId, "All").first()?.talkingPoints?.first { it.id == id }
        assertNotNull(after)
        assertEquals("new content", after!!.content)
        assertEquals("Money", after.category)
        // Still present, not duplicated
        assertEquals(1, repo.observePersonWithPointsFiltered(ramId, "All").first()?.talkingPoints?.size)
    }

    @Test
    fun `delete talking point removes only that point`() = runBlocking {
        val ramId = repo.addPerson("Ram")
        val a = repo.addTalkingPoint(ramId, "point A", "Work")
        val b = repo.addTalkingPoint(ramId, "point B", "Money")

        repo.deleteTalkingPoint(a)

        val remaining = repo.observePersonWithPointsFiltered(ramId, "All").first()?.talkingPoints
        assertNotNull(remaining)
        assertEquals(1, remaining!!.size)
        assertEquals("point B", remaining.first().content)
        // The deleted id is gone
        assertNull(repo.observePersonWithPointsFiltered(ramId, "All").first()?.talkingPoints?.firstOrNull { it.id == a })
        // b still present
        assertNotNull(repo.observePersonWithPointsFiltered(ramId, "Money").first()?.talkingPoints?.firstOrNull { it.id == b })
    }
}