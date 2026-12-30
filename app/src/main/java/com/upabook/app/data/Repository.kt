package com.upabook.app.data

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest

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
}
