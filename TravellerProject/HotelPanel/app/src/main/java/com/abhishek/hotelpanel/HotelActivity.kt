package com.abhishek.hotelpanel

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore

class HotelActivity: ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HotelSignup()
        }
    }
}
@Composable
fun HotelSignup(){
    Box(modifier = Modifier.fillMaxSize()) {

        var Hotelname by remember { mutableStateOf("") }
        var Ownename by remember { mutableStateOf("") }
        var Email by remember { mutableStateOf("") }
        var Password by remember { mutableStateOf("") }
        var Address by remember { mutableStateOf("") }
        var Aadharnumber  by remember { mutableStateOf("") }
        var Prices  by remember { mutableStateOf("") }
        var City by remember { mutableStateOf("") }

        val auth = Firebase.auth
        val db = Firebase.firestore
        val context = LocalContext.current


        Column(modifier = Modifier.fillMaxSize()
            .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center) {

            Text("Hotel Registration",
                fontSize = 35.sp,
                fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = Hotelname,
                onValueChange = {Hotelname = it},
                singleLine = true,
                maxLines = 2,
                label = {
                    Text("Hotel Name")
                },
                modifier = Modifier.fillMaxWidth()
                    .padding(
                        10.dp
                    )
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = Ownename,
                onValueChange = {Ownename = it},
                singleLine = true,
                maxLines = 2,
                label = {
                    Text("Owner Name")
                },
                modifier = Modifier.fillMaxWidth()
                    .padding(
                        10.dp
                    )
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = Email,
                onValueChange = {Email = it},
                singleLine = true,
                maxLines = 2,
                label = {
                    Text("Email")
                },
                modifier = Modifier.fillMaxWidth()
                    .padding(
                        10.dp
                    )
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = Password,
                onValueChange = {Password = it},
                singleLine = true,
                maxLines = 2,
                label = {
                    Text("Password")
                },
                modifier = Modifier.fillMaxWidth()
                    .padding(
                        10.dp
                    )
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = City,
                onValueChange = {City = it},
                singleLine = true,
                maxLines = 1,
                label = {
                    Text("City")
                },
                modifier = Modifier.fillMaxWidth()
                    .padding(
                        10.dp
                    )
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = Address,
                onValueChange = {Address = it},
                singleLine = true,
                maxLines = 2,
                label = {
                    Text("Enter Address")
                },
                modifier = Modifier.fillMaxWidth()
                    .padding(
                        10.dp
                    )
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = Aadharnumber,
                onValueChange = {Aadharnumber = it},
                singleLine = true,
                maxLines = 2,
                label = {
                    Text(" Aadhar Number")
                },
                modifier = Modifier.fillMaxWidth()
                    .padding(
                        10.dp
                    )
            )
            OutlinedTextField(
                value = Prices,
                onValueChange = {Prices = it},
                singleLine = true,
                maxLines = 1,
                label = {
                    Text(" Hotel Price")
                },
                modifier = Modifier.fillMaxWidth()
                    .padding(
                        10.dp
                    )
            )
            Spacer(modifier = Modifier.height(10.dp))
            ElevatedButton(
                onClick = {
                    if (Hotelname.isEmpty()){
                        Toast.makeText(context,"Enter Hotel Name", Toast.LENGTH_SHORT).show()
                    }else if (Ownename.isEmpty()){
                        Toast.makeText(context,"Enter Name", Toast.LENGTH_SHORT).show()
                    }else if (Email.isEmpty()){
                        Toast.makeText(context,"Enter Email", Toast.LENGTH_SHORT).show()
                    }else if (Password.isEmpty()){
                        Toast.makeText(context,"Enter Password", Toast.LENGTH_SHORT).show()
                    }else if (City.isEmpty()){
                        Toast.makeText(context,"Enter City", Toast.LENGTH_SHORT).show()
                    }else if (Address.isEmpty()){
                        Toast.makeText(context,"Enter Address", Toast.LENGTH_SHORT).show()
                    }else if (Aadharnumber.isEmpty()){
                        Toast.makeText(context,"Enter Aadhar Number", Toast.LENGTH_SHORT).show()
                    }else if (Prices.isEmpty()){
                        Toast.makeText(context,"Enter Hotel Price", Toast.LENGTH_SHORT).show()
                    }else{

                        auth.createUserWithEmailAndPassword(Email,Password).addOnCompleteListener { task->
                            if(task.isSuccessful){
                                val entity = HotelData(
                                    id = auth.currentUser?.uid.toString(),
                                    hotelName = Hotelname, ownerName = Ownename, email = Email,
                                    passowrd = Password, address = Address, aadharNumber = Aadharnumber, isAdminAccept = false, Price = Prices, city = City)
                                db.collection("HotelData").document(auth.currentUser?.uid.toString()).set(entity).addOnCompleteListener {
                                    if (it.isSuccessful){
                                        Toast.makeText(context,"Registered Successfully", Toast.LENGTH_SHORT).show()
                                    }else{
                                        Toast.makeText(context,"Data  failure ${it.exception?.message}", Toast.LENGTH_SHORT).show()
                                    }
                                }
                                val intent = Intent(context, LoginActivity::class.java)
                                context.startActivity(intent)

                            }else{
                                Toast.makeText(context, task.exception?.message, Toast.LENGTH_SHORT).show()
                            }
                        }

                    }

                },
                modifier = Modifier.fillMaxWidth()
                    .padding(start = 30.dp, end = 30.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorResource(R.color.LightGreen)
                )
            ) {
                Text("Submit")
            }
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center) {
                Text("Already have an account ? ")
                Spacer(Modifier.height(20.dp))
                Text(
                    "Sign In",
                    modifier = Modifier.clickable {
                        context.startActivity(Intent(context, LoginActivity::class.java))
                    }
                )
            }
        }
    }

}