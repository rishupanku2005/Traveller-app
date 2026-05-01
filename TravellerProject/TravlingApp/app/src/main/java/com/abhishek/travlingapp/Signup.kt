package com.abhishek.travlingapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
class SignupActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SignupScreen()
        }
    }
}

@Composable
fun SignupScreen(){

    var context = LocalContext.current
    var Name by remember { mutableStateOf("") }
    var Email by remember { mutableStateOf("") }
    var Password by remember { mutableStateOf("") }
    var ConfPassword by remember { mutableStateOf("") }


    var  UserAuth = Firebase.auth

    Box(modifier = Modifier.fillMaxSize()
    ) {

        Image(
            painter = painterResource(R.drawable.backimage3),
            contentDescription = "",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().blur(10.dp).background(colorResource(R.color.white))
        )

            Column(
                modifier = Modifier.fillMaxSize().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                Text(
                    "Sign up",
                    fontSize = 40.sp,
                    textAlign = TextAlign.Start,
                    fontWeight = FontWeight.Bold,
                    color = colorResource(R.color.black),
                )

                Spacer(modifier = Modifier.height(30.dp))


                OutlinedTextField(
                    value = Email,
                    onValueChange = { Email = it },
                    maxLines = 1,
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 18.sp),
                    label = {
                        Text("Email",
                            color = colorResource(R.color.black))
                    },  colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colorResource(R.color.black)
                    ),
                    modifier = Modifier.fillMaxWidth().padding(4.dp),
                    shape = RoundedCornerShape(8.dp),
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = Name,
                    onValueChange = { Name = it },
                    maxLines = 1,
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 18.sp),
                    label = {
                        Text("Name",
                            color = colorResource(R.color.black))
                    },  colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colorResource(R.color.black)
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = Password,
                    onValueChange = { Password = it },
                    maxLines = 1,
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 18.sp),
                    label = {
                        Text("Password",
                            color = colorResource(R.color.black))
                    },  colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colorResource(R.color.black)
                    ),
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = ConfPassword,
                    onValueChange = { ConfPassword = it },
                    maxLines = 1,
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 18.sp),
                    label = {
                        Text("Conformed Password",
                            color = colorResource(R.color.black))
                    },  colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colorResource(R.color.black)
                    ),
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                ElevatedButton(
                    onClick = {
                        if (Email.isEmpty()) {
                            Toast.makeText(context, "Enter Name", Toast.LENGTH_SHORT).show()
                        } else if (Name.isEmpty()) {
                            Toast.makeText(context, "Enter Email", Toast.LENGTH_SHORT).show()
                        } else if (Password.isEmpty()) {
                            Toast.makeText(context, "Enter Password", Toast.LENGTH_SHORT).show()
                        } else if (ConfPassword != Password) {
                            Toast.makeText(context, "Re-Enter Password", Toast.LENGTH_SHORT).show()
                        } else {
                            UserAuth.createUserWithEmailAndPassword(Email, Password)
                                .addOnCompleteListener { task ->
                                    if (task.isSuccessful) {
                                        val userId = UserAuth.currentUser?.uid ?: ""
                                        val db = com.google.firebase.Firebase.firestore
                                        val userMap = hashMapOf(
                                            "id" to userId,
                                            "name" to Name,
                                            "email" to Email
                                        )
                                        db.collection("Users").document(userId).set(userMap)
                                        
                                        Toast.makeText(
                                            context,
                                            "Sign up Successfully",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        context.startActivity(Intent(context, SigninActivity::class.java))
                                    } else {
                                        Toast.makeText(context, "Sign up failure: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                                    }
                                }.addOnFailureListener {
                                    Toast.makeText(context, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
                                }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                        .padding(start = 15.dp, end = 15.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorResource(R.color.SkyBlue)
                    )
                ) {
                    Text("Sign Up")
                }
                Spacer(modifier = Modifier.height(15.dp))

                Text("----------or----------",
                    fontSize = 22.sp)

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceAround) {

                    Image(painter = painterResource(R.drawable.google),
                        contentDescription = "",
                        modifier = Modifier.size(46.dp))

                    Image(painter = painterResource(R.drawable.facebook),
                        contentDescription = "",
                        modifier = Modifier.size(46.dp))

                    Image(painter = painterResource(R.drawable.twitter),
                        contentDescription = "",
                        modifier = Modifier.size(46.dp))
                }

                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {

                    Text(
                        " Already have an account ?  ",
                        fontSize = 22.sp
                    )
                    Text(
                        "Sign in ",
                        color = colorResource(R.color.purple_700),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 22.sp,
                        modifier = Modifier.clickable{
                        context.startActivity(Intent(context, SigninActivity::class.java))
                        }
                    )

                }
            }

    }

}