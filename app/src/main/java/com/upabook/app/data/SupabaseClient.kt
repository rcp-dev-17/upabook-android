package com.upabook.app.data

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest

object SupabaseClientProvider {
    val client = createSupabaseClient(
        supabaseUrl = "https://gcylfddsudppbqoiwvwq.supabase.co",
        supabaseKey = "sb_publishable_REntot_Qji4MIS2kK5xiVg_0S2FDWLW",
    ) {
        install(Auth)
        install(Postgrest)
    }
}
