package com.example.voterapp.ui.theme.screens.voter

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.rememberNavController
import com.example.voterapp.R





// Simple model
data class Company(
    val name: String,
    val type: String,
    val duration: String,
    val logoRes: Int
)

@Composable
fun CompaniesScreen(navController: NavController) {

    val companies = listOf(
        Company("Ramco Printers Ltd", "Printing", "5 years", R.drawable.comp2),
        Company("CleanCity Services", "Stationery Supply", "5 elections", R.drawable.comp3),
        Company("BrightEnergy Co.", "Containers Supply", "5 y", R.drawable.comp4),
    )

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
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Contracted Companies",
                fontSize = 22.sp,
                color = Color.Black
            )

            // Display cards
            companies.forEach { company ->
                CompanyCard(company)
            }
        }
    }
}

@Composable
fun CompanyCard(company: Company) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(6.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Logo/Image
            Image(
                painter = painterResource(id = company.logoRes),
                contentDescription = "${company.name} logo",
                modifier = Modifier
                    .size(80.dp)
                    .padding(end = 12.dp),
                contentScale = ContentScale.Crop
            )

            // Company Info
            Column(
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = company.name, fontSize = 18.sp, color = Color.Black)
                Text(text = "Type: ${company.type}", fontSize = 14.sp, color = Color.DarkGray)
                Text(text = "Contract: ${company.duration}", fontSize = 14.sp, color = Color.DarkGray)
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CompaniesScreenPreview(){
    CompaniesScreen (rememberNavController())
}
