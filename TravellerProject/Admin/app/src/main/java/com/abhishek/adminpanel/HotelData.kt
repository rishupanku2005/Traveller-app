package com.abhishek.adminpanel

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
