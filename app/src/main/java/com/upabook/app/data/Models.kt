package com.upabook.app.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Property(
    val id: String,
    val name: String,
    val address: String = "",
)

@Serializable
data class Unit(
    val id: String,
    val name: String,
    val notes: String = "",
)

@Serializable
data class Tenant(
    val id: String,
    @SerialName("full_name") val fullName: String,
)

@Serializable
data class Meter(
    val id: String,
    val name: String,
    val kind: String,
)

@Serializable
data class MeterReading(
    val id: String,
    @SerialName("reading_date") val readingDate: String,
    val reading: Double,
    val status: String,
)

@Serializable
data class WorkspacePlan(
    @SerialName("plan_id") val planId: String,
    val status: String,
    @SerialName("unit_limit") val unitLimit: Int,
)
