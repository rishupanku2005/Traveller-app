package com.abhishek.travlingapp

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
    var isAdminAccept : Boolean = false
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

data class PlacesData(
    var id : String? =null,
    var image : String? =null,
    var place : String? =null,
    var city : String? =null,
    var citycost : String? = null,
    var category : String? = null,
    var description : String? =null
)

data class CityCost(
    var id : String? =null,
    var city : String? =null,
    var foodprice : String? =null,
    var staycost : String? =null,
    var travelcost : String? =null,
)

