package com.abhishek.weatherapp.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.create

object RetrofitInstance {

    private const val BaseURl = "https://api.weatherapi.com";

    private fun getinstance() : Retrofit{
        return Retrofit.Builder()
            .baseUrl(BaseURl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val weatherapi : Weatherapi = getinstance().create(Weatherapi::class.java)
}