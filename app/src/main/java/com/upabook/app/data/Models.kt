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
