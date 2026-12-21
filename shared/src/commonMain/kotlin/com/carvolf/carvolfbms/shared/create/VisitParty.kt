package com.carvolf.carvolfbms.shared.create

import com.carvolf.carvolfbms.shared.api.OwnerOption
import com.carvolf.carvolfbms.shared.api.VehicleOption

/**
 * Who a job card's visit is for, as the web's Create Job Card steps 2 and 3 (visit-party.tsx and
 * create-schema.ts): the customer for this visit, then how they relate to the vehicle.
 */
enum class Party(val key: String) {
    /** The owner brought it and is billed. */
    SameOwner("same_owner"),

    /** The vehicle was sold: the picked customer becomes the owner (history kept) and is billed. Needs vehicles/edit. */
    NewOwner("new_owner"),

    /** The owner stays the owner and is billed; someone else brought it in. */
    BroughtBy("brought_by"),
}

/** The web's BROUGHT_BY_RELATIONS with their labels, in its order. */
val BROUGHT_BY_RELATIONS: List<Pair<String, String>> = listOf(
    "family" to "Family Member",
    "sibling" to "Brother / Sister",
    "friend" to "Friend",
    "driver" to "Driver",
    "employee" to "Employee",
    "other" to "Other",
)

/** Who brought the vehicle, as typed. [name] and [phone] are only asked for when the owner is the customer. */
data class BroughtBy(val name: String = "", val phone: String = "", val relation: String = "", val authorized: Boolean = false)

/** The vehicle's owner as a customer option, as the web's ownerOf. */
fun ownerOf(vehicle: VehicleOption): OwnerOption = OwnerOption(vehicle.customerId, vehicle.customerName, "", vehicle.customerPhone)

/** The choices the web offers for [customer]: the owner can only have brought it, or sent someone; anyone else bought it or brought it. */
fun partyChoices(vehicle: VehicleOption, customer: OwnerOption): List<Party> =
    if (customer.id == vehicle.customerId) listOf(Party.SameOwner, Party.BroughtBy) else listOf(Party.NewOwner, Party.BroughtBy)

/** The label the web shows for [party] once [customer] is chosen. */
fun partyLabel(party: Party, vehicle: VehicleOption, customer: OwnerOption): String {
    val owner = customer.id == vehicle.customerId
    return when (party) {
        Party.SameOwner -> "Owner brought it"
        Party.NewOwner -> "Sold to ${customer.name}"
        Party.BroughtBy -> if (owner) "Someone else brought it" else "Brought by ${customer.name}"
    }
}

/** The web's default when a customer is chosen: the owner means Same Owner; anyone else has to be chosen. */
fun defaultParty(vehicle: VehicleOption, customer: OwnerOption?): Party? =
    if (customer != null && customer.id == vehicle.customerId) Party.SameOwner else null

/** The fields Create Job Card sends for the visit. */
data class PartyFields(
    val party: String,
    val expectedOwnerId: String,
    val partyCustomerId: String,
    val broughtByName: String,
    val broughtByPhone: String,
    val broughtByRelation: String,
    val broughtByAuthorized: Boolean,
)

/** [fields] when the steps are complete, else [errors] keyed customer, party or confirm, as the web's withParty. */
data class PartyCheck(val fields: PartyFields? = null, val errors: Map<String, String> = emptyMap())

/**
 * The web's withParty: checks the customer and ownership steps the form holds outside its fields, then folds them
 * into what is sent. A typed name and mobile go only when the owner is the customer and someone else brought it;
 * otherwise the picked customer is the new owner or the person who brought it. The server checks the rest.
 */
fun checkParty(vehicle: VehicleOption, customer: OwnerOption?, party: Party?, confirmed: Boolean, broughtBy: BroughtBy): PartyCheck {
    val errors = buildMap {
        when {
            customer == null -> put("customer", "Choose the customer for this visit.")
            party == null -> put("party", "Choose how ${customer.name} is related to ${vehicle.registrationNo}.")
            party == Party.NewOwner && !confirmed -> put("confirm", "Tick to confirm the new owner.")
        }
    }
    if (errors.isNotEmpty() || customer == null || party == null) return PartyCheck(errors = errors)
    val linked = party == Party.NewOwner || (party == Party.BroughtBy && customer.id != vehicle.customerId)
    val typed = party == Party.BroughtBy && !linked
    return PartyCheck(
        PartyFields(
            party = party.key,
            expectedOwnerId = vehicle.customerId,
            partyCustomerId = if (linked) customer.id else "",
            broughtByName = if (typed) broughtBy.name.trim() else "",
            broughtByPhone = if (typed) broughtBy.phone.trim() else "",
            broughtByRelation = if (party == Party.BroughtBy) broughtBy.relation else "",
            broughtByAuthorized = party == Party.BroughtBy && broughtBy.authorized,
        ),
    )
}

/** True when two or more customers in [results] share a mobile: the web then warns to choose by name and customer ID. */
fun sharesMobile(results: List<OwnerOption>): Boolean = results.groupBy { it.phone }.any { (phone, group) -> phone.isNotBlank() && group.size > 1 }
