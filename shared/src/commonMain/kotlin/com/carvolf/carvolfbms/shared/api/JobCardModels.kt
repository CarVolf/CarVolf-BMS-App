package com.carvolf.carvolfbms.shared.api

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
    /** Requested services: the job card's tasks, in order. Older servers send none. */
    val requests: List<String> = emptyList(),
    /** The visit's service advisor. */
    val advisor: String? = null,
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
    val engineerStaffId: String? = null,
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
    val unit: String = "nos",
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
    /** Add requested services and add or remove service, part, labour and other-charge lines (an open job card). */
    val editLines: Boolean = false,
    /** Add or remove inspection points (any job card not closed or locked). */
    val inspect: Boolean = false,
    /** Change the engineer (any job card not delivered, returned or cancelled). Older servers can't, and don't send it. */
    val assign: Boolean = false,
)

/** GET /api/v1/options/job-card-engineers: who Assign Engineer offers. */
@Serializable
data class EngineerOptions(val staff: List<StaffOption>)

/** "" for nobody. */
@Serializable
internal data class EngineerBody(val engineerStaffId: String)

@Serializable
internal data class TaskStatusBody(val status: String)

@Serializable
internal data class RequestBody(val text: String)

/** A part a catalogue service brings onto the job card. [unitPrice] paise before GST, [taxRate] basis points. */
@Serializable
data class ServicePart(
    val partId: String,
    val name: String,
    val partNumber: String? = null,
    val unit: String = "nos",
    val quantity: String = "1",
    val unitPrice: Long,
    val taxRate: Int,
    val available: String = "0",
    /** The server's in-stock flag; when the garage doesn't track quantity [available] is "0", so read this. */
    val inStock: Boolean? = null,
) {
    /** [inStock], or for older servers anything available. */
    val isInStock: Boolean get() = inStock ?: ((available.toDoubleOrNull() ?: 0.0) > 0.0)
}

@Serializable
data class JobCardRef(val id: String, val number: String)

/**
 * GET /api/v1/options/job-card-lines: what the line picker offers at one branch, cut to the parts that fit the car.
 * [servicesEnabled] false: the garage adds work as labour, and service lines are refused.
 * [trackQuantity] false: the garage doesn't count stock; show [CataloguePart.isInStock] / [ServicePart.isInStock]
 * only, never a quantity. Older servers don't send it: they always count.
 */
@Serializable
data class JobCardLineOptions(
    val jobCard: JobCardRef? = null,
    val servicesEnabled: Boolean = true,
    val services: List<CatalogueService> = emptyList(),
    val parts: List<CataloguePart> = emptyList(),
    val chargeKinds: List<Choice> = emptyList(),
    val gstRates: List<Int> = GST_RATES,
    val trackQuantity: Boolean = true,
    /** true: [parts] is cut to what fits the car. false: it holds every part, because all=1 asked for them or the server couldn't tell which fit. */
    val filteredByVehicle: Boolean = true,
    /** false: the car's brand isn't in the Vehicle Master. null: no vehicle was given, or an older server that doesn't say. */
    val vehicleInMaster: Boolean? = null,
) {
    /**
     * The car's brand isn't in the Vehicle Master, so nothing says which parts fit it. An older server only shows it
     * by not cutting the list, so read this from an answer asked for without all=1, which is never cut.
     */
    val brandNotInMaster: Boolean get() = vehicleInMaster?.not() ?: !filteredByVehicle
}

@Serializable
data class ServicePartBody(val partId: String, val quantity: String)

/**
 * POST /api/v1/job-cards/{id}/lines, the web's addLineSchema. Money is rupee text, [taxRate] basis-point text.
 * Fields a kind doesn't use stay null and aren't sent. Build one with [service], [inventoryPart], [outsidePart]
 * or [charge] so each kind carries exactly the fields the server expects.
 */
@Serializable
data class AddLineBody(
    val kind: String,
    val garageServiceId: String? = null,
    val partId: String? = null,
    val description: String? = null,
    val quantity: String? = null,
    val unitPrice: String,
    val discount: String,
    val taxRate: String? = null,
    val parts: List<ServicePartBody>? = null,
) {
    companion object {
        fun service(garageServiceId: String, quantity: String, unitPrice: String, discount: String, parts: List<ServicePartBody>) =
            AddLineBody(kind = "service", garageServiceId = garageServiceId, quantity = quantity.trim(), unitPrice = unitPrice.trim(), discount = discount.trim(), parts = parts)

        /** From inventory: reserves stock now. The server takes the name and GST rate from the catalogue. */
        fun inventoryPart(partId: String, quantity: String, unitPrice: String, discount: String) =
            AddLineBody(kind = "part", partId = partId, quantity = quantity.trim(), unitPrice = unitPrice.trim(), discount = discount.trim())

        /** Bought outside, typed by name: billed, never taken from stock. */
        fun outsidePart(description: String, quantity: String, unitPrice: String, discount: String, taxRate: String) =
            AddLineBody(kind = "part", partId = "", description = description.trim(), quantity = quantity.trim(), unitPrice = unitPrice.trim(), discount = discount.trim(), taxRate = taxRate)

        /** [kind]: labour or other. One price for the job. */
        fun charge(kind: String, description: String, unitPrice: String, discount: String, taxRate: String) =
            AddLineBody(kind = kind, description = description.trim(), unitPrice = unitPrice.trim(), discount = discount.trim(), taxRate = taxRate)
    }
}

/** A photo ready to upload: JPEG bytes, already scaled down on the phone. */
class PhotoUpload(val bytes: ByteArray, val fileName: String = "inspection.jpg", val contentType: String = "image/jpeg")

/** An inspection point's condition, as the web's: ok, attention or issue. */
val INSPECTION_RESULTS: List<String> = listOf("ok", "attention", "issue")
