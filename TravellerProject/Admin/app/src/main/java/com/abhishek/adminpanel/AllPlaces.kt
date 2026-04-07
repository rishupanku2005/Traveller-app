package com.abhishek.adminpanel

import android.util.EventLogTags
import android.widget.Toast
import androidx.compose.foundation.Image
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.firestore

//@Preview(showSystemUi = true)
@Composable
fun PlaceScreen() {
    val PlacesList = remember { mutableStateListOf<PlacesData>() }
    var selectedindex by remember { mutableStateOf(0) }
    val db = Firebase.firestore
    var showDialog by remember { mutableStateOf(false) }
    var ShowAlertDialog by remember { mutableStateOf(false) }

    db.collection("PlacesData").addSnapshotListener { Snapshot,Exception->
        PlacesList.clear()
        if (Exception!= null){
            return@addSnapshotListener
        }

        for (DO in Snapshot!!.documentChanges){

            when(DO.type){
                DocumentChange.Type.ADDED->{
                    val model = DO.document.toObject(PlacesData::class.java)
                    model.id = DO.document.id
                    PlacesList.add(model)
                }

                DocumentChange.Type.REMOVED->{
                    val model = DO.document.toObject(PlacesData::class.java)
                    model.id = DO.document.id
                    PlacesList.remove(model)
                }
                DocumentChange.Type.MODIFIED->{
                    val model = DO.document.toObject(PlacesData::class.java)
                    val index = PlacesList.indexOfFirst { it.id == model.id }
                    if (index!=-1){
                        PlacesList[index] = model
                    }
                }

                else -> {}
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        LazyColumn(modifier = Modifier.fillMaxWidth()
            .padding(10.dp)) {

            items(PlacesList.size){index->
                Card(modifier = Modifier.fillMaxWidth()
                    .padding(10.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = colorResource(R.color.SkyBlue)
                    )) {
                    Row(modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)
                            .padding(8.dp)) {

                            Text(
                                text = PlacesList[index].place.toString()
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(
                                text = PlacesList[index].location.toString(),
                            )
                            Text(
                                text = PlacesList[index].description.toString()
                            )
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
                PlacesList = PlacesList,
            )
        }
        if(ShowAlertDialog){
            AlertShowDialog(
                dismiss = {ShowAlertDialog = false},
                selectedindex =selectedindex,
                PlacesList = PlacesList,
            )
        }
    }
}

@Composable
fun AlertShowDialog(
    dismiss: () -> Unit,
    selectedindex: Int,
    PlacesList: SnapshotStateList<PlacesData>
) {
    val db = Firebase.firestore
    val context = LocalContext.current
    Dialog(
        onDismissRequest = {
            dismiss()
        },
        content = {
            Box(Modifier.fillMaxWidth().background(colorResource(R.color.SkyBlue))
                .padding(10.dp),
            ){
                Column(Modifier.fillMaxWidth().padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {

                    Text("Delete this Place",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))

                    ElevatedButton(
                        onClick = {
                            db.collection("PlacesData").document(PlacesList[selectedindex].id.toString()).delete()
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
                            containerColor = colorResource(R.color.blue)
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
fun OpenDialog(
    showDialog: Boolean,
    dismiss: () -> Unit,
    selectedindex: Int,
    PlacesList: SnapshotStateList<PlacesData>
) {

    var PlaceName by remember { mutableStateOf("") }
    var Location by remember { mutableStateOf("") }
    var  Description by remember { mutableStateOf("") }
    val context = LocalContext.current

    val DB  = Firebase.firestore

    if (selectedindex != -1){
        PlaceName = PlacesList[selectedindex].place.toString()
        Location = PlacesList[selectedindex].location.toString()
        Description = PlacesList[selectedindex].description.toString()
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
                        value = PlaceName,
                        onValueChange = {PlaceName = it  },
                        placeholder = {
                            Text("Enter Place")
                        },
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp)).padding(horizontal = 10.dp)
                    )

                    Spacer(Modifier.height(10.dp))
                    TextField(
                        value = Location,
                        onValueChange = {Location = it  },
                        placeholder = {
                            Text("Enter Location ")
                        },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(Modifier.height(10.dp))
                    TextField(
                        value = Description,
                        onValueChange = {Description = it  },
                        placeholder = {
                            Text("Enter Destination ")
                        },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(Modifier.height(10.dp))

                    ElevatedButton(
                        onClick = {
                            if (PlaceName.isEmpty()){
                                Toast.makeText(context,"Enter Name", Toast.LENGTH_SHORT).show()
                            }else if (Location.isEmpty()){
                                Toast.makeText(context,"Enter class", Toast.LENGTH_SHORT).show()
                            }else if (Description.isEmpty()){
                                Toast.makeText(context,"Enter class", Toast.LENGTH_SHORT).show()
                            }else {
                                val entity = PlacesData(place = PlaceName, location = Location, description = Description)
                                if (selectedindex == -1) {
                                    DB.collection("PlacesData").add(entity)
                                    Toast.makeText(context, "Data Added Successfully", Toast.LENGTH_SHORT).show()
                                    dismiss()
                                }else {
                                    entity.id = PlacesList[selectedindex].id.toString()
                                    DB.collection("PlacesData")
                                        .document(PlacesList[selectedindex].id.toString()).set(entity)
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
