package com.momentum.core.data.local

import androidx.room.TypeConverter
import com.momentum.core.model.AssessmentKind
import com.momentum.core.model.FreezeEventType
import com.momentum.core.model.RecurrenceType
import com.momentum.core.model.SubjectAccent
import com.momentum.core.model.TaskCategory
import com.momentum.core.model.TaskPriority
import com.momentum.core.model.TaskStatus

class MomentumTypeConverters {
    @TypeConverter fun fromTaskCategory(v: TaskCategory): String = v.name
    @TypeConverter fun toTaskCategory(v: String): TaskCategory = TaskCategory.valueOf(v)

    @TypeConverter fun fromTaskStatus(v: TaskStatus): String = v.name
    @TypeConverter fun toTaskStatus(v: String): TaskStatus = TaskStatus.valueOf(v)

    @TypeConverter fun fromTaskPriority(v: TaskPriority): String = v.name
    @TypeConverter fun toTaskPriority(v: String): TaskPriority = TaskPriority.valueOf(v)

    @TypeConverter fun fromRecurrenceType(v: RecurrenceType): String = v.name
    @TypeConverter fun toRecurrenceType(v: String): RecurrenceType = RecurrenceType.valueOf(v)

    @TypeConverter fun fromAssessmentKind(v: AssessmentKind): String = v.name
    @TypeConverter fun toAssessmentKind(v: String): AssessmentKind = AssessmentKind.valueOf(v)

    @TypeConverter fun fromFreezeEventType(v: FreezeEventType): String = v.name
    @TypeConverter fun toFreezeEventType(v: String): FreezeEventType = FreezeEventType.valueOf(v)

    @TypeConverter fun fromSubjectAccent(v: SubjectAccent): String = v.name
    @TypeConverter fun toSubjectAccent(v: String): SubjectAccent = SubjectAccent.valueOf(v)
}
