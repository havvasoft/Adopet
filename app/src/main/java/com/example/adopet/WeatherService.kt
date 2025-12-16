package com.example.adopet

import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// 1. Gelen Verinin Kalıbı (Data Models)
data class WeatherResponse(
    val main: MainInfo,
    val weather: List<WeatherInfo>,
    val name: String // Şehir adı
)

data class MainInfo(
    val temp: Double, // Sıcaklık
    val humidity: Int // Nem
)

data class WeatherInfo(
    val description: String, // "parçalı bulutlu" vs.
    val icon: String
)

// 2. Bağlantı Arayüzü (Interface)
interface WeatherApi {
    @GET("data/2.5/weather")
    fun getWeather(
        @Query("q") cityName: String,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric", // Santigrat için
        @Query("lang") lang: String = "tr"        // Türkçe cevap için
    ): Call<WeatherResponse>
}

// 3. Bağlantıyı Kuran Nesne (Retrofit Client)
object WeatherClient {
    private const val BASE_URL = "https://api.openweathermap.org/"

    val api: WeatherApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WeatherApi::class.java)
    }
}