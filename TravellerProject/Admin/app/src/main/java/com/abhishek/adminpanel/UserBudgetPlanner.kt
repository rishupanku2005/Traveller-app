package com.abhishek.adminpanel

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

@Composable
fun UserBudgetScreen() {
    var budget by remember { mutableStateOf("") }
    var days by remember { mutableStateOf("") }
    var filteredCities by remember { mutableStateOf<List<CityWithAffordability>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }

    val db = Firebase.firestore
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "Travel Budget Planner",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = colorResource(R.color.DarlBlue)
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = budget,
            onValueChange = { budget = it },
            label = { Text("Enter Your Total Budget") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = days,
            onValueChange = { days = it },
            label = { Text("Number of Days") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (budget.isEmpty() || days.isEmpty()) {
                    Toast.makeText(context, "Please enter budget and days", Toast.LENGTH_SHORT).show()
                } else {
                    isLoading = true
                    searchAffordableCities(db, budget.toIntOrNull() ?: 0, days.toIntOrNull() ?: 1) { result ->
                        filteredCities = result
                        isLoading = false
                        if (result.isEmpty()) {
                            Toast.makeText(context, "No cities found within this budget", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.SkyBlue))
        ) {
            Icon(Icons.Default.Search, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Search Cities")
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(filteredCities) { cityData ->
                    CityAffordabilityCard(cityData)
                }
            }
        }
    }
}

data class CityWithAffordability(
    val cityName: String,
    val minCost: Int,
    val hotelName: String,
    val touristPlaces: List<TouristPlace>
)

@Composable
fun CityAffordabilityCard(data: CityWithAffordability) {
    val context = LocalContext.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(data.cityName, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colorResource(R.color.DarlBlue))
            Text("Estimated Min Cost: ₹${data.minCost}", fontSize = 16.sp, color = colorResource(R.color.black))
            Text("Suggested Hotel: ${data.hotelName}", fontSize = 14.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
            
            Spacer(modifier = Modifier.height(8.dp))
            Text("Tourist Places:", fontWeight = FontWeight.SemiBold)
            data.touristPlaces.forEach { place ->
                Text("• ${place.toruistPlace} (Cost: ₹${place.total})", fontSize = 13.sp)
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { 
                    android.widget.Toast.makeText(context, "Booking successful for ${data.cityName}!", android.widget.Toast.LENGTH_LONG).show()
                },
                modifier = Modifier.align(Alignment.End),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text("Book Now")
            }
        }
    }
}

fun searchAffordableCities(
    db: com.google.firebase.firestore.FirebaseFirestore,
    userBudget: Int,
    userDays: Int,
    onResult: (List<CityWithAffordability>) -> Unit
) {
    // 1. Get all Tourist Places to group by city
    db.collection("TouristPlace").get().addOnSuccessListener { touristDocs ->
        val placesByCity = touristDocs.mapNotNull { it.toObject(TouristPlace::class.java) }
            .groupBy { it.cityName }

        // 2. Get all Approved Hotels
        db.collection("HotelData").whereEqualTo("isAdminAccept", true).get().addOnSuccessListener { hotelDocs ->
            val hotels = hotelDocs.mapNotNull { it.toObject(HotelData::class.java) }
            
            val affordableResults = mutableListOf<CityWithAffordability>()
            
            placesByCity.forEach { (cityName, places) ->
                val totalTouristCost = places.sumOf { it.total.toIntOrNull() ?: 0 }
                
                // Find hotels in this city
                val cityHotels = hotels.filter { it.city.equals(cityName, ignoreCase = true) }
                
                cityHotels.forEach { hotel ->
                    val hotelDailyRate = hotel.Price?.toIntOrNull() ?: 0
                    val totalTripCost = (hotelDailyRate * userDays) + totalTouristCost
                    
                    if (totalTripCost <= userBudget) {
                        // Check if we already have this city, if so, only if this hotel is cheaper? 
                        // Or just show toutes les options. Let's show unique cities with min cost options.
                        affordableResults.add(
                            CityWithAffordability(
                                cityName = cityName,
                                minCost = totalTripCost,
                                hotelName = hotel.hotelName ?: "N/A",
                                touristPlaces = places
                            )
                        )
                    }
                }
            }
            
            onResult(affordableResults.sortedBy { it.minCost })
        }.addOnFailureListener { onResult(emptyList()) }
    }.addOnFailureListener { onResult(emptyList()) }
}
