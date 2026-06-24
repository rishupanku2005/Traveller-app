package com.abhishek.weatherapp.api

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhishek.weatherapp.api.NetworkRespones
import com.abhishek.weatherapp.api.RetrofitInstance
import com.abhishek.weatherapp.api.WeatherModel
import com.abhishek.weatherapp.api.constant
import kotlinx.coroutines.launch

class WeatherViewModel: ViewModel() {

    private  val weatherapi = RetrofitInstance.weatherapi
    private val _weatherResult = MutableLiveData<NetworkRespones<WeatherModel>>()
    val weatherResult : LiveData<NetworkRespones<WeatherModel>> = _weatherResult

    fun getData(city : String){
        //Log.i("city name:",city)

        _weatherResult.value = NetworkRespones.Loading
       viewModelScope.launch {
        try {
            val result = weatherapi.getWeather(constant.apiKey,city)
            if (result.isSuccessful){
                // Log.i("result :",result.body().toString())
                result.body()?.let {
                    _weatherResult.value = NetworkRespones.Success(it)
                }
            }else{
                //Log.i("Error :",result.message())
                _weatherResult.value = NetworkRespones.Error("Failed to load data")
            }
        }catch (e : Exception){
            _weatherResult.value = NetworkRespones.Error("Failed to load data")
        }
       }
    }
}