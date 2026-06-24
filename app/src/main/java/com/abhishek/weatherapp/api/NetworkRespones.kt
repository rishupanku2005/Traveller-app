package com.abhishek.weatherapp.api

//T refers to weatherModel
sealed class NetworkRespones<out T> {
    data class Success<out T>(val data: WeatherModel) : NetworkRespones<T>()
    data class Error(val message : String) : NetworkRespones<Nothing>()
    object Loading : NetworkRespones<Nothing>()
}