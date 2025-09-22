package com.memestream.app.data.remote

import com.memestream.app.data.model.Meme
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {
    companion object {
        const val BASE_URL = "https://your-api.example.com/"
    }

    @GET("memes")
    suspend fun getMemes(@Query("userId") userId: String? = null): List<Meme>

    @POST("memes")
    suspend fun postMeme(@Body meme: Meme): Meme
}