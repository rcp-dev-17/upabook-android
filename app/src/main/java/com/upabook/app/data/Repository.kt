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

    suspend fun startTenancy(
        unitId: String,
        tenantName: String,
        startDate: String,
        monthlyRentCentavos: Long,
        dueDay: Int,
    ) {
        client.postgrest.rpc(
            function = "start_tenancy",
            parameters = buildJsonObject {
                put("p_unit_id", unitId)
                put("p_tenant_name", tenantName)
                put("p_start_date", startDate)
                put("p_monthly_rent_centavos", monthlyRentCentavos)
                put("p_due_day", dueDay)
            },
        )
    }

    suspend fun moveOut(tenancyId: String, endDate: String) {
        client.postgrest["tenancies"].update(
            value = buildJsonObject { put("end_date", endDate) },
        ) {
            filter { eq("id", tenancyId) }
        }
    }

    suspend fun recordExpense(
        propertyId: String,
        date: String,
        description: String,
        amountCentavos: Long,
    ) {
        client.postgrest.rpc(
            function = "record_expense",
            parameters = buildJsonObject {
                put("p_property_id", propertyId)
                put("p_expense_date", date)
                put("p_category", "other")
                put("p_description", description)
                put("p_amount_centavos", amountCentavos)
                put("p_request_id", java.util.UUID.randomUUID().toString())
            },
        )
    }

    suspend fun plan(): WorkspacePlan =
        client.postgrest["workspace_plan"].select().decodeSingle<WorkspacePlan>()
}
