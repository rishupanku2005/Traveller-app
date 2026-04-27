package com.abhishek.adminpanel

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

data class SystemUser(
    val id: String = "",
    val name: String = "",
    val email: String = ""
)

@Composable
fun AdminUsersScreen() {
    val usersList = remember { mutableStateListOf<SystemUser>() }
    val db = Firebase.firestore

    LaunchedEffect(Unit) {
        db.collection("Users").get().addOnSuccessListener { result ->
            usersList.clear()
            for (doc in result) {
                val user = doc.toObject(SystemUser::class.java)
                usersList.add(user)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Registered Users", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = colorResource(R.color.DarlBlue))
        Spacer(modifier = Modifier.height(16.dp))
        
        LazyColumn {
            items(usersList) { user ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = colorResource(R.color.white)),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(user.name, fontWeight = FontWeight.Bold)
                        Text(user.email, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}
