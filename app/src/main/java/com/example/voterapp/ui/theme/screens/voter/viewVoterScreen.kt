package com.example.voterapp.ui.theme.screens.voter

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.voterapp.data.VoterViewModel
import com.example.voterapp.models.Voter1

@Composable
fun VoterListScreen(navController: NavController){
    val voterViewModel:VoterViewModel = viewModel()
    val voters = voterViewModel.voters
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
    LaunchedEffect(Unit) {
        voterViewModel.fetchVoter1(context)
    }

    Column (modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = "Add Voter")
    LazyColumn {
        items(voters){ voter ->
            VoterCard(voter1 = voter,
                onDelete = {voterId -> voterViewModel.deleteVoter(voterId,context)},
                navController
            )
        }
    }
}}
@Composable
fun  VoterCard(voter1: Voter1,
                onDelete:(String) -> Unit,
                navController: NavController
){
    var showDialogue by remember { mutableStateOf(false) }

    if (showDialogue){
        AlertDialog(
            onDismissRequest = {showDialogue = false},
            title = { Text("Confirm Delete") },
            text = { Text(text = "Are you sure you want to delete") },
            confirmButton = {
                TextButton(onClick = {
                    showDialogue = false
                    voter1.id?.let { onDelete(it) }
                }) {
                    Text("Yes", color = Color.Red )
                }
            },
            dismissButton = {
                TextButton(onClick = {showDialogue = false}) {
                    Text("Cancel")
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

    Column (){

    Card (modifier = Modifier.fillMaxWidth().padding(10.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)) {
        Row (modifier = Modifier.padding(8.dp)){
            voter1.imageUrl?.let{imageUrl ->
                AsyncImage(
                    model = imageUrl,
                    contentDescription = "Patient Image",
                    modifier = Modifier.size(64.dp).clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(text = voter1.fullname ?: "No name", style = MaterialTheme.typography.titleMedium)
                Text(text = "IDNUMBER: ${voter1.idnumber}", style = MaterialTheme.typography.bodySmall )
                Text(text = "AGE: ${voter1.age}", style = MaterialTheme.typography.bodySmall )
                Text(text = "POLLINGSTATION: ${voter1.pollingstation}", style = MaterialTheme.typography.bodySmall )

            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.End,
            modifier = Modifier.fillMaxWidth()) {
            TextButton(onClick = { navController.navigate("update_voter/${voter1.id}")
            }) { Text(text = "UPDATE", color = Color.Blue) }
            TextButton(onClick = {showDialogue = true}) { Text(text = "DELETE", color = Color.Red ) }
        }
    }

}}
