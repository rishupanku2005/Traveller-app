
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abhishek.adminpanel.HotelData
import com.abhishek.adminpanel.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.firestore

@Composable
fun HotelsScreen() {
    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        val HotelList = remember { mutableStateListOf<HotelData>()}
        val db = Firebase.firestore
        var isadminAccept by remember { mutableStateOf(false) }
        val context = LocalContext.current

            db.collection("HotelData").addSnapshotListener {value, error ->

                if(error!=null){
                    println("Check Hotel Data: ${error.message.toString()}")
                    return@addSnapshotListener
                }
                for (doc in value!!.documentChanges){
                    println("Hotel Screen Working")
                    when(doc.type){
                        DocumentChange.Type.ADDED->{
                            val hotelModel = doc.document.toObject(HotelData::class.java)
                            hotelModel.id = doc.document.id

                            HotelList.add(hotelModel)
                            println("Check Hotel Model all :$HotelList")
                        }
                        DocumentChange.Type.MODIFIED ->{
                            val hotelModel = doc.document.toObject(HotelData::class.java)
                            hotelModel.id = doc.document.id
                            val index = HotelList.indexOfFirst { it-> it.id == hotelModel.id}

                            HotelList[index] = hotelModel

                        }
                        DocumentChange.Type.REMOVED -> {

                        }
                    }
                }

}

//        db.collection("HotelData").get().addOnCompleteListener {
//            if(it.isSuccessful){
//                val model = it.result.toObjects(HotelData::class.java)
//             HotelList.addAll(model)
//            }else{
//                println("Check Excption of collection: ${it.exception?.message}")
//            }
//        }.addOnFailureListener {
//            println("Check addOnFailureListener : ${it.message}")
//        }

        LazyColumn(modifier = Modifier
            .fillMaxSize()
            .padding(10.dp)) {

            items(HotelList.size){index->
                Card(modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .padding(10.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = colorResource(R.color.white)
                    )){
                    Row(modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center) {

                        Image(
                            painter = painterResource(R.drawable.hotelimage),
                            contentDescription = "",
                            modifier = Modifier.size(120.dp),
                            contentScale = ContentScale.Crop
                        )

                        Column(
                            Modifier
                                .weight(1f)
                                .padding(8.dp)
                        ) {
                            Text(
                                text = HotelList[index].hotelName.toString(),
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(
                                text = HotelList[index].ownerName.toString(),
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                            )
                            Text(
                                text = HotelList[index].address.toString(),
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                            )
                            Text(
                                text = "City: ${HotelList[index].city.toString()}",
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                            )
                            Text(
                                text = "Price: ${HotelList[index].Price.toString()}",
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                            )
                        }
                        if (!HotelList[index].adminAccept) {
                         //   println("Check Value of: idAdminAccpet: ${HotelList[index].isAdminAccept}")
                            Icon(
                                painter = painterResource(R.drawable.accept),
                                contentDescription = "",
                                modifier = Modifier
                                    .size(25.dp)
                                    .clickable {
                                        db.collection("HotelData")
                                            .document(HotelList[index].id.toString())
                                            .update("adminAccept", true)
                                            .addOnCompleteListener {
                                                if (it.isSuccessful) {
                                                    isadminAccept = true
                                                    println("Check  Admin: $isadminAccept")
                                                    Toast.makeText(
                                                        context,
                                                        "Approve",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                } else {
                                                    print("Check Error ${it.exception?.message}")
                                                    Toast.makeText(
                                                        context,
                                                        "unApproved",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                            }
                                    }
                            )
                            Spacer(Modifier.width(5.dp))
                            Icon(
                                painter = painterResource(R.drawable.reject),
                                contentDescription = "",
                                modifier = Modifier
                                    .size(33.dp)
                                    .clickable {
                                        db.collection("HotelData")
                                            .document(HotelList[index].id.toString())
                                            .update("adminAccept", false)
                                            .addOnCompleteListener {
                                                if (it.isSuccessful) {
                                                    isadminAccept = false
                                                    println("Check  Admin: $isadminAccept")
                                                    Toast.makeText(
                                                        context,
                                                        "UnApproved",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                } else {
                                                    print("Check Error ${it.exception?.message}")
                                                    Toast.makeText(
                                                        context,
                                                        "Approve",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                            }
                                    }
                            )
                        }else{
                            println("Check Value of: idAdminAccpet: ${HotelList[index].adminAccept}")

                            Box(
                                modifier = Modifier.padding(10.dp).background(color = Color.LightGray, shape = RoundedCornerShape(7.dp)),
                                contentAlignment = Alignment.Center){
                                Text("Approved", modifier = Modifier.padding(10.dp))
                            }
                        }
                    }
                }

            }
        }
    }
}




