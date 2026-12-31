package com.carvolf.carvolfbms.shared.api

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/** A right on a module, as the web's `Right` in @bms-carvolf/config/modules. */
enum class Right(val key: String) { View("view"), Create("create"), Edit("edit"), Delete("delete"), Export("export"), Settings("settings") }

/**
 * What the signed-in person may do, from GET /api/v1/me `access`: the modules the garage has, and the rights
 * their role grants per module. Mirrors the web's `Access` and `can()` (packages/authorization/src/access.ts).
 * It only decides what the app shows; the server still checks every action.
 */
class Access(val modules: Set<String>, val permissions: Map<String, Set<String>>, private val owner: Boolean = false) {

    /** The garage has [module] and the person's role grants [right] on it. Owner bypasses role rights. */
    fun can(module: String, right: Right = Right.View): Boolean =
        module in modules && (owner || permissions[module]?.contains(right.key) == true)

    /** A feature switch the garage has on (the web's `hasFeature`), such as job_services. Features carry no role rights. */
    fun hasFeature(feature: String): Boolean = feature in modules

    companion object {
        /** Grants nothing: used while access is unknown or can't be read. */
        val None = Access(emptySet(), emptyMap())

        /**
         * Reads `access` leniently: anything missing or of the wrong type grants nothing, so a bad or newer
         * payload can never widen what the app shows.
         */
        fun from(json: JsonObject?, owner: Boolean = false): Access {
            if (json == null) return None
            val modules = (json["modules"] as? JsonArray).strings()
            val permissions = (json["permissions"] as? JsonObject)
                ?.mapValues { (_, rights) -> (rights as? JsonArray).strings() }
                ?.filterValues { it.isNotEmpty() }
                .orEmpty()
            return Access(modules, permissions, owner)
        }

        private fun JsonArray?.strings(): Set<String> =
            this?.mapNotNull { (it as? JsonPrimitive)?.takeIf { p -> p.isString }?.content }?.toSet().orEmpty()
    }
}

/** [Me.access] as a typed [Access]; grants nothing when the server sent none. */
val Me.rights: Access get() = Access.from(access, owner = staff?.roleKey == "owner")

/** The last tab on the bottom bar, which depends on who is signed in ([lastTab]). */
enum class LastTab { Staff, Attendance, Profile }

/**
 * Garage Admins get Staff; everyone else gets their own Attendance, whatever their role, as the web's My Attendance.
 * Without the module for it (the garage doesn't use Attendance, say) it stays Profile, which also opens from the avatar.
 */
val Me.lastTab: LastTab get() {
    val access = rights
    val admin = staff?.roleKey == "garage_admin" || staff?.roleKey == "owner"
    return when {
        admin && access.can("staff") -> LastTab.Staff
        staff != null && access.hasFeature("attendance") -> LastTab.Attendance
        else -> LastTab.Profile
    }
}
