package com.abhishek.adminpanel

import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.net.http.HttpResponseCache
import android.net.http.HttpResponseCache.install
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import coil.size.Scale
import com.google.android.gms.auth.api.signin.internal.Storage
import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.firestore
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.toString


@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun  CityScreen() {
    val PlaceList = remember { mutableStateListOf<TouristPlace>() }
    var selectedindex by remember { mutableStateOf(0) }
    val db = Firebase.firestore
    var ShowDialog by remember { mutableStateOf(false) }
    var OpenAlertDialog by remember { mutableStateOf(false) }
    var OpenDialog by remember { mutableStateOf(false) }
    var imageUrl by remember { mutableStateOf("") }

    db.collection("TouristPlace").addSnapshotListener { Snapshot,Exception->
        PlaceList.clear()
        if (Exception!= null){
            return@addSnapshotListener
        }

        for (DO in Snapshot!!.documentChanges){

            when(DO.type){
                DocumentChange.Type.ADDED->{
                    val model = DO.document.toObject(TouristPlace::class.java)
                    model.id = DO.document.id
                    PlaceList.add(model)
                }

                DocumentChange.Type.REMOVED->{
                    val model = DO.document.toObject(TouristPlace::class.java)
                    model.id = DO.document.id
                    PlaceList.remove(model)
                }
                DocumentChange.Type.MODIFIED->{
                    val model = DO.document.toObject(TouristPlace::class.java)
                    val index = PlaceList.indexOfFirst { it.id == model.id }
                    if (index!=-1){
                        PlaceList[index] = model
                    }
                }

                else -> {}
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        LazyColumn(modifier = Modifier.fillMaxWidth()
            .padding(10.dp)) {

            items(PlaceList.size){ index->
                Card(modifier = Modifier.fillMaxWidth()
                    .padding(10.dp).clickable{
                        OpenDialog = true
                        selectedindex = index
                    },
                    colors = CardDefaults.cardColors(
                        containerColor = colorResource(R.color.white)),
                    elevation = CardDefaults.elevatedCardElevation(
                        defaultElevation = 8.dp,
                        pressedElevation = 15.dp
                    )) {
                    Row(modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(
                            model = PlaceList[index].image,
                            placeholder = painterResource(R.drawable.ic_launcher_background),
                            modifier = Modifier.size(100.dp),
                            contentDescription =  "",
                            contentScale = ContentScale.Crop,
                        )
                        Column(Modifier.weight(1f)
                            .padding(8.dp)) {


                            Text(
                                text = PlaceList[index].cityName.toString()
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(
                                text = "Tourist Place : ${PlaceList[index].toruistPlace.toString()}"
                            )
                            Text(
                                text = "Tourist Place Cost : ${PlaceList[index].toruistPlaceCost.toString()}"
                            )
                            Text(
                                text = "Food Cost : ${PlaceList[index].foodcost.toString()}"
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
                PlaceList = PlaceList,
            )
        }
        if(OpenAlertDialog){
            OpenAlertDialog(
                dismiss = {OpenAlertDialog = false},
                selectedindex =selectedindex,
                PlaceList = PlaceList,
            )
        }

       if (OpenDialog){
           AlertShowDialog(
               dismiss = {OpenDialog = false},
               selectedindex =selectedindex,
               PlaceList = PlaceList,
           )
       }

    }
}
@Composable
fun AlertShowDialog(
    dismiss: () -> Unit,
    selectedindex: Int,
    PlaceList: SnapshotStateList<TouristPlace>
) {
    Dialog(
        onDismissRequest = {
            dismiss()
        },
        properties = DialogProperties(
            dismissOnClickOutside = true
        ),

        content = {
            Box(modifier = Modifier.fillMaxWidth()
                .padding(10.dp).background(colorResource(R.color.white))) {
            Column(
                Modifier.fillMaxWidth()
                    .padding(8.dp)
            ) {

                Spacer(Modifier.height(5.dp))
                Text(
                    text = "Total Cost : ${PlaceList[selectedindex].total.toString()}",
                    color = colorResource(R.color.DarlBlue),
                    fontWeight = FontWeight.Bold
                )

            }
        }
        }
    )


}

@Composable
fun OpenAlertDialog(
    dismiss: () -> Unit,
    selectedindex: Int,
    PlaceList: SnapshotStateList<TouristPlace>
) {
    val db = Firebase.firestore
    val context = LocalContext.current
    Dialog(
        onDismissRequest = {
            dismiss()
        },
        content = {
            Box(Modifier.fillMaxWidth().background(colorResource(R.color.white))
                .padding(10.dp).clip(shape = RoundedCornerShape(20.dp)),
            ){
                Column(Modifier.fillMaxWidth().padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {

                    Text("Delete Tourist place",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))

                    ElevatedButton(
                        onClick = {
                            db.collection("TouristPlace").document(PlaceList[selectedindex].id.toString()).delete()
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

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
fun ShowDialog(
    showDialog: Boolean,
    dismiss: () -> Unit,
    selectedindex: Int,
    PlaceList: SnapshotStateList<TouristPlace>,

) {
    var City by remember { mutableStateOf("") }
    var TouristPlaceName by remember { mutableStateOf("") }
    var PlaceCost by remember { mutableStateOf("") }
    var Foodcost by remember { mutableStateOf("") }
    var Getimage by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }


    val context = LocalContext.current
    val DB  = Firebase.firestore

    LaunchedEffect(selectedindex) {
        if (selectedindex != -1) {
            City = PlaceList[selectedindex].cityName
            PlaceCost = PlaceList[selectedindex].toruistPlaceCost
            TouristPlaceName = PlaceList[selectedindex].toruistPlace
            Foodcost = PlaceList[selectedindex].foodcost
            Getimage = PlaceList[selectedindex].image.toString()
        }
    }
    Dialog(
        onDismissRequest = {
            dismiss()
        },
        properties = DialogProperties(
            dismissOnClickOutside = true
        ),
        content = {
            Card(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)),
                ) {
                Column( Modifier.fillMaxWidth()
                    .background(colorResource(R.color.DarlBlue)),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(Modifier.height(20.dp))
                    if (selectedindex ==-1) {
                        Text(
                            "ADD Tourist place",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorResource(R.color.white)
                        )
                    }else{
                        Text(
                            "UPDATE Tourist place",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorResource(R.color.white)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    val supabase = createSupabaseClient(
                    supabaseUrl = SupaBseObject.supabaseUrl,
                    supabaseKey = SupaBseObject.supabaseKey
                ) {
                    install(io.github.jan.supabase.storage.Storage)
                }

                    val context = LocalContext.current
                    var imageUri by remember { mutableStateOf<Uri?>(null) }
                    val checkpermission = rememberLauncherForActivityResult(
                        ActivityResultContracts.RequestPermission()) {
                        if(it){
                            Toast.makeText(context, "Permission Granted", Toast.LENGTH_SHORT).show()
                        }else{
                            Toast.makeText(context, "Permission Not Granted", Toast.LENGTH_SHORT).show()
                        }
                    }

                    val pickGallery = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) {
                        imageUri = it
                        CoroutineScope(Dispatchers.IO).launch {
                            val fileName = "${System.currentTimeMillis()}.jpg"
                            val inputStream = context.contentResolver.openInputStream(imageUri!!)
                            val bytes = inputStream?.readBytes()

                            val bucket = supabase.storage.from("image_gallery")
                            bucket.upload(
                                path = fileName,
                                data = bytes!!,
                            )
                             imageUrl = bucket.publicUrl(fileName)
                            println("Get Image Public Url: $imageUrl")
                        }
                    }
                    AsyncImage(
                        model = imageUri,
                        placeholder = painterResource(R.drawable.ic_launcher_background),
                        modifier = Modifier.size(200.dp),
                        contentDescription =  ""
                    )
                    TextField(
                        value = Getimage,
                        onValueChange = {Getimage = it  },
                        placeholder = {
                            Text("Open Gallery")
                            Icon(painter = painterResource(R.drawable.gallery),
                                contentDescription = "",
                                modifier = Modifier.padding(horizontal = 100.dp)
                                    .size(26.dp)
                                    .clickable(
                                        onClick = {
                                            if(CheckPermission(context)){
                                                pickGallery.launch("image/*")
                                            }else{
                                                checkpermission.launch(android.Manifest.permission.READ_MEDIA_IMAGES)
                                            }
                                        }
                                    )
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp)).padding(horizontal = 10.dp),

                    )
                    Spacer(Modifier.height(10.dp))
                    TextField(
                        value = City,
                        onValueChange = {City = it  },
                        placeholder = {
                            Text("Enter City")
                        },
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp)).padding(horizontal = 10.dp)
                    )

                    Spacer(Modifier.height(10.dp))
                    TextField(
                        value = TouristPlaceName,
                        onValueChange = {TouristPlaceName = it  },
                        placeholder = {
                            Text("Enter Tourist Place ")
                        },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(Modifier.height(10.dp))
                    TextField(
                        value = PlaceCost,
                        onValueChange = {PlaceCost = it },
                        placeholder = {
                            Text("Enter Place Cost ")
                        },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(Modifier.height(10.dp))
                    TextField(
                        value = Foodcost,
                        onValueChange = {Foodcost = it },
                        placeholder = {
                            Text("Enter Food Cost ")
                        },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )


                    Spacer(Modifier.height(10.dp))

                    ElevatedButton(
                        onClick = {
                            if (City.isEmpty()){
                                Toast.makeText(context,"Enter City", Toast.LENGTH_SHORT).show()
                            }else if (TouristPlaceName.isEmpty()){
                                Toast.makeText(context,"Enter Tourist Place Name", Toast.LENGTH_SHORT).show()
                            }else if (PlaceCost.isEmpty()){
                                Toast.makeText(context,"Enter Place Cost", Toast.LENGTH_SHORT).show()
                            }else if (Foodcost.isEmpty()){
                                Toast.makeText(context,"Enter Food Cost", Toast.LENGTH_SHORT).show()
                            }else {
                                val tCost = PlaceCost.toIntOrNull() ?: 0
                                val fCost = Foodcost.toIntOrNull() ?: 0
                                val totalVal = tCost + fCost
                                val entity = TouristPlace(
                                    cityName = City, 
                                    toruistPlace = TouristPlaceName, 
                                    toruistPlaceCost = PlaceCost, 
                                    foodcost = Foodcost, 
                                    total = totalVal.toString(),
                                    image = imageUrl
                                )
                                if (selectedindex == -1 && imageUrl!=null) {
                                    DB.collection("TouristPlace").add(entity)
                                    Toast.makeText(context, "Data Added Successfully", Toast.LENGTH_SHORT).show()
                                    dismiss()
                                }else {
                                    entity.id = PlaceList[selectedindex].id.toString()
                                    DB.collection("TouristPlace")
                                        .document(PlaceList[selectedindex].id.toString()).set(entity)
                                    Toast.makeText(context, "Update Successful", Toast.LENGTH_SHORT).show()
                                    dismiss()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                            .padding(15.dp),

                    ) {
                        if (selectedindex==-1) {
                            Text("ADD")
                        }else{
                            Text("UPDATE")
                        }
                    }
                }
            }
        },

    )
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
fun CheckPermission(context: Context): Boolean{
    return ContextCompat.checkSelfPermission(context,android.Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED
}
