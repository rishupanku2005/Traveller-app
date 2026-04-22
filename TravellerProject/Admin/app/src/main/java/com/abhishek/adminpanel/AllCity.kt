@file:JvmName("AllCityKt")

package com.abhishek.adminpanel

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.firestore


@Composable
fun  PlaceScreen(){
    val CityList = remember { mutableStateListOf<CityData>() }
    var selectedindex by remember { mutableStateOf(0) }
    val db = Firebase.firestore
    var showDialog by remember { mutableStateOf(false) }
    var ShowAlertDialog by remember { mutableStateOf(false) }

    db.collection("CityData").addSnapshotListener { Snapshot,Exception->
        CityList.clear()
        if (Exception!= null){
            return@addSnapshotListener
        }

        for (DO in Snapshot!!.documentChanges){

            when(DO.type){
                DocumentChange.Type.ADDED->{
                    val model = DO.document.toObject(CityData::class.java)
                    model.id = DO.document.id
                    CityList.add(model)
                }

                DocumentChange.Type.REMOVED->{
                    val model = DO.document.toObject(CityData::class.java)
                    model.id = DO.document.id
                    CityList.remove(model)
                }
                DocumentChange.Type.MODIFIED->{
                    val model = DO.document.toObject(CityData::class.java)
                    val index = CityList.indexOfFirst { it.id == model.id }
                    if (index!=-1){
                        CityList[index] = model
                    }
                }

                else -> {}
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        LazyColumn(modifier = Modifier.fillMaxWidth()
            .padding(10.dp)) {

            items(CityList.size){index->
                Card(modifier = Modifier.fillMaxWidth()
                    .padding(10.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = colorResource(R.color.white)),
                    elevation = CardDefaults.elevatedCardElevation(
                        defaultElevation = 8.dp,
                        pressedElevation = 15.dp
                    )) {
                    Row(modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)
                            .padding(8.dp)) {

                            Text(
                                text = CityList[index].city.toString()
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(
                                text = "Travel Cost : ${CityList[index].travelCost.toString()}",
                            )
//                            Text(
//                                text = PlacesList[index].citycost.toString()
//                            )
//
                        }
                        Icon(Icons.Default.Edit,
                            contentDescription = "",
                            modifier = Modifier.padding(end = 5.dp).clickable{
                                selectedindex = index
                                showDialog = true
                            }
                        )
                        Icon(Icons.Default.Delete,
                            contentDescription = "",
                            modifier = Modifier.padding(end = 5.dp).clickable{
                                selectedindex = index
                                ShowAlertDialog = true
                            }
                        )
                    }
                }

            }
        }

        FloatingActionButton(
            onClick = {
                showDialog = true
                selectedindex = -1

            }, containerColor = colorResource(R.color.SkyBlue),
            modifier = Modifier.align(Alignment.BottomEnd)
                .padding(10.dp)
        ) {
            Icon(Icons.Default.Add,
                contentDescription = "")
        }
        if (showDialog) {
            OpenDialog(
                showDialog = showDialog,
                dismiss = { showDialog = false },
                selectedindex =selectedindex,
                CityList = CityList,
            )
        }
        if(ShowAlertDialog){
            AlertShowDialog(
                dismiss = {ShowAlertDialog = false},
                selectedindex =selectedindex,
                CityList = CityList,
            )
        }
    }
}

@Composable
fun AlertShowDialog(
    dismiss: () -> Unit,
    selectedindex: Int,
    CityList: SnapshotStateList<CityData>
) {
    val db = Firebase.firestore
    val context = LocalContext.current
    Dialog(
        onDismissRequest = {
            dismiss()
        },
        content = {
            Surface( shape = RoundedCornerShape(20.dp),
                color = colorResource(R.color.white),
                tonalElevation = 8.dp) {
            Box(
                Modifier.fillMaxWidth().background(colorResource(R.color.white))
                    .padding(10.dp),
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        "Delete this Place",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))

                    ElevatedButton(
                        onClick = {
                            db.collection("CityData")
                                .document(CityList[selectedindex].id.toString()).delete()
                                .addOnCompleteListener {
                                    if (it.isSuccessful) {
                                        Toast.makeText(context, "Delete data", Toast.LENGTH_SHORT)
                                            .show()
                                    } else {
                                        Toast.makeText(
                                            context,
                                            it.exception?.message,
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                    dismiss()
                                }.addOnFailureListener {
                                    println("CHeck Save Data Exception: ${it.message}")

                                }
                        }, modifier = Modifier.fillMaxWidth()
                            .padding(25.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorResource(R.color.SkyBlue)
                        )
                    ) {
                        Text("Delete")
                    }

                }
            }
        }
        }

    )
}

@Composable
fun OpenDialog(
    showDialog: Boolean,
    dismiss: () -> Unit,
    selectedindex: Int,
    CityList: SnapshotStateList<CityData>
) {

    var CityName by remember { mutableStateOf("") }
    var TravelCost by remember { mutableStateOf("") }

    val context = LocalContext.current

    val DB  = Firebase.firestore

    if (selectedindex != -1){
        CityName = CityList[selectedindex].city.toString()
        TravelCost = CityList[selectedindex].travelCost.toString()
    }
    Dialog(
        onDismissRequest = {
            dismiss()
        },
        properties = DialogProperties(
            dismissOnClickOutside = true
        ),

        content = {
            Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))) {
                Column( Modifier.fillMaxWidth()
                    .background(colorResource(R.color.DarlBlue)),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(Modifier.height(20.dp))
                    if (selectedindex ==-1) {
                        Text(
                            "ADD Place",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }else{
                        Text(
                            "UPDATE Place",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    TextField(
                        value = CityName,
                        onValueChange = {CityName = it  },
                        placeholder = {
                            Text("Enter City")
                        },
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp)).padding(horizontal = 10.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Spacer(Modifier.height(10.dp))
                    TextField(
                        value = TravelCost,
                        onValueChange = {TravelCost = it  },
                        placeholder = {
                            Text("Enter Travel Cost")
                        },
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp)).padding(horizontal = 10.dp)
                    )
                    Spacer(Modifier.height(10.dp))

                    ElevatedButton(
                        onClick = {
                            if (CityName.isEmpty()){
                                Toast.makeText(context,"Enter City Name", Toast.LENGTH_SHORT).show()
                            } else if (TravelCost.isEmpty()){
                            Toast.makeText(context,"Enter Travel Cost", Toast.LENGTH_SHORT).show()
                            }else {
                                val entity = CityData(city = CityName, travelCost = TravelCost)
                                if (selectedindex == -1) {
                                    DB.collection("CityData").add(entity)
                                    Toast.makeText(context, "Data Added Successfully", Toast.LENGTH_SHORT).show()
                                    dismiss()
                                }else {
                                    entity.id = CityList[selectedindex].id.toString()
                                    DB.collection("CityData")
                                        .document(CityList[selectedindex].id.toString()).set(entity)
                                    Toast.makeText(context, "update Added Successfully", Toast.LENGTH_SHORT).show()
                                    dismiss()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                            .padding(15.dp)
                    ) {
                        if (selectedindex==-1) {
                            Text("ADD")
                        }else{
                            Text("UPDATE")
                        }
                    }
                }
            }
        }
    )
}
