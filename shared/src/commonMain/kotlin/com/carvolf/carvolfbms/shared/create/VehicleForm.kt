package com.carvolf.carvolfbms.shared.create

import com.carvolf.carvolfbms.shared.api.NewVehicleBody
import com.carvolf.carvolfbms.shared.api.VehicleDetail
import com.carvolf.carvolfbms.shared.api.VehicleMaster

/**
 * A vehicle as typed, for Add Vehicle and Edit Vehicle. Empty text means not given; dates are "YYYY-MM-DD".
 * The documents, next service and notes are on Edit Vehicle only.
 */
data class VehicleForm(
    val registrationNo: String = "",
    /** Typing the brand and model by hand, for one not in the Vehicle Master. */
    val manual: Boolean = false,
    val makeId: String? = null,
    val make: String = "",
    val modelId: String? = null,
    val model: String = "",
    val variantId: String? = null,
    val variant: String = "",
    val fuel: String = "",
    val transmission: String = "",
    val colour: String = "",
    val year: String = "",
    val odometer: String = "",
    val vin: String = "",
    val engineNo: String = "",
    val insuranceProvider: String = "",
    val insurancePolicyNo: String = "",
    val insuranceExpiry: String = "",
    val pucExpiry: String = "",
    val rcExpiry: String = "",
    val warrantyExpiry: String = "",
    val nextServiceDue: String = "",
    val nextServiceKm: String = "",
    val notes: String = "",
) {
    fun withMake(id: String) = copy(makeId = id, modelId = null, variantId = null, variant = "")

    fun withModel(id: String) = copy(modelId = id, variantId = null, variant = "")

    /** A Vehicle Master variant fills the fuel and transmission, as on the web. */
    fun withVariant(id: String, master: VehicleMaster): VehicleForm {
        val v = master.variants.firstOrNull { it.id == id } ?: return this
        return copy(variantId = v.id, variant = v.name, fuel = v.fuel.ifEmpty { fuel }, transmission = v.transmission.ifEmpty { transmission })
    }

    /** Between the Vehicle Master lists and typing by hand; either way the car is given again. */
    fun withManual(manual: Boolean) = copy(manual = manual, makeId = null, modelId = null, variantId = null, make = "", model = "", variant = "")

    private fun makeName(master: VehicleMaster) = (if (manual) make else master.makes.firstOrNull { it.id == makeId }?.name.orEmpty()).trim()

    private fun modelName(master: VehicleMaster) = (if (manual) model else master.models.firstOrNull { it.id == modelId }?.name.orEmpty()).trim()

    /** The vehicle for POST /api/v1/customer-vehicles. */
    fun toNewVehicle(master: VehicleMaster) = NewVehicleBody(
        registrationNo = registrationNo.trim(), make = makeName(master), model = modelName(master),
        variant = variant.trim(), variantId = if (manual) "" else variantId.orEmpty(),
        fuel = fuel, transmission = transmission, colour = colour.trim(), year = year.trim(),
        odometerKm = odometer.trim(), vin = vin.trim(), engineNo = engineNo.trim(),
    )

    private fun fields(master: VehicleMaster): Map<String, String> = mapOf(
        "registrationNo" to registrationNo, "make" to makeName(master), "model" to modelName(master), "variant" to variant,
        "fuel" to fuel, "transmission" to transmission, "colour" to colour, "year" to year, "odometerKm" to odometer,
        "vin" to vin, "engineNo" to engineNo, "insuranceProvider" to insuranceProvider, "insurancePolicyNo" to insurancePolicyNo,
        "insuranceExpiry" to insuranceExpiry, "pucExpiry" to pucExpiry, "rcExpiry" to rcExpiry, "warrantyExpiry" to warrantyExpiry,
        "nextServiceDue" to nextServiceDue, "nextServiceKm" to nextServiceKm, "notes" to notes,
    ).mapValues { (_, v) -> v.trim() }

    /**
     * What PATCH /api/v1/vehicles/{id} needs: only the fields that differ from [before], so an edit never writes over
     * something changed elsewhere meanwhile. A changed car carries its Vehicle Master variant, "" when it has none.
     */
    fun changesFrom(before: VehicleForm, master: VehicleMaster): Map<String, String> {
        val old = before.fields(master)
        val changed = fields(master).filter { (key, value) -> value != old[key] }
        return if (changed.keys.any { it in CAR }) changed + ("variantId" to if (manual) "" else variantId.orEmpty()) else changed
    }

    companion object {
        private val CAR = setOf("make", "model", "variant")

        /** The saved vehicle, ready to edit: picked in the lists when the Vehicle Master has that car, else as typed. */
        fun of(v: VehicleDetail, master: VehicleMaster): VehicleForm {
            val make = master.makes.firstOrNull { it.name.equals(v.make, ignoreCase = true) }
            val model = make?.let { m -> master.models.firstOrNull { it.makeId == m.id && it.name.equals(v.model, ignoreCase = true) } }
            val variant = model?.let { m -> master.variants.firstOrNull { it.modelId == m.id && it.name.equals(v.variant, ignoreCase = true) } }
            val listed = model != null && (v.variant.isNullOrBlank() || variant != null)
            return VehicleForm(
                registrationNo = v.registrationNo,
                manual = !listed,
                makeId = if (listed) make.id else null,
                make = if (listed) "" else v.make,
                modelId = if (listed) model.id else null,
                model = if (listed) "" else v.model,
                variantId = if (listed) variant?.id else null,
                variant = v.variant.orEmpty(),
                fuel = v.fuel.orEmpty(),
                transmission = v.transmission.orEmpty(),
                colour = v.colour.orEmpty(),
                year = v.year?.toString().orEmpty(),
                odometer = v.odometerKm?.toString().orEmpty(),
                vin = v.vin.orEmpty(),
                engineNo = v.engineNo.orEmpty(),
                insuranceProvider = v.insurance.provider.orEmpty(),
                insurancePolicyNo = v.insurance.policyNo.orEmpty(),
                insuranceExpiry = v.insurance.expiry.orEmpty(),
                pucExpiry = v.pucExpiry.orEmpty(),
                rcExpiry = v.rcExpiry.orEmpty(),
                warrantyExpiry = v.warrantyExpiry.orEmpty(),
                nextServiceDue = v.nextService.due.orEmpty(),
                nextServiceKm = v.nextService.km?.toString().orEmpty(),
                notes = v.notes.orEmpty(),
            )
        }
    }
}
