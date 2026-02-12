package com.lanajauhar.coba.di

import com.lanajauhar.coba.BuildConfig
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

@Serializable
data class Products(
    var id: String? = null,
    var name: String,
    var price: Double,
    var image: String? = null
)

class SupabaseModule {
    private val client = createSupabaseClient(
        supabaseUrl = BuildConfig.BASE_URL,
        supabaseKey = BuildConfig.API_KEY
    ) {
        install(Postgrest)
    }

    suspend fun listProduct(): List<Products> {
        return withContext(Dispatchers.IO) {
            client.postgrest["products"].select().decodeList<Products>()
        }
    }

    suspend fun updateProduct(id: String?, list: List<Pair<String, String>>) {
        if (id == null) return
        withContext(Dispatchers.IO) {
            client.postgrest.from("products").update({
                list.forEach { (key, value) ->
                    set(key, value)
                }
            }) {
                filter {
                    eq("id", id)
                }
            }
        }
    }

    suspend fun insertProduct(product: Products) {
        withContext(Dispatchers.IO) {
            client.postgrest["products"].insert(product) {
                select()
            }.decodeSingle<Products>()
        }
    }

    suspend fun deleteProduct(id: String?) {
        if (id == null) return
        withContext(Dispatchers.IO) {
            client.postgrest["products"].delete {
                filter {
                    eq("id", id)
                }
            }
        }
    }
}
