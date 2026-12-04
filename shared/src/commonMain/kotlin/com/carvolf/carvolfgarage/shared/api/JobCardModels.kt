package com.carvolf.carvolfgarage.shared.api

import kotlinx.serialization.Serializable

/** One row of GET /api/v1/job-cards. */
@Serializable
data class JobCardRow(
    val id: String,
    val number: String,
    val jobNumber: String,
    val customerName: String,
    val customerPhone: String,
    val vehicle: String,
    val registrationNo: String,
    val engineer: String? = null,
    val bay: String? = null,
    val startedAt: String? = null,
    val expectedDeliveryAt: String? = null,
    val overdue: Boolean = false,
    val status: String,
)

@Serializable
data class JobCardTabCounts(
    val in_progress: Int = 0,
    val awaiting_parts: Int = 0,
    val awaiting_qc: Int = 0,
    val all: Int = 0,
)

@Serializable
data class JobCardPage(
    val rows: List<JobCardRow>,
    val total: Int,
    val tabCounts: JobCardTabCounts = JobCardTabCounts(),
    val page: Int = 1,
    val size: Int = 25,
)

/** GET /api/v1/job-cards/{id}: the workshop view. Prices stay on the web. */
@Serializable
data class JobCardDetail(
    val id: String,
    val number: String,
    val status: String,
    val isLocked: Boolean = false,
    val instructions: String? = null,
    val startedAt: String? = null,
    val expectedDeliveryAt: String? = null,
    val completedAt: String? = null,
    val engineer: String? = null,
    val bay: String? = null,
    val job: JobInfo,
    val customer: CustomerBrief,
    val vehicle: VehicleBrief,
    val tasks: List<JobTask> = emptyList(),
    val lines: List<JobLine> = emptyList(),
    val inspectionPoints: List<InspectionPoint> = emptyList(),
    val actions: JobCardActions = JobCardActions(),
    /** QC is on for the garage: completing sends the job card to QC instead of locking it. */
    val qc: Boolean = false,
)

@Serializable
data class JobInfo(
    val id: String,
    val jobNumber: String,
    val complaint: String? = null,
    val odometerIn: Int? = null,
    val fuelIn: String? = null,
    val checkedInAt: String? = null,
    val advisor: String? = null,
)

@Serializable
data class CustomerBrief(val name: String, val phone: String)

@Serializable
data class VehicleBrief(
    val registrationNo: String,
    val make: String,
    val model: String,
    val variant: String? = null,
    val fuelType: String? = null,
    val colour: String? = null,
    val year: Int? = null,
)

@Serializable
data class JobTask(
    val id: String,
    val title: String,
    val action: String? = null,
    val status: String,
    val estimatedMinutes: Int? = null,
    val completedAt: String? = null,
)

@Serializable
data class JobLine(
    val id: String,
    val kind: String,
    val description: String,
    val partNumber: String? = null,
    val quantity: String,
    val unit: String,
    val availability: String? = null,
)

@Serializable
data class InspectionPoint(
    val id: String,
    val title: String,
    val result: String? = null,
    val note: String? = null,
    val photoUrl: String? = null,
    val author: String? = null,
    val createdAt: String? = null,
)

/** Which workflow buttons apply for this person; the server still checks each step. */
@Serializable
data class JobCardActions(
    val start: Boolean = false,
    val pause: Boolean = false,
    val resume: Boolean = false,
    val complete: Boolean = false,
    val updateTasks: Boolean = false,
)

@Serializable
internal data class TaskStatusBody(val status: String)
