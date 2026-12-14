package com.hazri.app.data

import kotlinx.serialization.Serializable

/** A worker. [photo] is a file name in the photos folder; without one, a drawn face ([face]) is shown. */
@Serializable
data class Employee(
    val id: String,
    val name: String,
    val photo: String? = null,
    val face: Int = 0,
    /** Day (yyyy-MM-dd) it was moved to the trash; null while active. */
    val deletedOn: String? = null,
    val created: Long = 0L,
)

/** Pocket money given to one employee on one day. [minute] is minutes after midnight. */
@Serializable
data class Payment(
    val id: String,
    val emp: String,
    val day: String,
    val amount: Int,
    val minute: Int = 0,
)

/** Everything Hazri records, kept as one JSON file. */
@Serializable
data class Db(
    val employees: List<Employee> = emptyList(),
    /** Day (yyyy-MM-dd) to employee id to a [Mark] value. */
    val att: Map<String, Map<String, Int>> = emptyMap(),
    val pay: List<Payment> = emptyList(),
    /** Extra money buttons the owner added, besides the banknotes. */
    val buttons: List<Int> = emptyList(),
) {
    val active: List<Employee> get() = employees.filter { it.deletedOn == null }
    val trash: List<Employee> get() = employees.filter { it.deletedOn != null }
    val records: Int get() = att.values.sumOf { it.size } + pay.size
}

object Mark {
    const val NONE = 0
    const val PRESENT = 1
    const val ABSENT = 2
}

/** Settings live as one JSON value in shared preferences "hazri" (included in Google's backup). */
@Serializable
data class Settings(
    /** "ur" or "en"; null until chosen on first start. */
    val lang: String? = null,
    /** null follows the phone. */
    val dark: Boolean? = null,
    val sound: Boolean = true,
    val allowPast: Boolean = false,
    val driveEmail: String = "",
    val driveLastMs: Long = 0L,
    /** "" when fine, else a problem code (see DriveBackup.code). */
    val driveStatus: String = "",
)

fun newId(): String = java.lang.Long.toString(System.currentTimeMillis(), 36) + (1000..9999).random()
