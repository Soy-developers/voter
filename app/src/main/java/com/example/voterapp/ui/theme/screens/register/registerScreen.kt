package com.example.voterapp.ui.theme.screens.register

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.voterapp.R
import com.example.voterapp.data.AuthViewModel
import com.example.voterapp.navigation.ROUTE_LOGIN

@Composable
fun registerScreen (navController: NavController){
    var fullname by remember { mutableStateOf("") }
    var confirmpassword by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var phonenumber by remember { mutableStateOf("") }
    val authViewModel: AuthViewModel = viewModel()
    var email by remember { mutableStateOf("") }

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
        horizontalAlignment = Alignment.CenterHorizontally
    )
    { Text(text = "REGISTER",
        fontSize = 40.sp,
        fontFamily = FontFamily.SansSerif,
        fontStyle = FontStyle.Normal,
        color = Color.White,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
//          .background(Color.LightGray)
            .padding(5.dp))
        Spacer(modifier = Modifier.height(20.dp))
//        Image(painter = painterResource(id = R.drawable.logo),
//            contentDescription = "Image logo",
//            modifier = Modifier.fillMaxWidth().height(80.dp),
//            contentScale = ContentScale.Fit
//        )

        OutlinedTextField(value = fullname,
            onValueChange = {fullname=it},
            label = { Text("Enter Fullname", ) },
            textStyle = TextStyle(color = Color.Blue),
            placeholder = { Text("Please enter Fullname",) },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Person icon") },
            modifier = Modifier.fillMaxWidth(0.8f),

            )
        OutlinedTextField(value = phonenumber,
            onValueChange = {phonenumber=it},
            label = { Text("Enter Phone number", ) },
            textStyle = TextStyle(color = Color.Blue),
            placeholder = { Text("Please enter Phone number",) },
            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = "Person icon") },
            modifier = Modifier.fillMaxWidth(0.8f),

            )

        OutlinedTextField(value = email,
            onValueChange = {email=it},
            label = { Text("Enter email", ) },
            textStyle = TextStyle(color = Color.Blue),
            placeholder = { Text("Please enter email",) },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Person email") },
            modifier = Modifier.fillMaxWidth(0.8f),

            )
        OutlinedTextField(value = password,
            onValueChange = {password=it},
            label = { Text("Enter password",) },
            placeholder = { Text("Please input your password",) },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password icon") },
            textStyle = TextStyle(color = Color.Blue),
            modifier = Modifier.fillMaxWidth(0.8f),
            visualTransformation = PasswordVisualTransformation(),
        )
        OutlinedTextField(value = confirmpassword ,
            onValueChange = {confirmpassword=it},
            label = { Text("Confirm password",) },
            placeholder = { Text("Please confirm password", ) },
            textStyle = TextStyle(color = Color.Blue),
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Confirmation") },
            modifier = Modifier.fillMaxWidth(0.8f),
        )
        Spacer(modifier = Modifier.height(10.dp))
        val context = LocalContext.current
        Button(onClick = {
            authViewModel.signup(fullname = fullname,phonenumber=phonenumber, email= email,password=password,confirmpassword=confirmpassword,navController=navController, context = context)
        }, colors = ButtonDefaults.buttonColors(Color.LightGray),
            modifier = Modifier.fillMaxWidth())
        { Text(text = "REGISTER", color = Color.Blue) }
        Text(text = "If already registered,login here",
            modifier = Modifier.clickable { navController.navigate(ROUTE_LOGIN) },)


    }
}

