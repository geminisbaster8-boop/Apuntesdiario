package com.example.data.remote

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class LanguageToolReplacement(
    val value: String
)

@JsonClass(generateAdapter = true)
data class LanguageToolRule(
    val id: String = "",
    val description: String = "",
    val issueType: String = ""
)

@JsonClass(generateAdapter = true)
data class LanguageToolMatch(
    val message: String = "",
    val shortMessage: String = "",
    val offset: Int = 0,
    val length: Int = 0,
    val replacements: List<LanguageToolReplacement> = emptyList(),
    val rule: LanguageToolRule? = null
)

@JsonClass(generateAdapter = true)
data class LanguageToolResponse(
    val matches: List<LanguageToolMatch> = emptyList()
)

interface LanguageToolApi {
    @FormUrlEncoded
    @POST("v2/check")
    suspend fun checkText(
        @Field("text") text: String,
        @Field("language") language: String = "es"
    ): LanguageToolResponse

    companion object {
        fun create(): LanguageToolApi {
            val moshi = Moshi.Builder()
                .add(KotlinJsonAdapterFactory())
                .build()
            val client = OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .build()
            return Retrofit.Builder()
                .baseUrl("https://api.languagetool.org/")
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(LanguageToolApi::class.java)
        }
    }
}
