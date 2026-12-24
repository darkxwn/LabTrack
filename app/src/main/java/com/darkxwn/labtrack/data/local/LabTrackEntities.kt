package com.darkxwn.labtrack.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "disciplines",
    indices = [Index(value = ["uid"], unique = true)]
)
data class DisciplineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val uid: String,
    val name: String,
    val teacher: String,
    val colorArgb: Long,
    val scheduleJson: String,
    val note: String,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long
)

@Entity(
    tableName = "works",
    foreignKeys = [
        ForeignKey(
            entity = DisciplineEntity::class,
            parentColumns = ["id"],
            childColumns = ["disciplineId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["uid"], unique = true),
        Index(value = ["disciplineId"])
    ]
)
data class WorkItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val uid: String,
    val disciplineId: Long,
    val disciplineUid: String,
    val type: String,
    val title: String,
    val orderIndex: Int,
    val status: String,
    val note: String,
    val updatedAtEpochMillis: Long
)
