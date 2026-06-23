package com.abhishek.hotelpanel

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

data class HotelsBooked(
    var id : String? =null,
    var Name : String? = null,
    var ContectNo : String? = null,
    var Aadhar : String? = null,
    var NoofPersons : String? = null,
    var NoofDays : String? = null,
    var accepted : Boolean? = false

    )
