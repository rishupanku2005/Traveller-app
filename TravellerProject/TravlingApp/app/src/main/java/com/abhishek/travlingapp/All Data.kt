package com.abhishek.travlingapp

import androidx.compose.runtime.MutableState

data class TravelCost(
    var id : String? =null,
    var source : String? =null,
    var destination : String? =null,
    var tripCost : String? =null,
)
data class HotelData(
    var id : String? =null,
    var hotelName : String? =null,
    var ownerName : String? =null,
    var email : String? =null,
    var passowrd : String? =null,
    var address : String? =null,
    var aadharNumber : String? =null,
    var Price : String?= null,
    var city : String? = null,
    var adminAccept : Boolean = false
)

data class UserData(
     var id : String? =null,
     var Name : String? =null,
     var Email : String? =null,
     var Phone : String? = null,
     var Password : String? =null,
     var ConfirmPassword : String? =null
)

data class TouristPlace(
    var id : String? = "",
    var image : String? =null,
    var cityName: String = "",
    var toruistPlace: String = "",
    var toruistPlaceCost:  String = "",
    var foodcost: String = "",
    var total:  String = "",
)

data class HotelsBooked(
    var id : String? =null,
    var Name : String? = null,
    var ContectNo : String? = null,
    var Aadhar : String? = null,
    var NoofPersons : String? = null,
    var NoofDays : String? = null,
    var userId: String? = null,
    var accepted : Boolean? = false
)

