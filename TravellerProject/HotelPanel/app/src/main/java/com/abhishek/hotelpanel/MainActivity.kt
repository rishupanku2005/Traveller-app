package com.abhishek.hotelpanel

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material.icons.filled.Home
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.colorResource
import com.abhishek.hotelpanel.R
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.abhishek.hotelpanel.ui.theme.HotelPanelTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.firestore
import kotlin.collections.get

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
        MainScreen()
        }
    }
}
@OptIn( ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {


    val navController = rememberNavController()
    var selectedIndex by remember { mutableStateOf(0) }
    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route ?: "home"

    selectedIndex = when (currentRoute) {
        "home" -> 0
        "profile" -> 1
        else -> 0

    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (selectedIndex == 0) {
                            Text(
                                "Home",

                                )
                        } else if (selectedIndex == 1) {
                            Text(
                                "Profile",

                                )
                        } else {
                            Text(
                                "Home",

                                )
                        }
                    }
                }, colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorResource(R.color.Skyblue)
                )
            )
        },
        bottomBar = {
            BottomAppBar(
                modifier = Modifier.height(75.dp)
                    .clip(shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)),
                containerColor = colorResource(R.color.Skyblue)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {

                    Icon(
                        Icons.Default.Home,
                        contentDescription = "",
                        tint = if (selectedIndex == 0) {
                            colorResource(R.color.white)
                        } else {
                            colorResource(R.color.black)
                        },
                        modifier = Modifier.size(30.dp).clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) {
                            navController.navigate("home") {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }

                        }
                    )

                    Icon(
                        Icons.Default.Person,
                        contentDescription = "",
                        tint = if (selectedIndex == 1) {
                            colorResource(R.color.white)
                        } else {
                            colorResource(R.color.black)
                        },
                        modifier = Modifier.size(30.dp).clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) {
                            navController.navigate("profile") {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }

        }

    ) { innerpadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.fillMaxSize()
                .padding(innerpadding)
        ) {

            composable("home") {
                HomeScreen(navController)
            }

            composable("profile") {
                ProfileScreen()
            }

        }
    }
}

@Composable
fun ProfileScreen() {

    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(30.dp))

        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(Color.LightGray),
            contentAlignment = Alignment.Center
        ) {

            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Profile",
                modifier = Modifier.size(70.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Abhishek Kumar",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(25.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(8.dp),
            colors = CardDefaults.cardColors(
                containerColor = colorResource(R.color.white)
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                ProfileItem("Email", "abhishek@gmail.com")
                Spacer(modifier = Modifier.height(10.dp))

                ProfileItem("Phone", "+91 9876543210")

            }
        }

        Spacer(modifier = Modifier.height(30.dp))


        Button(
            onClick = { },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = colorResource(R.color.Skyblue)
            )
        ) {

            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = "Edit"
            )
            Spacer(modifier = Modifier.width(8.dp))

            Text(text = "Edit Profile")
        }
        Spacer(modifier = Modifier.height(15.dp))

        Button(
            onClick = {
                context.startActivity(Intent(context, LoginActivity::class.java))
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = colorResource(R.color.Skyblue)
            )
        ) {

            Icon(
                imageVector = Icons.Default.Logout,
                contentDescription = "Edit"
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(text = "Log Out")
        }
    }
}

@Composable
fun ProfileItem(title: String, value: String) {

    Column {

        Text(
            text = title,
            fontSize = 14.sp,
            color = Color.Gray
        )

        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
@Composable
fun HomeScreen(x0: NavHostController) {

    val HotelBookingList = remember { mutableStateListOf<HotelsBooked>() }
    val db = Firebase.firestore
    val context = LocalContext.current

    LaunchedEffect(Unit) {

        db.collection("HotelsBooked")
            .addSnapshotListener { value, error ->

                if (error != null) return@addSnapshotListener

                for (doc in value!!.documentChanges) {

                    when (doc.type) {

                        DocumentChange.Type.ADDED -> {

                            val hotelModel =
                                doc.document.toObject(HotelsBooked::class.java)

                            hotelModel.id = doc.document.id

                            HotelBookingList.add(hotelModel)
                        }

                        DocumentChange.Type.MODIFIED -> {

                            val hotelModel =
                                doc.document.toObject(HotelsBooked::class.java)

                            hotelModel.id = doc.document.id

                            val index = HotelBookingList.indexOfFirst {
                                it.id == hotelModel.id
                            }

                            if (index != -1) {
                                HotelBookingList[index] = hotelModel
                            }
                        }

                        else -> {}
                    }
                }
            }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF8FBFF),
                        Color(0xFFE3F2FD)
                    )
                )
            )
    ) {

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            item {
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Hotel Bookings",
                    style = TextStyle(
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0D47A1)
                    )
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Manage customer booking requests",
                    style = TextStyle(
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))
            }

            items(HotelBookingList.size) { index ->

                val booking = HotelBookingList[index]

                Card(
                    modifier = Modifier
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 8.dp
                    ),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE3F2FD)),
                                contentAlignment = Alignment.Center
                            ) {

                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = Color(0xFF1976D2),
                                    modifier = Modifier.size(35.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {

                                Text(
                                    text = booking.Name.toString(),
                                    style = TextStyle(
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )

                                Spacer(modifier = Modifier.height(3.dp))

                                Text(
                                    text = booking.ContectNo.toString(),
                                    color = Color.Gray,
                                    fontSize = 14.sp
                                )
                            }

                            if (booking.accepted == true) {

                                Box(
                                    modifier = Modifier
                                        .background(
                                            Color(0xFF4CAF50),
                                            RoundedCornerShape(30.dp)
                                        )
                                        .padding(
                                            horizontal = 14.dp,
                                            vertical = 6.dp
                                        )
                                ) {

                                    Text(
                                        text = "Approved",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        BookingInfoRow(
                            icon = Icons.Default.Badge,
                            title = "Aadhar",
                            value = booking.Aadhar.toString()
                        )

                        BookingInfoRow(
                            icon = Icons.Default.Group,
                            title = "Persons",
                            value = booking.NoofPersons.toString()
                        )

                        BookingInfoRow(
                            icon = Icons.Default.DateRange,
                            title = "Days",
                            value = booking.NoofDays.toString()
                        )

                        if (booking.accepted != true) {

                            Spacer(modifier = Modifier.height(18.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {

                                Button(
                                    onClick = {

                                        db.collection("HotelsBooked")
                                            .document(booking.id.toString())
                                            .update("accepted", true)
                                            .addOnCompleteListener {

                                                Toast.makeText(
                                                    context,
                                                    if (it.isSuccessful)
                                                        "Booking Approved"
                                                    else
                                                        "Failed",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF4CAF50)
                                    )
                                ) {

                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null
                                    )

                                    Spacer(modifier = Modifier.width(6.dp))

                                    Text("Accept")
                                }

                                Button(
                                    onClick = {

                                        db.collection("HotelsBooked")
                                            .document(booking.id.toString())
                                            .update("accepted", false)
                                            .addOnCompleteListener {

                                                Toast.makeText(
                                                    context,
                                                    if (it.isSuccessful)
                                                        "Booking Rejected"
                                                    else
                                                        "Failed",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFE53935)
                                    )
                                ) {

                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = null
                                    )

                                    Spacer(modifier = Modifier.width(6.dp))

                                    Text("Reject")
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(15.dp))
            }
        }
    }
}

@Composable
fun BookingInfoRow(
    icon: ImageVector,
    title: String,
    value: String
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFF1976D2),
            modifier = Modifier.size(22.dp)
        )

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = "$title : ",
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp
        )

        Text(
            text = value,
            color = Color.Gray,
            fontSize = 14.sp
        )
    }
}