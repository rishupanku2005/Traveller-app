package com.abhishek.travlingapp

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.firestore



class AllHotels : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AllHotelScreen()
        }
    }
}

@Composable
fun  AllHotelScreen() {
    Box(modifier = Modifier.fillMaxSize()) {

        Column(modifier = Modifier.fillMaxWidth()) {

            Box(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.1f)
                .background(colorResource(R.color.SkyBlue)),
                contentAlignment = Alignment.CenterStart) {
                Text("Hotels",
                    fontSize = 30.sp,
                    color = colorResource(R.color.white),
                    modifier = Modifier.padding(top = 16.dp, start = 22.dp),
                    fontWeight = FontWeight.SemiBold)

            }
            val HotelList = remember { mutableStateListOf<HotelData>() }
            val db = Firebase.firestore
            var showDialog by remember { mutableStateOf(false) }
            var selectedIndex by remember { mutableStateOf(0) }

            db.collection("HotelData").addSnapshotListener { value, error ->


                if (error != null) {
                    return@addSnapshotListener
                }
                for (doc in value!!.documentChanges) {
                    when (doc.type) {
                        DocumentChange.Type.ADDED -> {
                            val hotelModel = doc.document.toObject(HotelData::class.java)
                            hotelModel.id = doc.document.id
                            HotelList.add(hotelModel)

                        }

//                        DocumentChange.Type.MODIFIED -> {
//                            val hotelModel = doc.document.toObject(HotelData::class.java)
//                            hotelModel.id = doc.document.id
//                            val index = HotelList.indexOfFirst { it -> it.id == hotelModel.id }
//                            HotelList[index] = hotelModel
//
//                        }


                        else -> {}
                    }
                }

            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp)
            ) {

                items(HotelList.size) { index ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .clickable {
                                showDialog = true
                                selectedIndex = index
                            },
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(10.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = colorResource(R.color.white)
                        )
                    ) {

                        Column {

                            Image(
                                painter = painterResource(R.drawable.hotelimage1),
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp),
                                contentScale = ContentScale.Crop
                            )

                            Column(
                                modifier = Modifier.padding(14.dp)
                            ) {

                                Text(
                                    text = HotelList[index].hotelName.toString(),
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colorResource(R.color.SkyBlue)
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "Owner : ${HotelList[index].ownerName}",
                                    fontSize = 15.sp
                                )

                                Text(
                                    text = "City : ${HotelList[index].city}",
                                    fontSize = 15.sp
                                )

                                Text(
                                    text = "Address : ${HotelList[index].address}",
                                    fontSize = 15.sp
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(colorResource(R.color.SkyBlue))
                                        .padding(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "₹ ${HotelList[index].Price}",
                                        color = colorResource(R.color.white),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                    if (showDialog) {
                        ShowDialog(
                            showDialog = showDialog,
                            dismiss = { showDialog = false },
                            HotelList = HotelList,
                            selectedIndex = selectedIndex
                        )
                    }
                }
            }
        }
    }
}
@Composable
fun ShowDialog(
    showDialog: Boolean,
    dismiss: () -> Unit,
    HotelList: SnapshotStateList<HotelData>,
    selectedIndex: Int
) {

    val context = LocalContext.current

    Dialog(
        onDismissRequest = {
            dismiss()
        },
        properties = DialogProperties(
            dismissOnClickOutside = true
        )
    ) {

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(25.dp),
            elevation = CardDefaults.cardElevation(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = colorResource(R.color.white)
            )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
            ) {

                Image(
                    painter = painterResource(R.drawable.hotelimage1),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentScale = ContentScale.Crop
                )

                Column(
                    modifier = Modifier.padding(18.dp)
                ) {

                    Text(
                        text = HotelList[selectedIndex].hotelName.toString(),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorResource(R.color.SkyBlue)
                    )

                    Spacer(modifier = Modifier.height(14.dp))


                    Text(
                        text = "🏙 City : ${HotelList[selectedIndex].city}",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "📍 Address : ${HotelList[selectedIndex].address}",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(colorResource(R.color.SkyBlue))
                            .padding(
                                horizontal = 18.dp,
                                vertical = 8.dp
                            )
                    ) {

                        Text(
                            text = "₹ ${HotelList[selectedIndex].Price}",
                            color = colorResource(R.color.white),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    ElevatedButton(
                        onClick = {

                            context.startActivity(
                                Intent(
                                    context,
                                    HotelBooking::class.java
                                )
                            )

                            dismiss()

                        },

                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorResource(R.color.SkyBlue)
                        ),

                        shape = RoundedCornerShape(15.dp),

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(55.dp)

                    ) {

                        Text(
                            text = "Book Now",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorResource(R.color.white)
                        )
                    }
                }
            }
        }
    }
}