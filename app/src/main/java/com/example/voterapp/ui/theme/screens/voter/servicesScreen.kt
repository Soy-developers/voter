package com.example.voterapp.ui.theme.screens.voter

import android.widget.Toast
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.voterapp.R
import com.example.voterapp.data.VoterViewModel

@Composable
fun ServicesScreen(navController: NavController){
    val voterViewModel : VoterViewModel = viewModel()
    val context = LocalContext.current
    var showDialog by remember { mutableStateOf(false) }
    var isLoadingVoter by remember { mutableStateOf(false) }

    val currentPollingStation = voterViewModel.pollingStation
    val voter = voterViewModel.currentVoter.value
//    val voter by voterViewModel.currentVoter
//    val voterState = voterViewModel.currentVoter.value
//    val voter = voterState.value



//    var newPollingStation by remember { mutableStateOf(voter?.pollingstation?:"")}

    var newPollingStation by remember { mutableStateOf("") }

    LaunchedEffect(showDialog, voter) {
//        if (showDialog){
//        isLoadingVoter = true
//        voterViewModel.refreshCurrentVoter(
//            context = context,
//            onComplete = {
//                isLoadingVoter = false
//                voterViewModel.currentVoter.value?.pollingstation?.let {
//                    newPollingStation=it
//                }
////                showDialog = true
//
//            }
//        )
////        if (showDialog && voter != null) {
////            newPollingStation = voter.pollingstation ?: ""
////        }
//    }
    }



//    LaunchedEffect(Unit) {
//        voterViewModel.refreshCurrentVoter(context)
//    }
//    if (voter == null){
//        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center){
//            Column (horizontalAlignment = Alignment.CenterHorizontally,
//            ){
//               CircularProgressIndicator()
//                Spacer(modifier = Modifier.height(8.dp))
//                Text("Loading voter data")
//            }
//        }
//        return
//    }

    if (isLoadingVoter) {
        AlertDialog(
            onDismissRequest = {  },
            confirmButton = {},
            title = { Text("Loading") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Fetching voter info...")
                }
            }
        )
    }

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
        Card(shape = CircleShape,
            modifier = Modifier.padding(10.dp).size(200.dp)) {
            Image(painter = painterResource(id = R.drawable.chat),
                contentDescription = "Image logo",
                modifier = Modifier.fillMaxSize()
                    .height(0.dp)
                    .size(100.dp)
                    .shadow(50.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop,

            )}
        Spacer(modifier = Modifier.height(90.dp))
        Button(onClick ={

                    isLoadingVoter = true
                    voterViewModel.refreshCurrentVoter(
                        context = context,
                        onComplete = {
                            isLoadingVoter = false
                            showDialog = true
                        }
                    )



//            if (showDialog && voter != null) {
//                newPollingStation = voter.pollingstation ?: ""
//            }

//            if (voter != null){
//                place here every thing and the else at the very end
//                newPollingStation = voter.pollingstation ?: ""
//                showDialog = true

//            }else {
//                Toast.makeText(context, "Voter data not available", Toast.LENGTH_LONG).show()


//            }

//            Toast.makeText(context,"Enter new polling station",Toast.LENGTH_LONG).show()
//            showDialog = true
        }, modifier = Modifier.fillMaxWidth()
            .height(60.dp),
            shape = RoundedCornerShape(15.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFA5D6A7), // Soft green
                contentColor = Color.Black
            )
            ,
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)

        ) {
            Text(text = "Change polling station",
                fontSize = 30.sp,
                fontFamily = FontFamily.SansSerif,
                fontStyle = FontStyle.Normal,
                color = Color.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
                )
        }
        if(showDialog){
            AlertDialog(
                onDismissRequest = { showDialog=false},
                confirmButton = {
                    Button(onClick = {
                        voterViewModel.updatePollingStationForCurrentVoter(
                            newStation = newPollingStation,
                            context = context,
                            onSuccess = {
                                showDialog = false
                                Toast.makeText(context, "Polling Station updated", Toast.LENGTH_LONG).show()
                            },
                            onError = {
                                Toast.makeText(context, "Failed to update: ${it.message}", Toast.LENGTH_LONG).show()
                            }
                        )
                    },
                        enabled = newPollingStation.isNotBlank() && newPollingStation != currentPollingStation
                        ) {
                        Text("Save")
                    }
                },
                dismissButton = {
                    Button(onClick = {showDialog=false}) {
                        Text("Cancel")
                    }
                },
                title = {(Text("Change Polling Station"))},
                text ={
                    Column {
                        Text(text = "Current: $currentPollingStation")
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = newPollingStation,
                            onValueChange = {newPollingStation=it},
                            label = { Text("New Polling Station") },
                            singleLine = true
                        )
                    }
                },
                shape = RoundedCornerShape(16.dp)
            )
        }
        Spacer(modifier = Modifier.height(30.dp))
        Button(onClick ={
                isLoadingVoter = true
            Toast.makeText(context, "Voter ID: ${voterViewModel.currentVoterId}", Toast.LENGTH_SHORT).show()

            voterViewModel.refreshCurrentVoter(
                    context = context,
                    onComplete = {
                        isLoadingVoter = false
                        val currentVoter = voterViewModel.currentVoter.value
                        if (currentVoter != null) {
                            Toast.makeText(context, "You are a registered voter", Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(context, "You are not a registered voter", Toast.LENGTH_LONG).show()
                        }
                    }
                )


        },modifier = Modifier.fillMaxWidth()
            .height(60.dp),
            shape = RoundedCornerShape(15.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFA5D6A7), // Soft green
                contentColor = Color.Black
            )
            ,
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)

        )   {
            Text(text = "Verify voter status",
                fontSize = 30.sp,
                fontFamily = FontFamily.SansSerif,
                fontStyle = FontStyle.Normal,
                color = Color.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()

                )
        }
//        Spacer(modifier = Modifier.height(30.dp))
//        Button(onClick ={},modifier = Modifier.fillMaxWidth()
//            .height(60.dp),
//            shape = RoundedCornerShape(15.dp),
//            colors = ButtonDefaults.buttonColors(
//                containerColor = Color(0xFFA5D6A7), // Soft green
//                contentColor = Color.Black
//            )
//            ,
//            elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
//
//        )   {
//            Text(text = "Change polling station",
//                fontSize = 30.sp,
//                fontFamily = FontFamily.SansSerif,
//                fontStyle = FontStyle.Normal,
//                color = Color.Black,
//                textAlign = TextAlign.Center,
//                modifier = Modifier.fillMaxWidth()
//                )
//        }

    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ServicesScreenPreview(){
    ServicesScreen (rememberNavController())
}
