package com.smartfinance.planner.presentation.prep

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartfinance.planner.domain.prep.model.Person
import com.smartfinance.planner.domain.prep.model.PersonWithPoints
import com.smartfinance.planner.domain.prep.model.TalkingPoint
import com.smartfinance.planner.domain.prep.repository.MeetingPrepRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PrepUiState(
    val people: List<Person> = emptyList(),
    val pendingCounts: Map<Long, Int> = emptyMap(),
    val searchQuery: String = ""
)

@HiltViewModel
@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class MeetingPrepViewModel @Inject constructor(
    private val repo: MeetingPrepRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedPersonId = MutableStateFlow<Long?>(null)
    private val _selectedCategory = MutableStateFlow("All")

    val uiState: StateFlow<PrepUiState> = combine(
        repo.observePeople(),
        repo.observePendingCounts(),
        searchQuery
    ) { people, pendingCounts, query ->
        val filtered = if (query.isBlank()) people else people.filter {
            it.name.contains(query.trim(), ignoreCase = true)
        }
        PrepUiState(
            people = filtered,
            pendingCounts = pendingCounts,
            searchQuery = query
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PrepUiState())

    val selectedPersonWithPoints: StateFlow<PersonWithPoints?> =
        combine(selectedPersonId, _selectedCategory) { id, category -> id to category }
            .flatMapLatest { (id, category) ->
                if (id == null) flowOf(null)
                else repo.observePersonWithPointsFiltered(id, category)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val selectedCategory: StateFlow<String> = _selectedCategory

    fun onCategoryChange(category: String) { _selectedCategory.value = category }

    fun onSearchQueryChange(query: String) { searchQuery.value = query }

    fun selectPerson(id: Long?) { selectedPersonId.value = id }

    fun addPerson(name: String, note: String = "") {
        if (name.isBlank()) return
        viewModelScope.launch { repo.addPerson(name, note) }
    }

    fun deletePerson(id: Long) {
        viewModelScope.launch { repo.deletePerson(id) }
    }

    fun updatePerson(person: Person) {
        if (person.name.isBlank()) return
        viewModelScope.launch { repo.updatePerson(person) }
    }

    fun addTalkingPoint(personId: Long, content: String, category: String = "General") {
        if (content.isBlank()) return
        viewModelScope.launch { repo.addTalkingPoint(personId, content, category) }
    }

    fun toggleDiscussed(point: TalkingPoint) {
        viewModelScope.launch { repo.toggleDiscussed(point.id, !point.isDiscussed) }
    }

    fun updateTalkingPoint(point: TalkingPoint) {
        if (point.content.isBlank()) return
        viewModelScope.launch { repo.updateTalkingPoint(point) }
    }

    fun deleteTalkingPoint(id: Long) {
        viewModelScope.launch { repo.deleteTalkingPoint(id) }
    }
}