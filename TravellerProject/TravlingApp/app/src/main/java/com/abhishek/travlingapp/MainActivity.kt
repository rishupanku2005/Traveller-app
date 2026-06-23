package com.abhishek.travlingapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.abhishek.travlingapp.ui.theme.BudgetScreen
import com.abhishek.travlingapp.ui.theme.CityDetailScreen
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MainScreen()
        }
    }
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(){

    val navController = rememberNavController()
    var selectedIndex by remember { mutableStateOf(0) }
    val navBackStack by  navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route?:"home"

    selectedIndex = when(currentRoute){
        "home"->0
        "weather"->1
        "profile"->2
        else-> 0

    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(modifier = Modifier.fillMaxWidth()
                        .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        if (selectedIndex==0){
                            Text("Home",
                                color = colorResource(R.color.white)
                            )
                        }else if (selectedIndex== 1){
                            Text("Weather",
                                color = colorResource(R.color.white)
                            )
                        }else if(selectedIndex==2){
                            Text("Profile",
                                color = colorResource(R.color.white)
                            )
                        }else{
                            Text("Home",
                                color = colorResource(R.color.white)
                            )
                        }
                    }
                }, colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorResource(R.color.SkyBlue)
                )
            )
        },
             bottomBar = {
            BottomAppBar(modifier = Modifier.height(75.dp)
                .clip(shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)),
                containerColor = colorResource(R.color.SkyBlue)) {

                Row(modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround) {

                    Icon(painter = painterResource(R.drawable.home),
                        contentDescription = "",
                        tint = if (selectedIndex == 0){
                                    colorResource(R.color.white)
                        } else {
                            colorResource(R.color.black)
                        },
                        modifier = Modifier.size(30.dp).clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ){
                            navController.navigate("home") {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }

                        }
                    )

                    Icon(painter = painterResource(R.drawable.cloudy),
                        contentDescription = "",
                        tint = if (selectedIndex == 1){
                            colorResource(R.color.white)
                        } else {
                            colorResource(R.color.black)
                        },
                        modifier = Modifier.size(30.dp).clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ){
                            navController.navigate("weather") {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )

                    Icon(painter = painterResource(R.drawable.user),
                        contentDescription = "",
                        tint = if (selectedIndex == 2){
                            colorResource(R.color.white)
                        } else {
                            colorResource(R.color.black)
                        },
                        modifier = Modifier.size(30.dp).clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ){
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
    ) {innerpadding->
        NavHost(navController = navController,
            startDestination = "home",
            modifier = Modifier.fillMaxSize()
                .padding(innerpadding)) {

            composable("home"){
                HomeScreen(navController)
            }
            composable("weather") {
                val viewModel: WeatherViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
                WeatherScreen(
                    viewModel = viewModel
                )
            }
            composable("profile"){
                ProfileScreen()
            }
            composable("places"){
                PlacesScreen()
            }
            composable("budget"){
                BudgetScreen(navController)
            }
            composable("cityDetail/{cityName}/{days}") { backStackEntry ->
                val cityName = backStackEntry.arguments?.getString("cityName") ?: ""
                val days = backStackEntry.arguments?.getString("days")?.toIntOrNull() ?: 1
                CityDetailScreen(navController, cityName, days)
            }
        }
    }
}



@Composable
fun PlacesScreen() {
    TODO("Not yet implemented")
}






@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavHostController) {
    val TripList = remember { mutableStateListOf<TravelCost>()}
    val HotelList = remember { mutableStateListOf<HotelData>()}
    val db = FirebaseFirestore.getInstance()
    val context = LocalContext.current
    val sourceList = TripList
        .map { it.source ?: "" }
        .filter { it.isNotEmpty()}
        .distinct()
    val destinationList = TripList
        .map { it.destination ?: "" }
        .filter { it.isNotEmpty()}
        .distinct()
    LaunchedEffect(Unit) {
        println("Check TLaunchedEffect call or not")
        db.collection("TravelCost").addSnapshotListener {result, error ->
//            TripList.clear()
            for (doc in result!!.documentChanges) {
                when (doc.type) {
                    DocumentChange.Type.ADDED-> {
                        val data = doc.document.toObject(TravelCost::class.java)
                        TripList.add(data)
                        println("Check TripList: ${TripList}")
                    }

                    else -> {}
                }
            }
        }
    }
    LaunchedEffect(Unit) {
        db.collection("HotelData").addSnapshotListener {result, error ->
            for (doc in result!!.documentChanges) {
                when (doc.type) {
                    DocumentChange.Type.ADDED-> {
                        val data = doc.document.toObject(HotelData::class.java)
                        HotelList.add(data)
                        println("Check TripList: ${TripList}")
                    }
                    else -> {}
                }
            }
        }

    }
    Column(Modifier.fillMaxSize()){
        Box(modifier = Modifier.fillMaxWidth()
            .fillMaxHeight(0.2f).background(colorResource(R.color.SkyBlue)),
            contentAlignment = Alignment.Center) {
            Text("Welcome to Traveller", color = colorResource(R.color.white), fontSize = 28.sp, fontWeight = FontWeight.Bold)
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clickable { navController.navigate("budget") },
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(R.drawable.backimage), 
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.3f))
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "Budget Planner",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Plan your trip according to your budget",
                            color = Color.White,
                            fontSize = 14.sp
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.heightIn(10.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clickable {
                        context.startActivity(Intent(context, AllHotels::class.java))
                    },
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(R.drawable.hotelsimage),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.3f))
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "Hotels",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Book Your Hotels according to your budget",
                            color = Color.White,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }

}
