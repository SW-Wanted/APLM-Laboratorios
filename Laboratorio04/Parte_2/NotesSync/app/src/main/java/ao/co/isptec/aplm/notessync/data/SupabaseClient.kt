package ao.co.isptec.aplm.notessync.data

import ao.co.isptec.aplm.notessync.BuildConfig
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest

// URL e chave lidas de local.properties (via BuildConfig), fora do controlo de versões
val supabase = createSupabaseClient(
    supabaseUrl = BuildConfig.SUPABASE_URL,
    supabaseKey = BuildConfig.SUPABASE_KEY
) {
    install(Postgrest)
}
