package com.carvolf.carvolfbms.shared.api

import kotlinx.serialization.Serializable

/** A part that goes on the job card with a service. [quantity] is a decimal string: "3.500" from the server, as typed to it. */
@Serializable
data class ServicePartRow(val partId: String, val quantity: String)

/** One of the garage's own services. [price] in paise before GST, [taxRate] in basis points; no [category] is Other Services. */
@Serializable
data class GarageService(
    val id: String,
    val name: String,
    val category: String? = null,
    val sacCode: String? = null,
    val price: Long,
    val minutes: Int,
    val taxRate: Int,
    val isActive: Boolean,
    val parts: List<ServicePartRow> = emptyList(),
)

/** GET /api/v1/services. [canEdit] is the server's word on whether this person may change them. */
@Serializable
data class GarageServices(val canEdit: Boolean = false, val services: List<GarageService>)

@Serializable
data class ServicePartOption(val id: String, val name: String, val partNumber: String, val category: String? = null, val unit: String)

/** GET /api/v1/options/service: the garage's active parts and the GST rates a service may have. */
@Serializable
data class ServiceFormOptions(val parts: List<ServicePartOption>, val gstRates: List<Int>)

/**
 * Add and Edit Service's whole form, as text. No property may have a default: the client leaves defaults out of the
 * JSON, and an edit without `parts` keeps the old ones on the server.
 */
@Serializable
data class ServiceBody(
    val name: String,
    val category: String,
    val sacCode: String,
    val price: String,
    val minutes: String,
    val timeUnit: String,
    val taxRate: String,
    val isActive: Boolean,
    val parts: List<ServicePartRow>,
)

@Serializable
data class SavedService(val id: String)

@Serializable
internal data class ServiceStatusBody(val active: Boolean)

@Serializable
internal data class RenameServiceCategoryBody(val from: String, val to: String)

@Serializable
internal data class ServiceCategoryBody(val name: String)
