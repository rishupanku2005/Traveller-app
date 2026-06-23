package com.abhishek.travlingapp.ui.theme

import android.content.Intent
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abhishek.travlingapp.HotelData
import com.abhishek.travlingapp.R
import com.abhishek.travlingapp.TouristPlace
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

import androidx.navigation.NavController
import com.abhishek.travlingapp.AllHotels
import com.abhishek.travlingapp.HotelBooking

@Composable
fun BudgetScreen(navController: NavController) {
    var budget by remember { mutableStateOf("") }
    var days by remember { mutableStateOf("") }
    var filteredCities by remember { mutableStateOf<List<CityWithAffordability>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }

    val db = Firebase.firestore
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color(0xFFF5F7FA))) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                "Plan Your Dream Trip",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colorResource(R.color.DarkBlue)
            )
            Text(
                "Find the best cities within your budget",
                fontSize = 14.sp,
                color = androidx.compose.ui.graphics.Color.Gray,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White),
                elevation = CardDefaults.cardElevation(12.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    OutlinedTextField(
                        value = budget,
                        onValueChange = { budget = it },
                        label = { Text("Total Budget (₹)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colorResource(R.color.SkyBlue),
                            unfocusedBorderColor = androidx.compose.ui.graphics.Color.LightGray
                        )
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = days,
                        onValueChange = { days = it },
                        label = { Text("Duration (Days)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colorResource(R.color.SkyBlue),
                            unfocusedBorderColor = androidx.compose.ui.graphics.Color.LightGray
                        )
                    )
                    Spacer(modifier = Modifier.height(24.dp))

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
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.SkyBlue))
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Search Destinations", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = colorResource(R.color.SkyBlue))
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(filteredCities) { cityData ->
                        CityAffordabilityCard(cityData) {
                            navController.navigate("cityDetail/${cityData.cityName}/${days.ifEmpty { "1" }}")
                        }
                    }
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
fun CityAffordabilityCard(data: CityWithAffordability, onDetailClick: () -> Unit) {
    val context = LocalContext.current
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onDetailClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    data.cityName,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colorResource(R.color.DarkBlue)
                )
                Surface(
                    color = androidx.compose.ui.graphics.Color(0xFFE3F2FD),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        "₹${data.minCost}",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorResource(R.color.SkyBlue)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.home),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = androidx.compose.ui.graphics.Color.Gray
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Stay at: ${data.hotelName}",
                    fontSize = 15.sp,
                    color = androidx.compose.ui.graphics.Color.DarkGray
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Top Attractions:", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = androidx.compose.ui.graphics.Color.Gray)
            
            data.touristPlaces.take(3).forEach { place ->
                Row(
                    modifier = Modifier.padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(6.dp).background(colorResource(R.color.SkyBlue), RoundedCornerShape(3.dp)))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("${place.toruistPlace} (₹${place.total})", fontSize = 14.sp, color = androidx.compose.ui.graphics.Color.DarkGray)
                }
            }
            
            if (data.touristPlaces.size > 3) {
                Text("+${data.touristPlaces.size - 3} more places", fontSize = 12.sp, color = colorResource(R.color.SkyBlue), modifier = Modifier.padding(top = 4.dp))
            }

            Spacer(modifier = Modifier.height(20.dp))
            
            Button(
                onClick = {
                    context.startActivity(Intent(context, AllHotels::class.java))
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.DarkBlue))
            ) {
                Text("Book Hotels", fontWeight = FontWeight.Bold,
                )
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
        db.collection("HotelData").whereEqualTo("adminAccept", true).get().addOnSuccessListener { hotelDocs ->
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