package com.abhishek.travlingapp
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

class SplashActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {

            SplashScreenUI()

            LaunchedEffect(Unit) {

                delay(3000)

                startActivity(
                    Intent(
                        this@SplashActivity,
                        StartActivity::class.java
                    )
                )

                finish()
            }
        }
    }
}

@Composable
fun SplashScreenUI() {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                colorResource(R.color.white)
            ),
        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Image(
                painter = painterResource(R.drawable.applogomain),
                contentDescription = "",
                modifier = Modifier
                    .size(400.dp)
            )

            Text(
                text = "Explore The World ✈",
                fontSize = 22.sp,
                color = colorResource(R.color.black),
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }
    }
}