package com.example.voterapp.ui.theme.screens.voter

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.voterapp.R
import com.example.voterapp.data.VoterViewModel
import com.example.voterapp.models.Voter1
import com.example.voterapp.navigation.ROUTE_DASHBOARD
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.tasks.await

@Composable
fun UpdateVoterScreen(navController: NavController,voterId:String){
    val voterViewModel : VoterViewModel = viewModel()
    var voter by remember { mutableStateOf<Voter1?>(null) }
    LaunchedEffect(voterId) {
        val ref = FirebaseDatabase.getInstance().getReference("Voter1").child(voterId)
        val snapshot = ref.get().await()
        voter = snapshot.getValue(Voter1::class.java)?.apply {
            id = voterId
        }
    }
    if (voter==null){
        Box (modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center){ CircularProgressIndicator() }
        return
    }

    var fullname by remember { mutableStateOf(voter!!.fullname?:"") }
    var idnumber by remember { mutableStateOf(voter!!.idnumber?:"") }
    var nationality by remember { mutableStateOf(voter!!.nationality?:"") }
    var pollingstation by remember { mutableStateOf(voter!!.pollingstation?:"") }
    var phonenumber by remember { mutableStateOf(voter!!.phonenumber?:"") }
    var age by remember { mutableStateOf(voter!!.age?:"") }
    val imageUri = remember { mutableStateOf<Uri?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) {
        it?.let { uri -> imageUri.value = uri }
    }

    val context = LocalContext.current
    Box(){
        Image(painter = painterResource(id = R.drawable.add),
            contentDescription = "register background",
            contentScale = ContentScale.FillBounds
        )
    }
    Column (modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = "Update Patient")
        Card(
            shape = CircleShape,
            modifier = Modifier.padding(10.dp).size(200.dp)){
            AsyncImage(
                model = imageUri.value ?: voter!!.imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(200.dp).clickable { launcher.launch("image/*") }
            )
            Text(text = "Tap to change image")
        }
        OutlinedTextField(value = fullname,
            onValueChange = {fullname=it},
            label = { Text("Enter name", ) },
            textStyle = TextStyle(color = Color.Blue),
            placeholder = {Text("Please enter voter's name",)},
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Person icon") },
            modifier = Modifier.fillMaxWidth(0.8f),



            )
        OutlinedTextField(value = idnumber,
            onValueChange = {idnumber=it},
            label = { Text("Enter id number", ) },
            textStyle = TextStyle(color = Color.Blue),
            placeholder = {Text("Please enter id number",)},
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Person icon") },
            modifier = Modifier.fillMaxWidth(0.8f),

            )
        OutlinedTextField(value = nationality,
            onValueChange = {nationality=it},
            label = { Text("Enter nationality", ) },
            textStyle = TextStyle(color = Color.Blue),
            placeholder = {Text("Please enter nationality",)},
            leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = "Location icon") },
            modifier = Modifier.fillMaxWidth(0.8f)

        )

        OutlinedTextField(value = pollingstation,
            onValueChange = {pollingstation=it},
            label = { Text("Enter Polling Station", ) },
            textStyle = TextStyle(color = Color.Blue),
            placeholder = {Text("Please enter Polling Station",)},
            leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = "Location icon") },
            modifier = Modifier.fillMaxWidth(0.8f)

        )

        OutlinedTextField(value = phonenumber,
            onValueChange = {phonenumber=it},
            label = { Text("Enter phone number", ) },
            textStyle = TextStyle(color = Color.Blue),
            placeholder = {Text("Please enter phone number",)},
            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = "Phone icon") },
            modifier = Modifier.fillMaxWidth(0.8f),

            )

        OutlinedTextField(value = age,
            onValueChange = {age=it},
            label = { Text("Enter your age", ) },
            textStyle = TextStyle(color = Color.Blue),
            placeholder = {Text("Please enter your age",)},
            leadingIcon = { Icon(Icons.Default.Info, contentDescription = "Info icon") },
            modifier = Modifier.fillMaxWidth(0.8f),

            )

        Row (modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween){
            Button(onClick = {navController.popBackStack()} ) { Text(text = "Back") }
            Button(onClick ={
                voterViewModel.updateVoter(
                    voterId,
                    imageUri.value,
                    fullname,
                    idnumber,
                    nationality,
                    pollingstation,
                    phonenumber,
                    age,
                    context,
                    navController
                )
            } ) {Text(text = "Update") }
        }

    }
}

