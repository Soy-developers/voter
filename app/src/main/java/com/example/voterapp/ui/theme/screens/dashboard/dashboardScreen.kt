package com.example.voterapp.ui.theme.screens.dashboard

import com.example.voterapp.navigation.ROUTE_ADD_VOTER
import com.example.voterapp.navigation.ROUTE_VIEW_VOTER

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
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
import com.example.voterapp.data.VoterViewModel
import com.example.voterapp.navigation.ROUTE_COMPANIES
//import com.example.voterapp.navigation.ROUTE_ADDPATIENT
import com.example.voterapp.navigation.ROUTE_LOGIN
import com.example.voterapp.navigation.ROUTE_SERVICES

//import com.example.voterapp.navigation.ROUTE_VIEW_PATIENT

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController) {
    val selectedItem = remember { mutableStateOf(1) }
    val voterViewModel : VoterViewModel = viewModel()
//    val isLoggedIn by rememberUpdatedState(patientViewModel.isLoggedIn)
    var showLogoutDialog by remember { mutableStateOf(false) }
    val context  = LocalContext.current

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Confirm Logout") },
            text = { Text("Are you sure you want to log out?") },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
//                    voterViewModel.logout(navController)
                }) {
                    Text("Yes")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                }) {
                    Text("No")
                }
            }
        )
    }


    Scaffold (bottomBar = {
        NavigationBar (modifier = Modifier
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xAA66BB6A),
                        Color(0xFF2E7D32)
                    )
                )
            ),
            containerColor = Color.Transparent,
            tonalElevation = 0.dp){
            NavigationBarItem(
                selected = selectedItem.value == 0,
                onClick = {},
                icon = { Icon(Icons.Filled.Share, contentDescription = "Share", tint = Color.White) },
                label = { Text(text = "Share", color = Color.White) },
                alwaysShowLabel = true
            )
            NavigationBarItem(
                selected = selectedItem.value == 1,
                onClick = {selectedItem.value = 1
                    val intent = Intent(Intent.ACTION_DIAL).apply {
                        data = Uri.parse("tel:0745474547")
                    }
                    context.startActivity(intent)
                },
                icon = { Icon(Icons.Filled.Phone, contentDescription = "Phone", tint = Color.White) },
                label = { Text(text = "Phone", color = Color.White) },
                alwaysShowLabel = true
            )
            NavigationBarItem(
                selected = selectedItem.value == 2,
                onClick = {selectedItem.value = 2
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:info@emobilis.edu")
                        putExtra(Intent.EXTRA_SUBJECT,"Inquiry")
                        putExtra(Intent.EXTRA_TEXT,"How do l open a bank account?")
                    }
                    context.startActivity(intent)
                },
                icon = { Icon(Icons.Filled.Email, contentDescription = "Email", tint = Color.White) },
                label = { Text(text = "Email", color = Color.White) },
                alwaysShowLabel = true
            )

        }
    })
    { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF2E7D32), // Dark Green
                            Color(0xFF66BB6A), // Medium Green
                            Color(0xFFC8E6C9)  // Light Green
                        )
                    )
                )
        )

        Column (modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally){
            TopAppBar(title = { Text(text = "Voters Dashboard", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = {}) {
                        Icon(Icons.Filled.Menu, contentDescription = "Menu", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = {}) {
                        Icon(Icons.Filled.Search, contentDescription = "Search", tint = Color.White)
                    }
                    IconButton(onClick = {}) {
                        Icon(Icons.Filled.Person, contentDescription = "Person", tint = Color.White)
                    }
                    IconButton(onClick = {
                        showLogoutDialog = true
//                        if (!isLoggedIn){
//                        navController.navigate(ROUTE_LOGIN) {
//                            popUpTo(0) { inclusive = true }
//                        }}

                    }) {
                        Icon(Icons.Filled.AccountCircle, contentDescription = "Log out", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
            Column (modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally){
                Spacer(modifier = Modifier.height(50.dp))


                Text(text = "KURA YAKO",
                    fontSize = 30.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontStyle = FontStyle.Normal,
                    color = Color.Black,
                    textAlign = TextAlign.Center,
                    modifier = Modifier,)

                Spacer(modifier = Modifier.height(90.dp))
            Column (modifier = Modifier.fillMaxWidth()) {
                Row (modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)) {

                    Card(
                        modifier = Modifier
                            .padding(5.dp)
                            .weight(1f)
                            .height(130.dp)
                            .clickable {
                                navController.navigate(
                                    ROUTE_ADD_VOTER
                                )
                            },
                        shape = RoundedCornerShape(10.dp),
                        elevation = CardDefaults.cardElevation(10.dp),
                        colors = CardDefaults.cardColors(Color(0xFFA5D6A7)) // Soft green


                    ) {

                            Column (modifier = Modifier
                                .padding(5.dp),

                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ){
                                Box(
                                    modifier = Modifier
                                        .height(100.dp),
                                    contentAlignment = Alignment.Center,


                                    ){ Image(painter = painterResource(id = com.example.voterapp.R.drawable.vote),
                                    contentDescription = "Background image",
                                    contentScale = ContentScale.FillBounds,
                                        modifier = Modifier.clip(RoundedCornerShape(10.dp))

                                )}
                                Text(
                                    text = "Register Voter",
                                    fontSize = 18.sp,
                                    fontFamily = FontFamily.SansSerif,
                                    fontStyle = FontStyle.Normal,
                                    color = Color.Black,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier,

                                    )
                            }


                    }
                    Spacer(modifier = Modifier.width(5.dp))
                    Card(
                        modifier = Modifier
                            .padding(5.dp)
                            .weight(1f)
                            .height(130.dp)
                            .clickable {
                                navController.navigate(
                                    ROUTE_VIEW_VOTER
                                )
                            },
                        shape = RoundedCornerShape(10.dp),
                        elevation = CardDefaults.cardElevation(10.dp),
                        colors = CardDefaults.cardColors(Color(0xFFA5D6A7)) // Soft green


                    ) {

                            Column(horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .padding(5.dp),) {
                                Box(
                                    modifier = Modifier
                                        .height(100.dp),
                                    contentAlignment = Alignment.Center
                                ){
                                    Image(painter = painterResource(id = com.example.voterapp.R.drawable.viewvoter),
                                        contentDescription = "Background image",
                                        contentScale = ContentScale.FillBounds,
                                        modifier = Modifier.clip(RoundedCornerShape(10.dp))

                                    )
                                }
                                Text(
                                    text = "View Voter",
                                    fontSize = 18.sp,
                                    fontFamily = FontFamily.SansSerif,
                                    fontStyle = FontStyle.Normal,
                                    color = Color.Black,
                                    textAlign = TextAlign.Center,
                                )


                        }
                    }}
                Spacer(modifier = Modifier.height(30.dp))

                Row (modifier = Modifier
                    .wrapContentWidth()
                    .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Card(
                        modifier = Modifier
                            .padding(10.dp)
                            .weight(1f)
                            .height(130.dp)
                            .clickable {
                                navController.navigate(
                                    ROUTE_SERVICES
                                )
                            },
                        shape = RoundedCornerShape(10.dp),
                        elevation = CardDefaults.cardElevation(10.dp),
                        colors = CardDefaults.cardColors(Color(0xFFA5D6A7)) // Soft green


                    ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .padding(5.dp),) {
                                Box(
                                    modifier = Modifier
                                        .height(100.dp),
                                    contentAlignment = Alignment.Center,

                                    ){ Image(painter = painterResource(id = com.example.voterapp.R.drawable.services),
                                    contentDescription = "Background image",
                                    contentScale = ContentScale.FillBounds,
                                    modifier = Modifier.clip(RoundedCornerShape(10.dp))

                                )}
                                Text(
                                    text = "Services",
                                    fontSize = 18.sp,
                                    fontFamily = FontFamily.SansSerif,
                                    fontStyle = FontStyle.Normal,
                                    color = Color.Black,
                                    textAlign = TextAlign.Center,
                                )
                            }

                        }

                    Card(
                        modifier = Modifier
                            .padding(10.dp)
                            .weight(1f)
                            .height(130.dp)
                            .clickable {
                                navController.navigate(
                                    ROUTE_COMPANIES
                                )
                            },
                        shape = RoundedCornerShape(10.dp),
                        elevation = CardDefaults.cardElevation(10.dp),
                        colors = CardDefaults.cardColors(Color(0xFFA5D6A7)) // Soft green


                    ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .padding(5.dp),) {
                                Box(
                                    modifier = Modifier
                                        .height(100.dp),
                                    contentAlignment = Alignment.Center,

                                    ){ Image(painter = painterResource(id = com.example.voterapp.R.drawable.companies),
                                    contentDescription = "Background image",
                                    contentScale = ContentScale.FillBounds,
                                    modifier = Modifier.clip(RoundedCornerShape(10.dp))

                                )}
                                Text(
                                    text = "Companies",
                                    fontSize = 18.sp,
                                    fontFamily = FontFamily.SansSerif,
                                    fontStyle = FontStyle.Normal,
                                    color = Color.Black,
                                    textAlign = TextAlign.Center,
                                )
                            }

                        }
                }
                    }
                }


                }


            }
        }



@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DashboardScreenPreview(){
    DashboardScreen(rememberNavController())
}