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
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.firestore

@Composable
fun TripScreen() {
    val TripList = remember { mutableStateListOf<TravelCost>() }
    var selectedindex by remember { mutableStateOf(0) }
    val db = Firebase.firestore
    var ShowDialog by remember { mutableStateOf(false) }
    var OpenAlertDialog by remember { mutableStateOf(false) }

    db.collection("TravelCost").addSnapshotListener { Snapshot,Exception->
        TripList.clear()
        if (Exception!= null){
            return@addSnapshotListener
        }

        for (DO in Snapshot!!.documentChanges){

            when(DO.type){
                DocumentChange.Type.ADDED->{
                    val model = DO.document.toObject(TravelCost::class.java)
                    model.id = DO.document.id
                    TripList.add(model)
                }

                DocumentChange.Type.REMOVED->{
                    val model = DO.document.toObject(TravelCost::class.java)
                    model.id = DO.document.id
                    TripList.remove(model)
                }
                DocumentChange.Type.MODIFIED->{
                    val model = DO.document.toObject(TravelCost::class.java)
                    val index = TripList.indexOfFirst { it.id == model.id }
                    if (index!=-1){
                        TripList[index] = model
                    }
                }

                else -> {}
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        LazyColumn(modifier = Modifier.fillMaxWidth()
            .padding(10.dp)) {

            items(TripList.size){ index->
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
                                text = "Source: ${TripList[index].source.toString()}"
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(
                                text = "Destination: ${TripList[index].destination.toString()}"
                            )
                            Text(
                                text = "Trip Cost: ${TripList[index].tripCost.toString()}"
                            )

                        }
                        Icon(Icons.Default.Edit,
                            contentDescription = "",
                            modifier = Modifier.padding(end = 5.dp).clickable{
                                selectedindex = index
                                ShowDialog = true
                            }
                        )
                        Icon(Icons.Default.Delete,
                            contentDescription = "",
                            modifier = Modifier.padding(end = 5.dp).clickable{
                                selectedindex = index
                                OpenAlertDialog = true
                            }
                        )
                    }
                }

            }
        }

        FloatingActionButton(
            onClick = {
                ShowDialog = true
                selectedindex = -1

            }, containerColor = colorResource(R.color.SkyBlue),
            modifier = Modifier.align(Alignment.BottomEnd)
                .padding(10.dp)
        ) {
            Icon(Icons.Default.Add,
                contentDescription = "")
        }
        if (ShowDialog) {
            ShowDialog(
                showDialog = ShowDialog,
                dismiss = { ShowDialog = false },
                selectedindex =selectedindex,
                TripList = TripList,
            )
        }
        if(OpenAlertDialog){
            OpenAlertDialog(
                dismiss = {OpenAlertDialog = false},
                selectedindex =selectedindex,
                TripList = TripList,
            )
        }
    }
}


@Composable
fun OpenAlertDialog(
    dismiss: () -> Unit,
    selectedindex: Int,
    TripList: SnapshotStateList<TravelCost>
) {
    val db = Firebase.firestore
    val context = LocalContext.current
    Dialog(
        onDismissRequest = {
            dismiss()
        },
        content = {
            Box(Modifier.fillMaxWidth().background(colorResource(R.color.white))
                .padding(10.dp),
            ){
                Column(Modifier.fillMaxWidth().padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {

                    Text("Delete this Trip",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))

                    ElevatedButton(
                        onClick = {
                            db.collection("TravelCost").document(TripList[selectedindex].id.toString()).delete()
                                .addOnCompleteListener {
                                    if(it.isSuccessful){
                                        Toast.makeText(context,"Delete data",Toast.LENGTH_SHORT).show()
                                    }else{
                                        Toast.makeText(context,it.exception?.message, Toast.LENGTH_SHORT).show()
                                    }
                                    dismiss()
                                }.addOnFailureListener{
                                    println("CHeck Save Data Exception: ${it.message}")

                                }
                        } , modifier = Modifier.fillMaxWidth()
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
    )
}

@Composable
fun ShowDialog(
    showDialog: Boolean,
    dismiss: () -> Unit,
    selectedindex: Int,
    TripList: SnapshotStateList<TravelCost>
) {
    var Source by remember { mutableStateOf("") }
    var Destination by remember { mutableStateOf("") }
    var Cost by remember { mutableStateOf("") }
    val context = LocalContext.current

    val DB = Firebase.firestore

    if (selectedindex != -1) {
        Source = TripList[selectedindex].source.toString()
        Destination = TripList[selectedindex].destination.toString()
        Cost = TripList[selectedindex].tripCost.toString()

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
                Column(
                    Modifier.fillMaxWidth()
                        .background(colorResource(R.color.DarlBlue)),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(Modifier.height(20.dp))
                    if (selectedindex == -1) {
                        Text(
                            "ADD Trip Details",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Text(
                            "UPDATE Trip Details",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    TextField(
                        value = Source,
                        onValueChange = { Source = it },
                        placeholder = {
                            Text("Enter Source")
                        },
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp)).padding(horizontal = 10.dp)
                    )

                    Spacer(Modifier.height(10.dp))
                    TextField(
                        value = Destination,
                        onValueChange = { Destination = it },
                        placeholder = {
                            Text("Enter Destination ")
                        },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(Modifier.height(10.dp))
                    TextField(
                        value = Cost,
                        onValueChange = { Cost = it },
                        placeholder = {
                            Text("Enter TripCost ")
                        },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(Modifier.height(10.dp))

                    ElevatedButton(
                        onClick = {
                            if (Source.isEmpty()) {
                                Toast.makeText(context, "Enter Source", Toast.LENGTH_SHORT).show()
                            } else if (Destination.isEmpty()) {
                                Toast.makeText(context, "Enter Destination", Toast.LENGTH_SHORT).show()
                            } else if (Cost.isEmpty()) {
                                Toast.makeText(context, "Enter Trip Cost", Toast.LENGTH_SHORT)
                                    .show()
                            }else {
                                val entity = TravelCost(
                                    source = Source, destination = Destination, tripCost = Cost
                                )
                                if (selectedindex == -1) {
                                    DB.collection("TravelCost").add(entity)
                                    Toast.makeText(
                                        context,
                                        "Data Added Successfully",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    dismiss()
                                } else {
                                    entity.id = TripList[selectedindex].id.toString()
                                    DB.collection("TravelCost")
                                        .document(TripList[selectedindex].id.toString()).set(entity)
                                    Toast.makeText(
                                        context,
                                        "update Added Successfully",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    dismiss()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                            .padding(15.dp)
                    ) {
                        if (selectedindex == -1) {
                            Text("ADD")
                        } else {
                            Text("UPDATE")
                        }
                    }
                }
            }
        }
    )
}