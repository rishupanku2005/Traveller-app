package com.abhishek.weatherapp

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.abhishek.weatherapp.api.NetworkRespones
import com.abhishek.weatherapp.api.WeatherModel
import com.abhishek.weatherapp.api.WeatherViewModel

@Composable
fun WeatherScreen(viewModel: WeatherViewModel){

    var city by remember { mutableStateOf("") }

    val weatherResult = viewModel.weatherResult.observeAsState()

    Box(modifier = Modifier.fillMaxSize()) {

        Image(painter = painterResource(R.drawable.weatherback),
            contentDescription = "",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize())
        Column(modifier = Modifier.fillMaxWidth()
            .padding(start = 8.dp, end = 8.dp, top = 35.dp)) {

            OutlinedTextField(
                value = city,
                onValueChange = { city = it },

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),

                shape = RoundedCornerShape(20.dp),

                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = ""
                    )
                },

                placeholder = {
                    Text("Search Location",
                        color = colorResource(R.color.black))
                },

                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Black,
                    unfocusedBorderColor = Color.Black,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    cursorColor = Color.Black
                )
            )

            ElevatedButton(
                onClick = {
                    viewModel.getData(city)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp),
                colors = ButtonDefaults.elevatedButtonColors(
                    containerColor = colorResource(R.color.purple_700)
                )
            ) {
                Text(
                    "Search",
                    fontSize = 20.sp,
                    color = colorResource(R.color.black),
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            }

            when(val result= weatherResult.value){
                is NetworkRespones.Error->{
                    Text(text = result.message)
                }
                is NetworkRespones.Loading ->{
                    CircularProgressIndicator()
                }
                is NetworkRespones.Success<*> ->{
                    WeatherDetails(data = result.data)
                   // Text(text = result.data.toString() )
                }

                else -> {}
            }
        }
    }
}

@Composable
fun WeatherDetails(data : WeatherModel){
    Column(modifier = Modifier.fillMaxSize()
        .padding(5.dp)) {
        Row(modifier = Modifier.fillMaxWidth()
          ) {

            Icon(painter = painterResource(R.drawable.location1),
                contentDescription = "",
                modifier = Modifier.size(40.dp))
            Text(text = data.location.name,
                fontSize = 30.sp,
                modifier = Modifier.weight(1f))
            Text(data.location.localtime,
                fontSize = 20.sp,
                modifier = Modifier.padding(start = 55.dp, top = 8.dp)
            )
        }
        Text(text = data.location.country,
            fontSize = 20.sp,
            modifier = Modifier.padding(start = 42.dp))
        Spacer(modifier = Modifier.height(15.dp))

           Column(modifier = Modifier.fillMaxWidth(),
               horizontalAlignment = Alignment.CenterHorizontally) {

               Text("${data.current.temp_c}°c",
                   fontSize = 50.sp,
                   fontWeight = FontWeight.Bold)
               AsyncImage(
                   modifier = Modifier.size(180.dp),
                   model = "https:${data.current.condition.icon}".replace("64x64","128x128"),
                   contentDescription = ""
               )
               Text(data.current.condition.text,
                   fontSize = 20.sp
               )
           }
        Spacer(modifier = Modifier.height(32.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = CardDefaults.cardColors(
                containerColor = colorResource(R.color.Twhite)
            )
        ) {
            Row(modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically) {
                Image(painter = painterResource(R.drawable.humidity),
                    contentDescription = "",
                    modifier = Modifier.size(70.dp))
                Text("Humidity",
                    modifier = Modifier.weight(1f),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold)
                Text("${data.current.humidity}",
                    modifier = Modifier.padding(end = 20.dp),
                    fontSize = 18.sp,)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = CardDefaults.cardColors(
                containerColor = colorResource(R.color.Twhite)
            )
        ) {
            Row(modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically) {
                Image(painter = painterResource(R.drawable.windy),
                    contentDescription = "",
                    modifier = Modifier.size(70.dp))
                Text("Wind",
                    modifier = Modifier.weight(1f),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold)
                Text("${data.current.wind_kph}kph",
                    modifier = Modifier.padding(end = 20.dp),
                    fontSize = 18.sp,)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = CardDefaults.cardColors(
                containerColor = colorResource(R.color.Twhite)
            )
        ) {
            Row(modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically) {
                Image(painter = painterResource(R.drawable.rain),
                    contentDescription = "",
                    modifier = Modifier.size(70.dp))
                Text("Precipitation",
                    modifier = Modifier.weight(1f),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold)
                Text("${data.current.precip_mm}%",
                    modifier = Modifier.padding(end = 20.dp),
                    fontSize = 18.sp,)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = CardDefaults.cardColors(
                containerColor = colorResource(R.color.Twhite)
            )
        ) {
            Row(modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically) {
                Image(painter = painterResource(R.drawable.uv),
                    contentDescription = "",
                    modifier = Modifier.size(70.dp))
                Text("UV",
                    modifier = Modifier.weight(1f),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold)
                Text(
                    data.current.uv,
                    modifier = Modifier.padding(end = 20.dp),
                    fontSize = 18.sp,)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Card(
            modifier = Modifier.padding(bottom = 10.dp)
                .fillMaxWidth()
                .weight(1f),
            colors = CardDefaults.cardColors(
                containerColor = colorResource(R.color.Twhite)
            )
        ) {
            Row(modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically) {
                Image(painter = painterResource(R.drawable.clouds),
                    contentDescription = "",
                    modifier = Modifier.size(70.dp))
                Text("Clouds",
                    modifier = Modifier.weight(1f),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold)
                Text("${data.current.cloud}",
                    modifier = Modifier.padding(end = 20.dp),
                    fontSize = 18.sp,)
            }
        }



    }

}