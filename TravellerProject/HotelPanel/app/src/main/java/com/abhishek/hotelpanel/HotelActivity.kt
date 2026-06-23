package com.abhishek.hotelpanel

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore

class HotelActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            HotelSignup()
        }
    }
}

@Composable
fun HotelSignup() {

    var hotelName by remember { mutableStateOf("") }
    var ownerName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var aadharNumber by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(false) }

    val auth = Firebase.auth
    val db = Firebase.firestore
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
               colorResource(R.color.white)
            )
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = "Hotel Registration",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(20.dp))

            CustomTextField(
                value = hotelName,
                onValueChange = { hotelName = it },
                label = "Hotel Name"
            )

            CustomTextField(
                value = ownerName,
                onValueChange = { ownerName = it },
                label = "Owner Name"
            )

            CustomTextField(
                value = email,
                onValueChange = { email = it },
                label = "Email",
                keyboardType = KeyboardType.Email
            )

            CustomTextField(
                value = password,
                onValueChange = { password = it },
                label = "Password",
                isPassword = true
            )

            CustomTextField(
                value = city,
                onValueChange = { city = it },
                label = "City"
            )

            CustomTextField(
                value = address,
                onValueChange = { address = it },
                label = "Address"
            )

            CustomTextField(
                value = aadharNumber,
                onValueChange = { aadharNumber = it },
                label = "Aadhar Number",
                keyboardType = KeyboardType.Number
            )

            CustomTextField(
                value = price,
                onValueChange = { price = it },
                label = "Hotel Price",
                keyboardType = KeyboardType.Number
            )

            Spacer(modifier = Modifier.height(20.dp))

            ElevatedButton(
                onClick = {

                    when {

                        hotelName.isEmpty() -> {
                            Toast.makeText(
                                context,
                                "Enter Hotel Name",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        ownerName.isEmpty() -> {
                            Toast.makeText(
                                context,
                                "Enter Owner Name",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        email.isEmpty() -> {
                            Toast.makeText(
                                context,
                                "Enter Email",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                            Toast.makeText(
                                context,
                                "Invalid Email",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        password.length < 6 -> {
                            Toast.makeText(
                                context,
                                "Password must be 6 characters",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        city.isEmpty() -> {
                            Toast.makeText(
                                context,
                                "Enter City",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        address.isEmpty() -> {
                            Toast.makeText(
                                context,
                                "Enter Address",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        aadharNumber.length != 12 -> {
                            Toast.makeText(
                                context,
                                "Aadhar must be 12 digits",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        price.isEmpty() -> {
                            Toast.makeText(
                                context,
                                "Enter Hotel Price",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        else -> {

                            isLoading = true

                            auth.createUserWithEmailAndPassword(
                                email,
                                password
                            ).addOnCompleteListener { task ->

                                if (task.isSuccessful) {

                                    val hotelData = HotelData(
                                        id = auth.currentUser?.uid.toString(),
                                        hotelName = hotelName,
                                        ownerName = ownerName,
                                        email = email,
                                        address = address,
                                        aadharNumber = aadharNumber,
                                        adminAccept = false,
                                        Price = price,
                                        city = city
                                    )

                                    db.collection("HotelData")
                                        .document(auth.currentUser?.uid.toString())
                                        .set(hotelData)
                                        .addOnCompleteListener {

                                            isLoading = false

                                            if (it.isSuccessful) {

                                                Toast.makeText(
                                                    context,
                                                    "Registration Successful",
                                                    Toast.LENGTH_SHORT
                                                ).show()

                                                context.startActivity(
                                                    Intent(
                                                        context,
                                                        LoginActivity::class.java
                                                    )
                                                )

                                            } else {

                                                Toast.makeText(
                                                    context,
                                                    it.exception?.message,
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        }

                                } else {

                                    isLoading = false

                                    Toast.makeText(
                                        context,
                                        task.exception?.message,
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    }

                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),

                shape = RoundedCornerShape(15.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = colorResource(R.color.Skyblue)
                )

            ) {

                if (isLoading) {

                    CircularProgressIndicator()

                } else {

                    Text(
                        text = "Register",
                        fontSize = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text("Already have an account? ")

                Spacer(modifier = Modifier.width(5.dp))

                Text(
                    text = "Sign In",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable {

                        context.startActivity(
                            Intent(
                                context,
                                LoginActivity::class.java
                            )
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun CustomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false
) {

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,

        label = {
            Text(label)
        },

        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),

        singleLine = true,

        shape = RoundedCornerShape(15.dp),

        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType
        ),

        visualTransformation =
            if (isPassword)
                PasswordVisualTransformation()
            else
                androidx.compose.ui.text.input.VisualTransformation.None
    )
}