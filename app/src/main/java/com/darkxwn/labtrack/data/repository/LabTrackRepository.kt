package com.darkxwn.labtrack.data.repository

import androidx.room.withTransaction
import com.darkxwn.labtrack.data.local.DisciplineEntity
import com.darkxwn.labtrack.data.local.LabTrackDatabase
import com.darkxwn.labtrack.data.local.WorkItemEntity
import com.darkxwn.labtrack.data.settings.SettingsRepository
import com.darkxwn.labtrack.domain.backup.BackupSerializer
import com.darkxwn.labtrack.domain.backup.ImportMode
import com.darkxwn.labtrack.domain.backup.ImportSummary
import com.darkxwn.labtrack.domain.model.BaseAccentColor
import com.darkxwn.labtrack.domain.model.Discipline
import com.darkxwn.labtrack.domain.model.DisciplineTeachersCodec
import com.darkxwn.labtrack.domain.model.DisciplineWithWorks
import com.darkxwn.labtrack.domain.model.NewSemesterResetOptions
import com.darkxwn.labtrack.domain.model.PairTimeDefaults
import com.darkxwn.labtrack.domain.model.ScheduleCodec
import com.darkxwn.labtrack.domain.model.WorkItem
import com.darkxwn.labtrack.domain.model.WorkOrdering
import com.darkxwn.labtrack.domain.model.WorkStatus
import com.darkxwn.labtrack.domain.model.WorkType
import com.darkxwn.labtrack.notifications.AndroidAlarmScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.util.UUID

class LabTrackRepository(
    private val database: LabTrackDatabase,
    private val settingsRepository: SettingsRepository,
    private val alarmScheduler: AndroidAlarmScheduler
) {
    private val disciplineDao = database.disciplineDao()
    private val workItemDao = database.workItemDao()

    val disciplinesWithWorks: Flow<List<DisciplineWithWorks>> = combine(
        disciplineDao.observeAll(),
        workItemDao.observeAll()
    ) { disciplines, works ->
        val worksByDiscipline = works.map { it.toDomain() }.groupBy { it.disciplineId }
        disciplines.map { entity ->
            val domain = entity.toDomain()
            DisciplineWithWorks(
                discipline = domain,
                works = WorkOrdering.sort(worksByDiscipline[domain.id].orEmpty())
            )
        }
    }

    suspend fun getAllDisciplinesWithWorks(): List<DisciplineWithWorks> {
        val disciplines = disciplineDao.getAll()
        val worksByDiscipline = workItemDao.getAll().map { it.toDomain() }.groupBy { it.disciplineId }
        return disciplines.map { entity ->
            val domain = entity.toDomain()
            DisciplineWithWorks(
                discipline = domain,
                works = WorkOrdering.sort(worksByDiscipline[domain.id].orEmpty())
            )
        }
    }

    suspend fun loadDiscipline(id: Long): Discipline? =
        disciplineDao.getById(id)?.toDomain()

    suspend fun saveDiscipline(
        discipline: Discipline,
        initialWorks: List<WorkItem>? = null
    ): Long {
        val now = System.currentTimeMillis()
        val uid = discipline.uid.ifBlank { UUID.randomUUID().toString() }
        val savedId = database.withTransaction {
            val id = if (discipline.id > 0L) {
                disciplineDao.update(
                    discipline.copy(
                        uid = uid,
                        colorArgb = BaseAccentColor.normalizeOpaqueArgb(discipline.colorArgb),
                        updatedAtEpochMillis = now
                    ).toEntity()
                )
                discipline.id
            } else {
                disciplineDao.insert(
                    discipline.copy(
                        id = 0L,
                        uid = uid,
                        colorArgb = BaseAccentColor.normalizeOpaqueArgb(discipline.colorArgb),
                        createdAtEpochMillis = now,
                        updatedAtEpochMillis = now
                    ).toEntity()
                )
            }
            if (initialWorks != null && initialWorks.isNotEmpty() && discipline.id <= 0L) {
                val entities = initialWorks.mapIndexed { idx, w ->
                    w.copy(
                        id = 0L,
                        uid = w.uid.ifBlank { UUID.randomUUID().toString() },
                        disciplineId = id,
                        disciplineUid = uid,
                        orderIndex = idx,
                        updatedAtEpochMillis = now
                    ).toEntity()
                }
                workItemDao.insertAll(entities)
            }
            id
        }
        val teacherNames = DisciplineTeachersCodec.decode(discipline.teacher)
        teacherNames.forEach { name ->
            settingsRepository.addTeacher(name)
        }
        rescheduleAllAlarms()
        return savedId
    }

    suspend fun renameTeacherEverywhere(oldName: String, newName: String) {
        val trimmedOld = oldName.trim()
        val trimmedNew = newName.trim()
        if (trimmedOld.isEmpty() || trimmedNew.isEmpty()) return
        val now = System.currentTimeMillis()
        database.withTransaction {
            disciplineDao.getAll().forEach { entity ->
                val list = DisciplineTeachersCodec.decode(entity.teacher)
                if (list.any { it.equals(trimmedOld, ignoreCase = true) }) {
                    val updated = list.map { if (it.equals(trimmedOld, ignoreCase = true)) trimmedNew else it }
                    disciplineDao.update(
                        entity.copy(
                            teacher = DisciplineTeachersCodec.encode(updated),
                            updatedAtEpochMillis = now
                        )
                    )
                }
            }
        }
        settingsRepository.renameTeacher(trimmedOld, trimmedNew)
    }

    suspend fun performNewSemesterReset(options: NewSemesterResetOptions) {
        if (!options.hasAnySelected) return
        val now = System.currentTimeMillis()
        database.withTransaction {
            if (options.resetDisciplinesAndWorks) {
                workItemDao.deleteAll()
                disciplineDao.deleteAll()
            } else {
                if (options.resetSchedule || options.resetTeachers) {
                    disciplineDao.getAll().forEach { entity ->
                        val nextSchedule = if (options.resetSchedule) "[]" else entity.scheduleJson
                        val nextTeacher = if (options.resetTeachers) "" else entity.teacher
                        disciplineDao.update(
                            entity.copy(
                                scheduleJson = nextSchedule,
                                teacher = nextTeacher,
                                updatedAtEpochMillis = now
                            )
                        )
                    }
                }
            }
        }
        if (options.resetSchedule) {
            settingsRepository.setClassScheduleEnabled(false)
            settingsRepository.setClassPairTimes(PairTimeDefaults.DEFAULT_PAIRS)
        }
        if (options.resetTeachers) {
            settingsRepository.setTeachers(emptyList())
        }
        rescheduleAllAlarms()
    }

    suspend fun deleteDiscipline(disciplineId: Long) {
        disciplineDao.deleteById(disciplineId)
        rescheduleAllAlarms()
    }

    suspend fun saveWorkItem(work: WorkItem): Long {
        val now = System.currentTimeMillis()
        val savedId = database.withTransaction {
            if (work.id > 0L) {
                workItemDao.update(work.copy(updatedAtEpochMillis = now).toEntity())
                work.id
            } else {
                val existing = workItemDao.getByDisciplineId(work.disciplineId)
                val discUid = work.disciplineUid.ifBlank {
                    disciplineDao.getById(work.disciplineId)?.uid.orEmpty()
                }
                val insertOrderIndex = if (work.type == WorkType.COURSEWORK) {
                    (existing.maxOfOrNull { it.orderIndex } ?: -1) + 1
                } else {
                    val regular = existing.filter { WorkType.fromRaw(it.type) != WorkType.COURSEWORK }
                    val coursework = existing.filter { WorkType.fromRaw(it.type) == WorkType.COURSEWORK }
                    val nextRegular = (regular.maxOfOrNull { it.orderIndex } ?: -1) + 1
                    var cwIdx = nextRegular + 1
                    coursework.sortedWith(compareBy<WorkItemEntity>({ it.orderIndex }, { it.id })).forEach { cw ->
                        if (cw.orderIndex < cwIdx) {
                            workItemDao.update(cw.copy(orderIndex = cwIdx, updatedAtEpochMillis = now))
                        }
                        cwIdx++
                    }
                    nextRegular
                }
                workItemDao.insert(
                    work.copy(
                        id = 0L,
                        uid = work.uid.ifBlank { UUID.randomUUID().toString() },
                        disciplineUid = discUid,
                        orderIndex = insertOrderIndex,
                        updatedAtEpochMillis = now
                    ).toEntity()
                )
            }
        }
        rescheduleAllAlarms()
        return savedId
    }

    suspend fun addWorkBatch(
        disciplineId: Long,
        type: WorkType,
        prefix: String,
        count: Int
    ) {
        val safeCount = count.coerceIn(1, 50)
        val now = System.currentTimeMillis()
        database.withTransaction {
            val disc = disciplineDao.getById(disciplineId) ?: return@withTransaction
            val existing = workItemDao.getByDisciplineId(disciplineId)
            val existingSameTypeCount = existing.count { WorkType.fromRaw(it.type) == type }
            val startOrderIndex = if (type == WorkType.COURSEWORK) {
                (existing.maxOfOrNull { it.orderIndex } ?: -1) + 1
            } else {
                val regular = existing.filter { WorkType.fromRaw(it.type) != WorkType.COURSEWORK }
                val coursework = existing.filter { WorkType.fromRaw(it.type) == WorkType.COURSEWORK }
                val nextRegular = (regular.maxOfOrNull { it.orderIndex } ?: -1) + 1
                var cwIdx = nextRegular + safeCount
                coursework.sortedWith(compareBy<WorkItemEntity>({ it.orderIndex }, { it.id })).forEach { cw ->
                    if (cw.orderIndex < cwIdx) {
                        workItemDao.update(cw.copy(orderIndex = cwIdx, updatedAtEpochMillis = now))
                    }
                    cwIdx++
                }
                nextRegular
            }
            var orderIndex = startOrderIndex
            val entities = (1..safeCount).map { idx ->
                val number = existingSameTypeCount + idx
                val title = if (safeCount == 1 && type == WorkType.COURSEWORK && existingSameTypeCount == 0) {
                    prefix
                } else {
                    "$prefix №$number"
                }
                WorkItemEntity(
                    uid = UUID.randomUUID().toString(),
                    disciplineId = disciplineId,
                    disciplineUid = disc.uid,
                    type = type.name,
                    title = title,
                    orderIndex = orderIndex++,
                    status = WorkStatus.NOT_SUBMITTED.name,
                    note = "",
                    updatedAtEpochMillis = now
                )
            }
            workItemDao.insertAll(entities)
        }
        rescheduleAllAlarms()
    }

    suspend fun updateWorkStatus(workId: Long, status: WorkStatus) {
        val existing = workItemDao.getById(workId) ?: return
        val normalized = status.normalizeFor(WorkType.fromRaw(existing.type))
        workItemDao.updateStatus(workId, normalized.name, System.currentTimeMillis())
        rescheduleAllAlarms()
    }

    suspend fun deleteWorkItem(workId: Long) {
        workItemDao.deleteById(workId)
        rescheduleAllAlarms()
    }

    suspend fun exportBackupJson(): String {
        val disciplines = disciplineDao.getAll().map { it.toDomain() }
        val works = workItemDao.getAll().map { it.toDomain() }
        val settings = settingsRepository.getCurrentSettings()
        return BackupSerializer.encode(
            disciplines = disciplines,
            works = works,
            settings = settings
        )
    }

    suspend fun importBackupJson(rawJson: String, mode: ImportMode): Result<ImportSummary> {
        val parsedResult = BackupSerializer.decode(rawJson)
        val parsed = parsedResult.getOrElse { return Result.failure(it) }

        val summary = runCatching {
            database.withTransaction {
                if (mode == ImportMode.REPLACE) {
                    workItemDao.deleteAll()
                    disciplineDao.deleteAll()
                }

                val uidToId = mutableMapOf<String, Long>()
                var importedDisciplines = 0
                var importedWorks = 0

                if (mode == ImportMode.MERGE) {
                    disciplineDao.getAll().forEach { uidToId[it.uid] = it.id }
                }

                for (d in parsed.disciplines) {
                    val existing = disciplineDao.getByUid(d.uid)
                    if (existing != null) {
                        disciplineDao.update(
                            d.copy(id = existing.id).toEntity()
                        )
                        uidToId[d.uid] = existing.id
                    } else {
                        val insertedId = disciplineDao.insert(d.copy(id = 0L).toEntity())
                        uidToId[d.uid] = insertedId
                    }
                    importedDisciplines++
                }

                for (w in parsed.works) {
                    val parentId = uidToId[w.disciplineUid] ?: continue
                    val existing = workItemDao.getByUid(w.uid)
                    if (existing != null) {
                        workItemDao.update(
                            w.copy(id = existing.id, disciplineId = parentId).toEntity()
                        )
                    } else {
                        workItemDao.insert(
                            w.copy(id = 0L, disciplineId = parentId).toEntity()
                        )
                    }
                    importedWorks++
                }

                ImportSummary(
                    importedDisciplinesCount = importedDisciplines,
                    importedWorksCount = importedWorks
                )
            }
        }

        if (summary.isSuccess) {
            parsed.settings?.let { importedSettings ->
                if (mode == ImportMode.REPLACE) {
                    settingsRepository.applyBackupSettings(importedSettings)
                }
            }
            rescheduleAllAlarms()
        }

        return summary
    }

    suspend fun rescheduleAllAlarms() {
        val items = getAllDisciplinesWithWorks()
        val settings = settingsRepository.getCurrentSettings()
        alarmScheduler.rescheduleAll(items, settings)
    }

    private fun DisciplineEntity.toDomain(): Discipline = Discipline(
        id = id,
        uid = uid,
        name = name,
        teacher = teacher,
        colorArgb = BaseAccentColor.normalizeOpaqueArgb(colorArgb),
        schedule = ScheduleCodec.decode(scheduleJson),
        note = note,
        createdAtEpochMillis = createdAtEpochMillis,
        updatedAtEpochMillis = updatedAtEpochMillis
    )

    private fun Discipline.toEntity(): DisciplineEntity = DisciplineEntity(
        id = id,
        uid = uid,
        name = name,
        teacher = teacher,
        colorArgb = BaseAccentColor.normalizeOpaqueArgb(colorArgb),
        scheduleJson = ScheduleCodec.encode(schedule),
        note = note,
        createdAtEpochMillis = createdAtEpochMillis,
        updatedAtEpochMillis = updatedAtEpochMillis
    )

    private fun WorkItemEntity.toDomain(): WorkItem = WorkItem(
        id = id,
        uid = uid,
        disciplineId = disciplineId,
        disciplineUid = disciplineUid,
        type = WorkType.fromRaw(type),
        title = title,
        orderIndex = orderIndex,
        status = WorkStatus.fromRaw(status),
        note = note,
        updatedAtEpochMillis = updatedAtEpochMillis
    )

    private fun WorkItem.toEntity(): WorkItemEntity = WorkItemEntity(
        id = id,
        uid = uid,
        disciplineId = disciplineId,
        disciplineUid = disciplineUid,
        type = type.name,
        title = title,
        orderIndex = orderIndex,
        status = status.name,
        note = note,
        updatedAtEpochMillis = updatedAtEpochMillis
    )
}
