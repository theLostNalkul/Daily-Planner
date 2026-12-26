package com.momentum.feature.academics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.momentum.core.data.repository.MomentumRepository
import com.momentum.core.domain.AnalyticsCalculator
import com.momentum.core.model.AcademicMetrics
import com.momentum.core.model.AssessmentItem
import com.momentum.core.model.AssignmentItem
import com.momentum.core.model.SubjectItem
import com.momentum.core.model.SyllabusTopicItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SubjectSummary(
    val subject: SubjectItem,
    val metrics: AcademicMetrics,
    val topics: List<SyllabusTopicItem>,
    val assessments: List<AssessmentItem>,
    val assignments: List<AssignmentItem>,
)

data class AcademicsUiState(
    val summaries: List<SubjectSummary> = emptyList(),
    val selectedSubjectId: String? = null,
    val overallMetrics: AcademicMetrics? = null,
) {
    val selectedSummary: SubjectSummary?
        get() = summaries.firstOrNull { it.subject.id == selectedSubjectId }
}

@HiltViewModel
class AcademicsViewModel @Inject constructor(
    private val repository: MomentumRepository,
) : ViewModel() {

    private val selectedSubjectId = MutableStateFlow<String?>(null)

    val uiState: StateFlow<AcademicsUiState> = combine(
        repository.subjects,
        repository.syllabusTopics,
        repository.assessments,
        repository.assignments,
        selectedSubjectId,
    ) { subjects, topics, assessments, assignments, selectedId ->
        val summaries = subjects.map { subject ->
            val st = topics.filter { it.subjectId == subject.id }
            val sa = assessments.filter { it.subjectId == subject.id }
            val sg = assignments.filter { it.subjectId == subject.id }
            SubjectSummary(
                subject = subject,
                metrics = AnalyticsCalculator.computeAcademicMetrics(st, sa, sg),
                topics = st,
                assessments = sa,
                assignments = sg,
            )
        }
        AcademicsUiState(
            summaries = summaries,
            selectedSubjectId = selectedId,
            overallMetrics = AnalyticsCalculator.computeAcademicMetrics(topics, assessments, assignments),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AcademicsUiState(),
    )

    fun selectSubject(id: String?) { selectedSubjectId.value = id }

    fun saveSubject(subject: SubjectItem) {
        viewModelScope.launch { repository.saveSubject(subject) }
    }

    fun deleteSubject(subjectId: String) {
        viewModelScope.launch {
            repository.deleteSubject(subjectId)
            if (selectedSubjectId.value == subjectId) selectedSubjectId.value = null
        }
    }

    fun saveTopic(topic: SyllabusTopicItem) {
        viewModelScope.launch { repository.saveSyllabusTopic(topic) }
    }

    fun toggleTopic(topic: SyllabusTopicItem) {
        viewModelScope.launch {
            repository.saveSyllabusTopic(topic.copy(isCompleted = !topic.isCompleted))
        }
    }

    fun deleteTopic(id: String) {
        viewModelScope.launch { repository.deleteSyllabusTopic(id) }
    }

    fun saveAssessment(assessment: AssessmentItem) {
        viewModelScope.launch { repository.saveAssessment(assessment) }
    }

    fun deleteAssessment(id: String) {
        viewModelScope.launch { repository.deleteAssessment(id) }
    }

    fun saveAssignment(assignment: AssignmentItem) {
        viewModelScope.launch { repository.saveAssignment(assignment) }
    }

    fun toggleAssignment(assignment: AssignmentItem) {
        viewModelScope.launch {
            repository.saveAssignment(assignment.copy(isCompleted = !assignment.isCompleted))
        }
    }

    fun deleteAssignment(id: String) {
        viewModelScope.launch { repository.deleteAssignment(id) }
    }
}
