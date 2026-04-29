package com.abhishek.adminpanel

data class CityData(
    var id : String? =null,
    var image : String? =null,
    var city : String? =null,
    var travelCost : String? = null,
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

data class TravelCost(
    var id : String? =null,
    var source : String? =null,
    var destination : String? =null,
    var tripCost : String? =null,
)