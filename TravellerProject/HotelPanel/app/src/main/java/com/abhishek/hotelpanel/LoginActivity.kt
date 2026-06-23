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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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

class LoginActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            LoginPage()
        }
    }
}@Composable
fun LoginPage() {

    val auth = Firebase.auth
    val db = Firebase.firestore
    val context = LocalContext.current

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(false) }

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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),

            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Hotel Panel",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
               color = colorResource(R.color.black)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Welcome Back",
                fontSize = 20.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(40.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(30.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 10.dp
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "Sign In",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorResource(R.color.Skyblue)
                    )

                    Spacer(modifier = Modifier.height(25.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                        },

                        label = {
                            Text("Email")
                        },

                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = null
                            )
                        },

                        singleLine = true,

                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email
                        ),

                        shape = RoundedCornerShape(18.dp),

                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF8E2DE2),
                            focusedLabelColor = Color(0xFF8E2DE2),
                            cursorColor = Color(0xFF8E2DE2)
                        ),

                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                        },

                        label = {
                            Text("Password")
                        },

                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null
                            )
                        },

                        visualTransformation = PasswordVisualTransformation(),

                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password
                        ),

                        singleLine = true,

                        shape = RoundedCornerShape(18.dp),

                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF8E2DE2),
                            focusedLabelColor = Color(0xFF8E2DE2),
                            cursorColor = Color(0xFF8E2DE2)
                        ),

                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(30.dp))

                    ElevatedButton(

                        onClick = {

                            when {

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

                                password.isEmpty() -> {

                                    Toast.makeText(
                                        context,
                                        "Enter Password",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }

                                else -> {

                                    isLoading = true

                                    auth.signInWithEmailAndPassword(
                                        email,
                                        password
                                    ).addOnCompleteListener { task ->

                                        if (task.isSuccessful) {

                                            val uid =
                                                auth.currentUser?.uid.toString()

                                            db.collection("HotelData")
                                                .document(uid)
                                                .get()
                                                .addOnSuccessListener { document ->

                                                    isLoading = false

                                                    val adminAccept =
                                                        document.getBoolean("adminAccept")
                                                            ?: false

                                                    if (adminAccept) {

                                                        Toast.makeText(
                                                            context,
                                                            "Login Successful",
                                                            Toast.LENGTH_SHORT
                                                        ).show()

                                                        context.startActivity(
                                                            Intent(
                                                                context,
                                                                MainActivity::class.java
                                                            )
                                                        )

                                                    } else {

                                                        auth.signOut()

                                                        Toast.makeText(
                                                            context,
                                                            "Wait for Admin Approval",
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
                            .height(58.dp),

                        shape = RoundedCornerShape(18.dp),

                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorResource(R.color.Skyblue)
                        )

                    ) {

                        if (isLoading) {

                            CircularProgressIndicator(
                                color = Color.White
                            )

                        } else {

                            Text(
                                text = "Sign In",
                                fontSize = 18.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(25.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            text = "Don't have an account? ",
                            color = Color.Gray
                        )

                        Text(
                            text = "Register",
                            fontWeight = FontWeight.Bold,
                            color = colorResource(R.color.Skyblue),

                            modifier = Modifier.clickable {

                                context.startActivity(
                                    Intent(
                                        context,
                                        HotelActivity::class.java
                                    )
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}