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
    private var client = createSupabaseClient(
        supabaseUrl = BuildConfig.BASE_URL,
        supabaseKey = BuildConfig.API_KEY
    ){
        install(Postgrest)
    }

    suspend fun listProduct(): MutableList<Products>{
        return withContext(Dispatchers.IO){
            client.postgrest["products"].select().decodeList<Products>().toMutableList()
        }

    }

    suspend fun insertProduct(product: Products) {
        withContext(Dispatchers.IO) {
            client.postgrest["products"].insert(product)
        }
    }
}