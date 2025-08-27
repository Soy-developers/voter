package com.example.voterapp.data

import android.content.Context
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.navigation.NavController
import com.example.voterapp.models.Voter1
import com.example.voterapp.models.VoterModel
import com.example.voterapp.navigation.ROUTE_DASHBOARD
import com.example.voterapp.navigation.ROUTE_LOGIN
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class AuthViewModel:ViewModel() {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    fun signup(
        fullname: String,
        phonenumber: String,
        email: String,
        password: String,
        confirmpassword: String,
        navController: NavController,
        context: Context
    ) {
        if (fullname.isBlank() || phonenumber.isBlank() || email.isBlank() || password.isBlank() || confirmpassword.isBlank()) {
            Toast.makeText(context, "Please fill all the fields", Toast.LENGTH_LONG).show()
            return
        }
        if (password != confirmpassword) {
            Toast.makeText(context, "Password does not match", Toast.LENGTH_LONG).show()
            return
        }
        auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val voterId = auth.currentUser?.uid ?: ""
                val voter = VoterModel(
                    fullname = fullname,
                    phonenumber = phonenumber,
                    email = email,
                    voterId = voterId
                )

                saveUserToDatabase(voter, navController, context)
            } else {
                Toast.makeText(
                    context,
                    task.exception?.message ?: "Registration failed",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun saveUserToDatabase(
        voter: VoterModel,
        navController: NavController,
        context: Context
    ) {
        val dbRef = FirebaseDatabase.getInstance().getReference("Voter/${voter.voterId}")
        dbRef.setValue(voter).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                FirebaseDatabase.getInstance().getReference("UserVoterMap")
                    .child(voter.voterId)
                    .setValue(voter.voterId)

                Toast.makeText(context, "User Registered successfully", Toast.LENGTH_LONG).show()
                navController.navigate(ROUTE_LOGIN) {
                    popUpTo(id = 0)
                }

            } else {
                Toast.makeText(context, "User not registered", Toast.LENGTH_LONG).show()
            }
        }
    }

    fun loginWithIdentifier(
        identifier: String,
        password: String,
        navController: NavController,
        context: Context,
        voterViewModel: VoterViewModel
    ) {
        if (identifier.isBlank() || password.isBlank()) {
            Toast.makeText(context, "Email/Phone and password required", Toast.LENGTH_LONG).show()
            return
        }

        // Check if it's an email
        if (android.util.Patterns.EMAIL_ADDRESS.matcher(identifier).matches()) {
            auth.signInWithEmailAndPassword(identifier, password).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@addOnCompleteListener
                    Toast.makeText(context, "Login successful", Toast.LENGTH_LONG).show()

                    // ✅ Lookup voterId from mapping
                    val mapRef = FirebaseDatabase.getInstance().getReference("UserVoterMap").child(uid)
                    mapRef.get().addOnSuccessListener { snapshot ->
                        val voterId = snapshot.getValue(String::class.java)
                        if (voterId != null) {
                            voterViewModel.currentVoterId = voterId
                            voterViewModel.refreshCurrentVoter(context) {
                                navController.navigate(ROUTE_DASHBOARD) {
                                    popUpTo(id = 0)
                                }
                            }
                        } else {
                            Toast.makeText(context, "You are logged in but not registered as a voter", Toast.LENGTH_LONG).show()
                            navController.navigate(ROUTE_DASHBOARD)
                        }
                    }.addOnFailureListener {
                        Toast.makeText(context, "Failed to retrieve voter data", Toast.LENGTH_LONG).show()
                    }

                } else {
                    Toast.makeText(context, "Login failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
        } else {
            // ✅ Login with phone number
            val voterRef = FirebaseDatabase.getInstance().getReference("Voter1")
            voterRef.get().addOnSuccessListener { snapshot ->
                var matchedVoter: Voter1? = null

                for (child in snapshot.children) {
                    val voter = child.getValue(Voter1::class.java)
                    if (voter != null && voter.phonenumber == identifier) {
                        matchedVoter = voter
                        break
                    }
                }

                if (matchedVoter != null && matchedVoter.email != null) {
                    auth.signInWithEmailAndPassword(matchedVoter.email!!, password)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@addOnCompleteListener
                                Toast.makeText(context, "Login successful", Toast.LENGTH_LONG).show()

                                // ✅ Save mapping (in case it wasn't saved before)
                                FirebaseDatabase.getInstance().getReference("UserVoterMap")
                                    .child(uid)
                                    .setValue(matchedVoter.id)

                                voterViewModel.currentVoterId = matchedVoter.id
                                voterViewModel.refreshCurrentVoter(context) {
                                    navController.navigate(ROUTE_DASHBOARD) {
                                        popUpTo(id = 0)
                                    }
                                }
                            } else {
                                Toast.makeText(context, "Login failed ${task.exception?.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                } else {
                    Toast.makeText(context, "No user found with this phone number", Toast.LENGTH_LONG).show()
                }
            }.addOnFailureListener {
                Toast.makeText(context, "Database error: ${it.message}", Toast.LENGTH_LONG).show()
            }
        }
    }





//    fun loginWithIdentifier(
//        identifier: String,
//        password: String,
//        navController: NavController,
//        context: Context,
//        voterViewModel:VoterViewModel
//    ) {
//        if (identifier.isBlank() || (password.isBlank())
//        ) {
//            Toast.makeText(context, "Email and password required", Toast.LENGTH_LONG).show()
//            return
//        }
////            check if its an email
//        if (android.util.Patterns.EMAIL_ADDRESS.matcher(identifier).matches()) {
//            auth.signInWithEmailAndPassword(identifier, password).addOnCompleteListener { task ->
//                if (task.isSuccessful) {
//                    Toast.makeText(context, "Login successful", Toast.LENGTH_LONG).show()
//                    val UserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
//                    val voterRef = FirebaseDatabase.getInstance().getReference("Voter1")
//
//                    voterRef.get().addOnSuccessListener { snapshot ->
//                        for (child in snapshot.children) {
//                            val voter = child.getValue(Voter1::class.java)
//                            if (voter != null && voter.email == identifier) {
//                                // ✅ Set the current voter ID
//                                voterViewModel.currentVoterId = voter.id
//                                // ✅ Refresh the current voter details
//                                voterViewModel.refreshCurrentVoter(context)
//                                break
//                            }
//                        }
//
//                        // ✅ Navigate only after we have voter data
//                        navController.navigate(ROUTE_DASHBOARD) {
//                            popUpTo(id = 0)
//                        }
//
//                    }.addOnFailureListener {
//                        Toast.makeText(context, "Failed to retrieve voter data", Toast.LENGTH_LONG).show()
//                    }

//                    navController.navigate(ROUTE_DASHBOARD) {
//                        popUpTo(id = 0)
//                    }
//                }
//
//            }
//
//        }else{
//            val voterRef = FirebaseDatabase.getInstance().getReference("Voter1")
//
//            voterRef.get().addOnSuccessListener { snapshot ->
//                var matchedVoter: Voter1? = null
//
//                for (child in snapshot.children) {
//                    val voter = child.getValue(Voter1::class.java)
//                    if (voter != null && voter.phonenumber == identifier) {
//                        matchedVoter = voter
//                        break
//                    }
//                }
//
//                if (matchedVoter != null && matchedVoter.email != null) {
//                    auth.signInWithEmailAndPassword(matchedVoter.email!!, password)
//                        .addOnCompleteListener { task ->
//                            if (task.isSuccessful) {
//                                Toast.makeText(context, "Login successful", Toast.LENGTH_LONG).show()
//                                voterViewModel.currentVoterId = matchedVoter.id
//                                voterViewModel.refreshCurrentVoter(context)
//                                navController.navigate(ROUTE_DASHBOARD) {
//                                    popUpTo(id = 0)
//                                }
//                            } else {
//                                Toast.makeText(context, "Login failed ${task.exception?.message}", Toast.LENGTH_LONG).show()
//                            }
//                        }
//                } else {
//                    Toast.makeText(context, "No user found with this phone number", Toast.LENGTH_LONG).show()
//                }
//            }.addOnFailureListener {
//                Toast.makeText(context, "Database error: ${it.message}", Toast.LENGTH_LONG).show()
//            }
//
////            val dbRef = FirebaseDatabase.getInstance().getReference("Voter1")
////            dbRef.get().addOnSuccessListener { dataSnapshot ->
////                var matchedEmail :String? =null
////                for (userSnapshot in dataSnapshot.children){
////                    val userPhone = userSnapshot.child("Phone number").getValue(String::class.java)
////                    val userEmail = userSnapshot.child("Email").getValue(String::class.java)
////                    if (userPhone ==identifier){
////                        matchedEmail = userEmail
////                        break
////                    }
////                }
////                if (matchedEmail != null){
////                    auth.signInWithEmailAndPassword(matchedEmail,password)
////                        .addOnCompleteListener{
////                            task ->
////                            if (task.isSuccessful){
////
////                                Toast.makeText(context,"Login successful",Toast.LENGTH_LONG).show()
////                                voterViewModel.currentVoterId = FirebaseAuth.getInstance().currentUser?.uid
////                                voterViewModel.refreshCurrentVoter(context)
////
////                                navController.navigate(ROUTE_DASHBOARD) {
////                                    popUpTo(id = 0)
////                                }
////                            }else{
////                                Toast.makeText(context,"Login failed ${task.exception?.message}",Toast.LENGTH_LONG).show()
////                            }
////                        }
////                }else{
////                    Toast.makeText(context,"No user found with this phone number",Toast.LENGTH_LONG).show()
////                }
////            }.addOnFailureListener{
////                Toast.makeText(context,"Database error:${it.message}",Toast.LENGTH_LONG).show()
////            }
//        }
//    }
}

