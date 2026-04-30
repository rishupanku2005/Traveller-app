package com.abhishek.adminpanel

import HotelsScreen
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat.enableEdgeToEdge
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import kotlin.jvm.java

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
        "places"->1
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
                        Text("Home",
                            color = colorResource(R.color.white)
                        )
                    }
                }, colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorResource(R.color.DarlBlue)
                )
            )
        }, bottomBar = {
            BottomAppBar(modifier = Modifier.height(80.dp),
                containerColor = colorResource(R.color.DarlBlue)) {

                Row(modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround) {

                    Icon(Icons.Default.Home,
                        contentDescription = "",
                        tint = colorResource(R.color.white),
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

                    Icon(Icons.Default.Place,
                        contentDescription = "",
                        modifier = Modifier.size(30.dp).clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ){
                            navController.navigate("place") {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }

                        }
                    )

                    Icon(Icons.Default.AccountCircle,
                        contentDescription = "",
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
            composable("place"){
                PlaceScreen()
            }
            composable("profile"){
                ProfileScreen()
            }
            composable("hotels"){
                HotelsScreen()
            }
            composable("User"){
                UserBudgetScreen()
            }
            composable("AdminUsers"){
                AdminUsersScreen()
            }
            composable("city"){
                CityScreen()
            }
            composable("Trip"){
                TripScreen()
            }
        }
    }
}


@Composable
fun UserScreen() {
//UserBudgetScreen()
}


@Composable
fun ProfileScreen() {

    val context = LocalContext.current
    Box(modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center) {
       Column(modifier = Modifier.fillMaxWidth()) {
           Text("Profile Screen",
               textAlign = TextAlign.Center)
           Spacer(modifier = Modifier.height(50.dp))
           Text("Log out",
               textAlign = TextAlign.Center,
               modifier = Modifier.clickable{
                   val intent = Intent(context, LoginScreen::class.java)
                   context.startActivity(intent)
               })
       }


    }
}

@Composable
fun HomeScreen(navController: NavController) {

    Box(modifier = Modifier.fillMaxSize()){
        Column(modifier = Modifier.fillMaxSize()
            .padding(10.dp)) {

                Card(modifier = Modifier.fillMaxWidth().height(120.dp)
                    .padding(5.dp).clickable {
                        navController.navigate("hotels")
                    }
                ) {
                   Box(modifier = Modifier.fillMaxSize(),
                       contentAlignment = Alignment.TopStart) {
                       Image(painter = painterResource(R.drawable.hotel1),
                           contentDescription = "",
                           contentScale = ContentScale.Crop,
                           modifier = Modifier.fillMaxSize())

                       Text("APPROVE HOTELS",
                           color = colorResource(R.color.white),
                           fontSize = 20.sp,
                           textAlign = TextAlign.Start,
                           modifier = Modifier.padding(15.dp),
                           fontWeight = FontWeight.Bold,)
                   }
                }
                Spacer(modifier = Modifier.height(5.dp))
                Card(modifier = Modifier.fillMaxWidth().height(120.dp)
                    .padding(5.dp).clickable{
                        navController.navigate("AdminUsers")
                    }) {
                    Box(modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopStart) {
                        Image(painter = painterResource(R.drawable.users),
                            contentDescription = "",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize())

                        Text("USER LIST",
                            color = colorResource(R.color.white),
                            fontSize = 20.sp,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.padding(15.dp),
                            fontWeight = FontWeight.Bold,)
                    }
                }
            Spacer(modifier = Modifier.height(5.dp))
            Card(modifier = Modifier.fillMaxWidth().height(120.dp)
                .padding(5.dp).clickable{
                    navController.navigate("city")
                }) {
                Box(modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopStart) {
                    Image(painter = painterResource(R.drawable.cityimage),
                        contentDescription = "",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize())
                    Text("MANAGE TOURIST PLACES",
                        color = colorResource(R.color.white),
                        fontSize = 20.sp,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.padding(15.dp),
                        fontWeight = FontWeight.Bold)

                }
            }
            Spacer(modifier = Modifier.height(5.dp))
            Card(modifier = Modifier.fillMaxWidth().height(120.dp)
                .padding(5.dp).clickable{
                    navController.navigate("User")
                }) {
                Box(modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopStart) {
                    Image(painter = painterResource(R.drawable.tripimage),
                        contentDescription = "",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize())

                    Text("BUDGET PLANNER (USER PANEL)",
                        color = colorResource(R.color.white),
                        fontSize = 20.sp,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.padding(15.dp),
                        fontWeight = FontWeight.Bold)

                }
            }
        }
    }
}
