package com.upabook.app.data

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class Repository {
    private val client = SupabaseClientProvider.client

    suspend fun hasSession(): Boolean = client.auth.currentSessionOrNull() != null

    suspend fun signIn(email: String, password: String) {
        client.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }

    suspend fun signOut() = client.auth.signOut()

    suspend fun properties(): List<Property> =
        client.postgrest["properties"].select().decodeList<Property>()

    suspend fun units(propertyId: String): List<Unit> =
        client.postgrest["units"].select {
            filter { eq("property_id", propertyId) }
        }.decodeList<Unit>()

    suspend fun tenants(): List<Tenant> =
        client.postgrest["tenants"].select().decodeList<Tenant>()

    suspend fun meters(unitId: String): List<Meter> =
        client.postgrest["meters"].select {
            filter { eq("unit_id", unitId) }
        }.decodeList<Meter>()

    suspend fun readings(meterId: String): List<MeterReading> =
        client.postgrest["meter_readings"].select {
            filter { eq("meter_id", meterId) }
        }.decodeList<MeterReading>()

    suspend fun recordPayment(
        tenancyId: String,
        date: String,
        amountCentavos: Long,
        method: String,
    ) {
        client.postgrest.rpc(
            function = "record_payment",
            parameters = buildJsonObject {
                put("p_tenancy_id", tenancyId)
                put("p_payment_date", date)
                put("p_amount_centavos", amountCentavos)
                put("p_method", method)
                put("p_reference", "")
                put("p_notes", "Recorded from Android")
                put("p_request_id", java.util.UUID.randomUUID().toString())
            },
        )
    }
}
