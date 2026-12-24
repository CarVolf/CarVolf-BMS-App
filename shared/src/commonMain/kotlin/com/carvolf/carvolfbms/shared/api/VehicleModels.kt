package com.carvolf.carvolfbms.shared.api

import kotlinx.serialization.Serializable

/** The Vehicles list's status filter, as the web's: in the workshop (an open job), active or inactive. */
enum class VehicleStatusFilter(val key: String) { InWorkshop("in_workshop"), Active("active"), Inactive("inactive") }

@Serializable
data class VehicleOwnerRef(val id: String, val name: String, val phone: String, val code: String? = null)

/** One row of GET /api/v1/vehicles and POST /api/v1/vehicles/search. [status]: in_workshop, active or inactive. */
@Serializable
data class VehicleRow(
    val id: String,
    val registrationNo: String,
    val make: String,
    val model: String,
    val variant: String? = null,
    val year: Int? = null,
    val fuel: String? = null,
    val fuelName: String? = null,
    val status: String,
    val owner: VehicleOwnerRef,
    /** ISO time its last (not cancelled) visit checked in. */
    val lastService: String? = null,
    /** The last odometer reading. Older servers don't send it. */
    val odometerKm: Int? = null,
)

@Serializable
data class VehiclePage(val rows: List<VehicleRow>, val total: Int, val page: Int = 1, val size: Int = 25)

@Serializable
data class VehicleInsurance(val provider: String? = null, val policyNo: String? = null, val expiry: String? = null)

@Serializable
data class VehicleNextService(val due: String? = null, val km: Int? = null)

/** A visit on the vehicle page: [stage] is the job's stage key (Statuses.jobStage on the web). */
@Serializable
data class VehicleVisit(
    val id: String,
    val jobNumber: String,
    val stage: String,
    val checkedInAt: String? = null,
    val complaint: String? = null,
    val odometerIn: Int? = null,
)

/** GET /api/v1/vehicles/{id}: the web's vehicle page. Dates without a time are "YYYY-MM-DD". */
@Serializable
data class VehicleDetail(
    val id: String,
    val registrationNo: String,
    val make: String,
    val model: String,
    val variant: String? = null,
    val year: Int? = null,
    val fuel: String? = null,
    val fuelName: String? = null,
    val transmission: String? = null,
    val transmissionName: String? = null,
    val colour: String? = null,
    val vin: String? = null,
    val engineNo: String? = null,
    val odometerKm: Int? = null,
    val status: String,
    val openJobs: Int = 0,
    val lastService: String? = null,
    val owner: VehicleOwnerRef,
    val insurance: VehicleInsurance = VehicleInsurance(),
    val pucExpiry: String? = null,
    val rcExpiry: String? = null,
    val warrantyExpiry: String? = null,
    val nextService: VehicleNextService = VehicleNextService(),
    val notes: String? = null,
    val jobs: List<VehicleVisit> = emptyList(),
)

/** PATCH /api/v1/vehicles/{id}'s answer: the saved vehicle, or [existing], which already has the new registration; then nothing was saved. */
@Serializable
data class UpdatedVehicle(val id: String? = null, val existing: ExistingVehicle? = null)

/** POST /api/v1/vehicles/search: the search text stays in the body, never the URL. */
@Serializable
internal data class VehicleSearchBody(val q: String, val status: String? = null, val page: Int = 1, val size: Int = 25)
