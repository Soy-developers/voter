package com.example.voterapp.ui.theme.screens.voter


import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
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
import com.example.voterapp.navigation.ROUTE_DASHBOARD
import com.example.voterapp.navigation.ROUTE_VIEW_VOTER

@Composable
fun AddVoterScreen(navController: NavController){
    var fullname by remember { mutableStateOf("") }
    var idnumber by remember { mutableStateOf("") }
    var nationality by remember { mutableStateOf("") }
    var pollingstation by remember { mutableStateOf("") }
    var selectedCountry by remember { mutableStateOf("Select a country") }
    var phonenumber by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    val email by remember { mutableStateOf("") }
    val imageUri = rememberSaveable() { mutableStateOf<Uri?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) {
            uri: Uri? -> uri?.let { imageUri.value=it }
    }
    val voterViewModel : VoterViewModel = viewModel()
    val context = LocalContext.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF2E7D32), // Top - Dark Green
                        Color(0xFF66BB6A), // Middle - Medium Green
                        Color(0xFFC8E6C9)  // Bottom - Light Green
                    )
                )
            )
    )
    Column (modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = "Add Voter")
        LazyColumn (horizontalAlignment = Alignment.CenterHorizontally){
            item {
                Card(
                    shape = CircleShape,
                    modifier = Modifier.padding(10.dp).size(200.dp)){
                    AsyncImage(
                        model = imageUri.value ?: R.drawable.outline_person_24,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(200.dp).clickable { launcher.launch("image/*") }
                    )
                }
                OutlinedTextField(value = fullname,
                    onValueChange = {fullname=it},
                    label = { Text("Enter full name", ) },
                    textStyle = TextStyle(color = Color.Blue),
                    placeholder = {Text("Please enter full name",)},
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Person icon") },
                    modifier = Modifier.fillMaxWidth(0.8f),

                    )
                OutlinedTextField(value = idnumber,
                    onValueChange = {idnumber=it},
                    label = { Text("Enter ID number", ) },
                    textStyle = TextStyle(color = Color.Blue),
                    placeholder = {Text("Please ID number",)},
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Person icon") },
                    modifier = Modifier.fillMaxWidth(0.8f),

                    )
                OutlinedTextField(value = nationality,
                    onValueChange = {nationality=it},
                    label = { Text("Enter nationality", ) },
                    textStyle = TextStyle(color = Color.Blue),
                    placeholder = {Text("Please enter nationality",)},
                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = "Location icon") },
                    modifier = Modifier.fillMaxWidth(0.8f),
                )

                OutlinedTextField(value = pollingstation,
                    onValueChange = {pollingstation=it},
                    label = { Text("Enter polling station", ) },
                    textStyle = TextStyle(color = Color.Blue),
                    placeholder = {Text("Please enter polling station",)},
                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = "Location icon") },
                    modifier = Modifier.fillMaxWidth(0.8f),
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
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Person icon") },
                    modifier = Modifier.fillMaxWidth(0.8f),

                    )



                Row (modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween){
                    Button(onClick = {navController.popBackStack()},
                        modifier = Modifier.weight(1f)
                            .height(50.dp).padding(end=8.dp),
                        shape = CircleShape,
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF9E9E9E),
                            contentColor = Color.White
                        ),
                        elevation = androidx.compose.material3.ButtonDefaults.buttonElevation(
                            defaultElevation = 6.dp
                        )
                        ) { Text(text = "Go back", modifier = Modifier.padding(6.dp)) }
                    Button(onClick ={
                        voterViewModel.uploadVoter(imageUri.value,
                            fullname,
                            idnumber,
                            nationality,
                            pollingstation,
                            phonenumber,
                            age,
                            email,
                            context,
                            navController
                        )
                    }, modifier = Modifier.weight(1f)
                        .height(50.dp).padding(end=8.dp),
                        shape = CircleShape,
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2E7D32),
                            contentColor = Color.White
                        ),
                        elevation = androidx.compose.material3.ButtonDefaults.buttonElevation(
                            defaultElevation = 6.dp
                        ) ) {Text(text = "Save", modifier = Modifier.padding(start = 6.dp)) }
                }}
        }

    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AddVoterScreenPreview(){
    AddVoterScreen (rememberNavController())
}
