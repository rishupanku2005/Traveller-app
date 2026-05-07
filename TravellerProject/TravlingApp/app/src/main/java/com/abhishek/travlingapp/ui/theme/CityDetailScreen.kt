package com.abhishek.travlingapp.ui.theme

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.abhishek.travlingapp.HotelData
import com.abhishek.travlingapp.R
import com.abhishek.travlingapp.TouristPlace
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityDetailScreen(navController: NavController, cityName: String, days: Int) {
    var hotels by remember { mutableStateOf<List<HotelData>>(emptyList()) }
    var places by remember { mutableStateOf<List<TouristPlace>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    
    val db = Firebase.firestore

    LaunchedEffect(cityName) {
        db.collection("TouristPlace").whereEqualTo("cityName", cityName).get().addOnSuccessListener { pDocs ->
            places = pDocs.mapNotNull { it.toObject(TouristPlace::class.java) }
            
            db.collection("HotelData").whereEqualTo("city", cityName).whereEqualTo("isAdminAccept", true).get().addOnSuccessListener { hDocs ->
                hotels = hDocs.mapNotNull { it.toObject(HotelData::class.java) }
                isLoading = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(cityName, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colorResource(R.color.DarkBlue))
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = colorResource(R.color.SkyBlue))
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Tourist Places Section
                item {
                    Text("Tourist Attractions", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colorResource(R.color.DarkBlue))
                    Spacer(modifier = Modifier.height(8.dp))
                }
                
                items(places) { place ->
                    PlaceCard(place)
                }

                // Hotels Section
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Available Hotels", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colorResource(R.color.DarkBlue))
                    Spacer(modifier = Modifier.height(8.dp))
                }

                items(hotels) { hotel ->
                    HotelDetailCard(hotel, days)
                }
            }
        }
    }
}

@Composable
fun PlaceCard(place: TouristPlace) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column {
            AsyncImage(
                model = place.image,
                contentDescription = null,
                modifier = Modifier.fillMaxWidth().height(180.dp),
                contentScale = ContentScale.Crop,
                placeholder = painterResource(R.drawable.backimage)
            )
            Column(modifier = Modifier.padding(16.dp)) {
                Text(place.toruistPlace, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Entry Fee: ₹${place.toruistPlaceCost}", fontSize = 14.sp, color = Color.Gray)
                    Text("Avg Food: ₹${place.foodcost}", fontSize = 14.sp, color = Color.Gray)
                }
                Divider(modifier = Modifier.padding(vertical = 8.dp), thickness = 0.5.dp)
                Text("Total per person: ₹${place.total}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = colorResource(R.color.SkyBlue))
            }
        }
    }
}

@Composable
fun HotelDetailCard(hotel: HotelData, days: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(hotel.hotelName ?: "N/A", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(hotel.address ?: "Address N/A", fontSize = 13.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                Text("₹${hotel.Price} / day", fontSize = 15.sp, color = Color.DarkGray, fontWeight = FontWeight.Medium)
            }
            Column(horizontalAlignment = Alignment.End) {
                Surface(
                    color = colorResource(R.color.SkyBlue),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        "Total: ₹${(hotel.Price?.toIntOrNull() ?: 0) * days}",
                        modifier = Modifier.padding(8.dp),
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                TextButton(onClick = { /* Handle Booking */ }) {
                    Text("Book Now")
                }
            }
        }
    }
}
