package com.abhishek.travlingapp

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.firestore
import kotlin.collections.get

class UserHotelDetails : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UserHotelScreen()
        }
    }
}
@Composable
fun UserHotelScreen() {

    val HotelBookingList = remember {
        mutableStateListOf<HotelsBooked>()
    }

    val db = Firebase.firestore

    db.collection("HotelsBooked")
        .addSnapshotListener { value, error ->

            if (error != null) {
                return@addSnapshotListener
            }

            for (doc in value!!.documentChanges) {

                when (doc.type) {

                    DocumentChange.Type.ADDED -> {

                        val hotelModel =
                            doc.document.toObject(
                                HotelsBooked::class.java
                            )

                        hotelModel.id = doc.document.id

                        HotelBookingList.add(hotelModel)
                    }

                    DocumentChange.Type.MODIFIED -> {

                        val hotelModel =
                            doc.document.toObject(
                                HotelsBooked::class.java
                            )

                        hotelModel.id = doc.document.id

                        val index =
                            HotelBookingList.indexOfFirst {
                                it.id == hotelModel.id
                            }

                        HotelBookingList[index] = hotelModel
                    }

                    else -> {}
                }
            }
        }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.white))
    ) {

        Column(
            modifier = Modifier.fillMaxSize()
        ) {

            // Top Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(colorResource(R.color.SkyBlue)),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = "My Hotel Bookings",
                    color = colorResource(R.color.white),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {

                items(HotelBookingList.size) { index ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),

                        shape = RoundedCornerShape(24.dp),

                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 10.dp
                        ),

                        colors = CardDefaults.cardColors(
                            containerColor = colorResource(R.color.white)
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            // Name
                            Text(
                                text = HotelBookingList[index].Name.toString(),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorResource(R.color.SkyBlue)
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Contact
                            Text(
                                text = "📞 Contact : ${HotelBookingList[index].ContectNo}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            // Aadhar
                            Text(
                                text = "🪪 Aadhar : ${HotelBookingList[index].Aadhar}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            // Persons
                            Text(
                                text = "👥 Persons : ${HotelBookingList[index].NoofPersons}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            // Days
                            Text(
                                text = "📅 Days : ${HotelBookingList[index].NoofDays}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            // Status Box
                            if (HotelBookingList[index].accepted != true) {

                                Box(
                                    modifier = Modifier
                                        .background(
                                            color = androidx.compose.ui.graphics.Color(
                                                0xFFFFA000
                                            ),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .padding(
                                            horizontal = 18.dp,
                                            vertical = 8.dp
                                        )
                                ) {

                                    Text(
                                        text = "Pending",
                                        color = colorResource(R.color.white),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                            } else {

                                Box(
                                    modifier = Modifier
                                        .background(
                                            color = androidx.compose.ui.graphics.Color(
                                                0xFF4CAF50
                                            ),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .padding(
                                            horizontal = 18.dp,
                                            vertical = 8.dp
                                        )
                                ) {

                                    Text(
                                        text = "Booked",
                                        color = colorResource(R.color.white),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}