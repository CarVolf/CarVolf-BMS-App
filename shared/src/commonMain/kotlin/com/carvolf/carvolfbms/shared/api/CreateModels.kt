package com.carvolf.carvolfbms.shared.api

import kotlinx.serialization.Serializable

/*
 * Create Job Card, Create Estimate and Create Counter Sale (POST /api/v1/job-cards, /estimates, /invoices) and
 * their pickers. Request bodies carry the web form's own values: money as rupee text ("450.50"), GST rates as
 * basis-point text ("1800"), quantities as text. The server runs the web's action, so its rules and messages apply.
 * Request fields have no defaults: the client doesn't encode defaults, and every field must reach the server.
 */

@Serializable
data class SearchBody(val q: String)

/** A fixed choice from the server: a visit source. */
@Serializable
data class Choice(val key: String, val label: String)

@Serializable
data class StaffOption(val id: String, val name: String)

/** GET /api/v1/options/job-card. */
@Serializable
data class JobCardFormOptions(
    val sources: List<Choice>,
    val staff: List<StaffOption>,
    val defaultAdvisorId: String? = null,
)

@Serializable
data class OpenJobRef(val id: String, val jobNumber: String)

/** A vehicle from POST /api/v1/check-ins/vehicle-search, with its owner and any open job. */
@Serializable
data class VehicleOption(
    val id: String,
    val registrationNo: String,
    val make: String,
    val model: String,
    /** The owner's customer id; Create Job Card sends it back as expectedOwnerId. */
    val customerId: String = "",
    val customerName: String,
    val customerPhone: String,
    val lastOdometerKm: Long? = null,
    val openJob: OpenJobRef? = null,
)

/** A customer from POST /api/v1/vehicles/owner-search, or a vehicle's owner. [phone] is +91 and 10 digits. */
@Serializable
data class OwnerOption(val id: String, val name: String, val code: String = "", val phone: String = "")

@Serializable
data class CreateJobCardBody(
    val vehicleId: String,
    val odometerIn: String,
    val source: String,
    val complaint: String,
    val advisorStaffId: String,
    val engineerStaffId: String,
    /** YYYY-MM-DD, or "" for none. */
    val expectedDate: String,
    val allowSecondOpenJob: Boolean,
    /** The lines, in the estimate's shape ([com.carvolf.carvolfbms.shared.create.EstimateLines]). Inventory parts reserve stock. */
    val services: List<EstimateServiceLine>,
    val parts: List<EstimatePartLine>,
    val charges: List<EstimateChargeLine>,
    /** amount or percent. */
    val discountMode: String,
    val discountValue: String,
    val withGst: Boolean,
    val notes: String,
    /**
     * Who the visit is for, as the web's steps 2 and 3 ([com.carvolf.carvolfbms.shared.create.VisitParty]). Null
     * fields aren't sent; with none the server takes it that the owner brought the vehicle.
     */
    val party: String? = null,
    val expectedOwnerId: String? = null,
    val partyCustomerId: String? = null,
    val broughtByName: String? = null,
    val broughtByPhone: String? = null,
    val broughtByRelation: String? = null,
    val broughtByAuthorized: Boolean? = null,
)

@Serializable
data class OpenJobNumber(val jobNumber: String)

/** POST /api/v1/job-cards: the new job card, or [openJob] when the vehicle already has one and nothing was created. */
@Serializable
data class CreatedJobCard(
    val id: String? = null,
    val number: String? = null,
    val jobNumber: String? = null,
    val openJob: OpenJobNumber? = null,
)

/** A create's answer: what was made and the server's confirmation, as the web's toast says it. */
data class Saved<T>(val data: T, val message: String?)

// ---------- Estimates ----------

@Serializable
data class EstimateRef(val id: String, val number: String? = null, val version: Int? = null)

/** An open visit from GET /api/v1/estimates/open-jobs. A job with [estimate] already has one. */
@Serializable
data class EstimateJob(
    val id: String,
    val jobNumber: String,
    val stage: String,
    val checkedInAt: String,
    val customerName: String,
    val vehicle: String,
    val registrationNo: String,
    val complaint: String? = null,
    val estimate: EstimateRef? = null,
)

/** A catalogue service. [unitPrice] is paise before GST, [taxRate] basis points. */
@Serializable
data class CatalogueService(
    val id: String,
    val name: String,
    val category: String? = null,
    val minutes: Int? = null,
    val sacCode: String? = null,
    val unitPrice: Long,
    val taxRate: Int,
    /** Job cards only: the parts the service brings with it (Settings → Service Parts). */
    val parts: List<ServicePart> = emptyList(),
)

/** A catalogue part with stock [available] at the branch (numeric text). */
@Serializable
data class CataloguePart(
    val id: String,
    val partNumber: String,
    val name: String,
    val brand: String? = null,
    val unit: String = "nos",
    val hsnCode: String? = null,
    val unitPrice: Long,
    val taxRate: Int,
    val available: String = "0",
    /** The server's in-stock flag; when the garage doesn't track quantity [available] is "0", so read this. */
    val inStock: Boolean? = null,
    /** The cars it fits, as text: "Maruti Suzuki Swift, Dzire", "Universal", or "" when none are recorded. */
    val fits: String = "",
    /**
     * It fits the document's car or is universal. True too when there is no car. For a car whose brand isn't in the
     * Vehicle Master, older servers say true for every part and newer ones only for universal parts.
     */
    val fitsVehicle: Boolean = true,
) {
    /** [inStock], or for older servers anything available. */
    val isInStock: Boolean get() = inStock ?: ((available.toDoubleOrNull() ?: 0.0) > 0.0)
}

@Serializable
data class JobRef(val id: String, val jobNumber: String)

/** GET /api/v1/options/estimate?jobId=. [canSend]: the person may Save & Send, not only save a draft. */
@Serializable
data class EstimateFormOptions(
    val job: JobRef,
    val services: List<CatalogueService>,
    /** Every part, each marked with whether it fits the job's car. */
    val parts: List<CataloguePart>,
    val canSend: Boolean = false,
    /** false: the garage doesn't count stock; show [CataloguePart.isInStock] only, never a quantity. */
    val trackQuantity: Boolean = true,
    /** false: the car's brand isn't in the Vehicle Master. null: an older server that doesn't say. */
    val vehicleInMaster: Boolean? = null,
) {
    /** The car's brand isn't in the Vehicle Master, so nothing says which parts fit it. An older server gives no sign of it. */
    val brandNotInMaster: Boolean get() = vehicleInMaster == false
}

@Serializable
data class EstimateServiceLine(
    /** false = picked from the catalogue ([garageServiceId] set); true = typed by hand. */
    val custom: Boolean,
    val garageServiceId: String,
    val description: String,
    val minutes: String,
    val unitPrice: String,
    val taxRate: String,
)

/** [partId] "" for a part bought outside, typed by name: billed, not taken from stock. */
@Serializable
data class EstimatePartLine(val partId: String, val description: String, val quantity: String, val unitPrice: String, val taxRate: String)

/** [kind]: labour or other. */
@Serializable
data class EstimateChargeLine(val kind: String, val description: String, val unitPrice: String, val taxRate: String)

@Serializable
data class CreateEstimateBody(
    val jobId: String,
    val services: List<EstimateServiceLine>,
    val parts: List<EstimatePartLine>,
    val charges: List<EstimateChargeLine>,
    /** amount or percent. */
    val discountMode: String,
    val discountValue: String,
    val withGst: Boolean,
    val notes: String,
    /** draft or send. */
    val intent: String,
)

@Serializable
data class SavedEstimate(val id: String, val number: String, val revised: Boolean = false)

// ---------- Counter sales ----------

@Serializable
data class CustomerOption(val id: String, val name: String, val code: String, val phone: String)

@Serializable
data class IdLabel(val id: String, val label: String)

/** GET /api/v1/invoices/customers/{id}: the picked customer's GSTIN, state and vehicles. */
@Serializable
data class BillingCustomer(
    val id: String,
    val name: String,
    val code: String,
    val phone: String,
    val gstin: String? = null,
    val stateId: String? = null,
    val vehicles: List<IdLabel> = emptyList(),
)

@Serializable
data class StateOption(val id: String, val name: String, val gstCode: String)

/** GET /api/v1/options/invoice. [canIssue]: the person may issue, not only save a draft. */
@Serializable
data class InvoiceFormOptions(
    val services: List<CatalogueService>,
    val parts: List<CataloguePart>,
    val states: List<StateOption>,
    val sellerStateId: String? = null,
    val terms: String = "",
    val canIssue: Boolean = false,
    /** false: the garage doesn't count stock; show [CataloguePart.isInStock] only, never a quantity. */
    val trackQuantity: Boolean = true,
)

/** One counter-sale line. [kind]: service, part, labour or other. */
@Serializable
data class InvoiceLineBody(
    val kind: String,
    val custom: Boolean,
    val garageServiceId: String,
    val partId: String,
    val description: String,
    val hsnSac: String,
    val quantity: String,
    val unit: String,
    val unitPrice: String,
    val discount: String,
    val taxRate: String,
)

@Serializable
data class CreateInvoiceBody(
    val customerId: String,
    val vehicleId: String,
    val customerGstin: String,
    val placeOfSupplyStateId: String,
    val withGst: Boolean,
    val lines: List<InvoiceLineBody>,
    val dueDate: String,
    val notes: String,
    val terms: String,
    /** draft or issue. */
    val intent: String,
)

/** [number] is null for a draft; an issued invoice gets its number. */
@Serializable
data class SavedInvoice(val id: String, val number: String? = null)

/** GST rates the web's line editors offer, in basis points. */
val GST_RATES: List<Int> = listOf(0, 500, 1200, 1800, 2800)

/** Paise as the rupee text a form field holds: 45050 → "450.50", 45000 → "450". */
fun rupeeText(paise: Long): String {
    val rupees = paise / 100
    val rest = paise % 100
    return if (rest == 0L) rupees.toString() else "$rupees.${rest.toString().padStart(2, '0')}"
}

// ---------- Register Vehicle (Create Job Card) ----------

@Serializable
data class MasterMake(val id: String, val name: String)

@Serializable
data class MasterModel(val id: String, val makeId: String, val name: String)

/** A Vehicle Master variant: picking it fills the fuel and transmission. */
@Serializable
data class MasterVariant(val id: String, val modelId: String, val name: String, val fuel: String = "", val transmission: String = "")

/** A fuel or transmission option; inactive ones are kept so old records show their name, but aren't offered. */
@Serializable
data class MasterOption(val code: String, val name: String, val active: Boolean = true)

@Serializable
data class VehicleMaster(
    val makes: List<MasterMake> = emptyList(),
    val models: List<MasterModel> = emptyList(),
    val variants: List<MasterVariant> = emptyList(),
    val fuels: List<MasterOption> = emptyList(),
    val transmissions: List<MasterOption> = emptyList(),
)

@Serializable
data class CityOption(val id: String, val stateId: String, val name: String)

@Serializable
data class Locations(val states: List<StateOption> = emptyList(), val cities: List<CityOption> = emptyList())

/** GET /api/v1/options/customer-vehicle: what Register Vehicle offers. */
@Serializable
data class CustomerVehicleOptions(val master: VehicleMaster = VehicleMaster(), val locations: Locations = Locations())

/** A new customer, the web's newCustomerSchema. Text as typed; the server checks and formats it. */
@Serializable
data class NewCustomerBody(
    val type: String,
    val name: String,
    val companyName: String,
    val gstin: String,
    val phone: String,
    val whatsappSame: Boolean,
    val whatsapp: String,
    val email: String,
    val preferredChannel: String,
    val addressLine1: String,
    val stateId: String,
    val cityId: String,
    val pincode: String,
)

/** The vehicle, the web's newVehicleSchema. [variantId] only when picked from the Vehicle Master. */
@Serializable
data class NewVehicleBody(
    val registrationNo: String,
    val make: String,
    val model: String,
    val variant: String,
    val variantId: String,
    val fuel: String,
    val transmission: String,
    val colour: String,
    val year: String,
    val odometerKm: String,
    val vin: String,
    val engineNo: String,
)

/** POST /api/v1/customer-vehicles: for an existing customer ([existingCustomerId]) or a new one ([customer]). */
@Serializable
data class CustomerVehicleBody(
    val existingCustomerId: String,
    val vehicle: NewVehicleBody,
    val customer: NewCustomerBody? = null,
    val allowDuplicatePhone: Boolean = false,
)

@Serializable
data class DuplicateCustomer(val id: String, val name: String, val code: String = "")

@Serializable
data class ExistingVehicle(val id: String, val registrationNo: String, val make: String, val model: String, val ownerName: String = "")

/**
 * POST /api/v1/customer-vehicles' answer: the registered vehicle and its owner, or, with nothing created,
 * [duplicates] (customers already using the new customer's mobile) or [existing] (the registration is in the garage).
 */
@Serializable
data class RegisteredVehicle(
    val customerId: String? = null,
    val customerName: String? = null,
    val customerCode: String? = null,
    val customerPhone: String? = null,
    val vehicleId: String? = null,
    val registrationNo: String? = null,
    val make: String? = null,
    val model: String? = null,
    val odometerKm: Long? = null,
    val duplicates: List<DuplicateCustomer>? = null,
    val existing: ExistingVehicle? = null,
) {
    /** The new vehicle as Create Job Card's vehicle search would show it, ready to pick. */
    fun asVehicleOption(): VehicleOption? {
        val id = vehicleId ?: return null
        return VehicleOption(
            id = id, registrationNo = registrationNo.orEmpty(), make = make.orEmpty(), model = model.orEmpty(),
            customerId = customerId.orEmpty(), customerName = customerName.orEmpty(), customerPhone = customerPhone.orEmpty(),
            lastOdometerKm = odometerKm,
        )
    }
}
