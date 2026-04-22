package com.abhishek.adminpanel

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat.startActivity
import androidx.core.view.WindowCompat.enableEdgeToEdge
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

class LoginScreen: ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LoginPage()
        }
    }
}
@Composable
fun LoginPage(){

    val Auth = Firebase.auth
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize()) {

        Image(painter = painterResource(R.drawable.backimage),
            contentDescription = "",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        var Email by remember { mutableStateOf("") }
        var Password by remember { mutableStateOf("") }

        Column(modifier = Modifier.fillMaxSize()
            .padding(10.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally) {

            Text("Sign in ",
                fontSize = 30.sp,
                color = colorResource(R.color.purple_700),
                fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = Email,
                onValueChange = {Email = it},
                singleLine = true,
                maxLines = 1,
                textStyle = TextStyle(fontSize = 18.sp),
                label = {
                    Text("Email")
                },  colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colorResource(R.color.white),
                    focusedTextColor = colorResource(R.color.white),
                    focusedLabelColor = colorResource(R.color.white),
                    unfocusedLabelColor = colorResource(R.color.white),
                    unfocusedTextColor = colorResource(R.color.white)
                ),
                modifier = Modifier.fillMaxWidth().padding(4.dp),
                shape = RoundedCornerShape(8.dp),
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = Password,
                onValueChange = {Password = it},
                singleLine = true,
                maxLines = 1,
                textStyle = TextStyle(fontSize = 18.sp),
                label = {
                    Text("Password")
                },  colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colorResource(R.color.white),
                    focusedTextColor = colorResource(R.color.white),
                    focusedLabelColor = colorResource(R.color.white),
                    unfocusedLabelColor = colorResource(R.color.white),
                    unfocusedTextColor = colorResource(R.color.white)
                ),
                modifier = Modifier.fillMaxWidth().padding(4.dp),
                shape = RoundedCornerShape(8.dp),
            )
            Spacer(modifier = Modifier.height(10.dp))

            ElevatedButton(
                onClick = {
                    if (Email.isEmpty()){
                        Toast.makeText(context,"Enter Email", Toast.LENGTH_SHORT).show()
                    }else  if (Password.isEmpty()){
                        Toast.makeText(context,"Enter Password", Toast.LENGTH_SHORT).show()
                    }else{
                        Auth.signInWithEmailAndPassword(Email,Password).addOnCompleteListener {
                            if (it.isSuccessful){
                                Toast.makeText(context,"Login Successfully", Toast.LENGTH_SHORT).show()
                                val intent = Intent(context, MainActivity::class.java)
                                context.startActivity(intent)
                            }else{
                                Toast.makeText(context,"Login failure ${it.exception?.message}", Toast.LENGTH_SHORT).show()
                            }
                        }.addOnFailureListener {
                            Toast.makeText(context,"Error Exception ${it.message}", Toast.LENGTH_SHORT).show()
                        }

                    }
                }, modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor =  colorResource(R.color.purple_700),
                )
            ) {
                Text("Sign in")
            }


        }
    }
}