package com.example.voterapp.ui.theme.screens.voter

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.voterapp.data.VoterViewModel
import com.example.voterapp.models.Voter1

@Composable
fun VoterListScreen(navController: NavController){
    val voterViewModel:VoterViewModel = viewModel()
    val voters = voterViewModel.voters
    val context = LocalContext.current
    val loggedInUserId = voterViewModel.currentVoterId
    val currentUserVoterId = voterViewModel.currentVoterId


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
        voterViewModel.refreshCurrentVoter(context)
    }

    Column (modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = "Registered Voters",
            style = MaterialTheme.typography.titleLarge.copy(color = Color.White),
            modifier = Modifier.padding(top=24.dp, bottom = 16.dp ))
    LazyColumn (modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally){
        items(voters){ voter ->
            VoterCard(voter1 = voter,
                onDelete = {voterId -> voterViewModel.deleteVoter(voterId,context)},
                navController,
                currentUserVoterId = currentUserVoterId
//                canDelete = voter.id == loggedInUserId
            )
        }
        item { Spacer(modifier = Modifier.height(60.dp)) }
    }
}

}
@Composable
fun  VoterCard(voter1: Voter1,
                onDelete:(String) -> Unit,
                navController: NavController,
               currentUserVoterId:String?
//               canDelete:Boolean
){
    var showDialogue by remember { mutableStateOf(false) }
//    val voterViewModel:VoterViewModel = viewModel()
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


    Column (){

    Card (modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 8.dp),
        shape = MaterialTheme.shapes.medium.copy(all = androidx.compose.foundation.shape.CornerSize(16.dp)),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.15f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))) {


        Column(modifier = Modifier
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(0.1f),
                        Color.White.copy(0.05f)
                    )
                )

            )
            .padding(16.dp).fillMaxWidth()) {

            Row (modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment =Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween){


        Row (modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically){
            voter1.imageUrl?.let{imageUrl ->
                AsyncImage(
                    model = imageUrl,
                    contentDescription = "Voter Image",
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f))
                        .padding(2.dp),
                    contentScale = ContentScale.Crop
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = voter1.fullname ?: "No name",
                    style = MaterialTheme.typography.titleMedium.copy(color = Color.White))
                Text(text = "IDNUMBER: ${voter1.idnumber}",
                    style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.8f)) )
                Text(text = "AGE: ${voter1.age}",
                    style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.8f)) )
                Text(text = "POLLINGSTATION: ${voter1.pollingstation}",
                    style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.8f)) )

            }
        }}
        Spacer(modifier = Modifier.height(10.dp))

//        Spacer(modifier = Modifier.height(10.dp))

// ✅ Only show delete button if this voter is the logged-in user
        if (voter1.id != null && voter1.id == currentUserVoterId )  {
            Row(
                horizontalArrangement = Arrangement.End,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),

            ) {
                OutlinedButton (onClick = { showDialogue = true },
                    modifier = Modifier
                        .height(28.dp)
                        .padding(0.dp),
//                        .background(Color.Transparent)
//                        .clip(MaterialTheme.shapes.small)
//                        .border(1.dp, Color.Red, MaterialTheme.shapes.small)
//                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                    shape = MaterialTheme.shapes.extraSmall,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.Red),
                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.Transparent,
                        contentColor = Color.Red
                    )
                    ) {
                    Icon(imageVector = Icons.Default.Delete,
                        contentDescription = "Delete voter",
                        tint = Color.Red,modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "DELETE", color = Color.Red,
                        style = MaterialTheme.typography.labelSmall)
                }
            }
        }}


//        if (canDelete){
//            Row(
//                horizontalArrangement = Arrangement.End,
//                modifier = Modifier.fillMaxWidth().padding(end = 8.dp)) {
//                TextButton(onClick = {showDialogue=true}) {
//                    Text(text = "DELETE", color = Color.Red)
//                }
//            }
//        }

    }

}}
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun VoterListScreenPreview(){
    VoterListScreen (rememberNavController())
}
