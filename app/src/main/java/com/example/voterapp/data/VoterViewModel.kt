package com.example.voterapp.data

import android.content.Context
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.example.voterapp.models.Voter1
import com.example.voterapp.navigation.ROUTE_VIEW_VOTER
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import java.io.InputStream

class VoterViewModel: ViewModel () {
    val cloudinaryUrl = "https://api.cloudinary.com/v1_1/dg7gqtqhm/image/upload"
    val uploadPreset = "voterapp_images"
    var pollingStation by mutableStateOf("")
    var currentVoterId by mutableStateOf<String?>(null) // ID of selected voter
//    var currentVoter by mutableStateOf<Voter1?>(null) // Optional: full voter object
private val _currentVoter = mutableStateOf<Voter1?>(null)
    val currentVoter: androidx.compose.runtime.State<Voter1?> = _currentVoter
    // Logged in Firebase user UID (not voterId)
    val loggedInUserId: String? = FirebaseAuth.getInstance().currentUser?.uid


    //    fun uploadVoter(
//        imageUri: Uri?,
//        fullname: String,
//        idnumber: String,
//        nationality: String,
//        pollingstation: String,
//        phonenumber: String,
//        age: String,
//        email: String,
//        context: Context,
//        navController: NavController
//    ) {
//
//        viewModelScope.launch(Dispatchers.IO) {
//            try {
//                val uid = FirebaseAuth.getInstance().currentUser?.uid
//                if (uid==null){
//                    withContext(Dispatchers.Main)
//                    {Toast.makeText(context,"You must be logged in to register as a voter",Toast.LENGTH_LONG).show()}
//                    return@launch
//                }
//                val imageUrl = imageUri?.let { uploadToCloudinary(context, it) }
//                val ref = FirebaseDatabase.getInstance().getReference("Voter1").push()
//                val voterId = ref.key ?: return@launch  // safely get key
////                val voterId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
//                val voter = Voter1(
//                    id = voterId,
//                    fullname = fullname,
//                    idnumber = idnumber,
//                    nationality = nationality,
//                    pollingstation = pollingstation,
//                    phonenumber = phonenumber,
//                    age = age,
//                    imageUrl = imageUrl,
//                    email = email
//                )
//                ref.setValue(voter).await()
//
////                val voterData = mapOf(
////                    "id" to ref.key,
////                    "fullname" to fullname,
////                    "idnumber" to idnumber,
////                    "nationality" to nationality,
////                    "pollingstation" to pollingstation,
////                    "phonenumber" to phonenumber,
////                    "age" to age,
////                    "imageUrl" to imageUrl,
////                    "email" to email,
////                )
////                ref.setValue(voterData).await()
//                withContext(Dispatchers.Main) {
//                    Toast.makeText(context, "Voter saved Successfully", Toast.LENGTH_LONG).show()
//                    navController.navigate(ROUTE_VIEW_VOTER)
//                }
//                // After saving voter in Voter1
//                FirebaseDatabase.getInstance()
//                    .getReference("UserVoterMap")
//                    .child(uid)       // FirebaseAuth user ID
//                    .setValue(voterId)
//                    .await()
//
//
//            } catch (e: Exception) {
//                withContext(Dispatchers.Main) {
//                    Toast.makeText(context, "Voter not saved", Toast.LENGTH_LONG).show()
//                }
//            }
//        }
//    }
fun uploadVoter(
    imageUri: Uri?,
    fullname: String,
    idnumber: String,
    nationality: String,
    pollingstation: String,
    phonenumber: String,
    age: String,
    email: String,
    context: Context,
    navController: NavController
) {
    viewModelScope.launch(Dispatchers.IO) {
        try {
            val uid = FirebaseAuth.getInstance().currentUser?.uid
            if (uid == null) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "You must be logged in to register as a voter", Toast.LENGTH_LONG).show()
                }
                return@launch
            }

            val imageUrl = imageUri?.let { uploadToCloudinary(context, it) }

            val ref = FirebaseDatabase.getInstance().getReference("Voter1").push()
            val voterId = ref.key ?: return@launch

            val voter = Voter1(
                id = voterId,
                fullname = fullname,
                idnumber = idnumber,
                nationality = nationality,
                pollingstation = pollingstation,
                phonenumber = phonenumber,
                age = age,
                imageUrl = imageUrl,
                email = email
            )

            ref.setValue(voter).await()

            // Save mapping UID -> voterId
            FirebaseDatabase.getInstance()
                .getReference("UserVoterMap")
                .child(uid)
                .setValue(voterId)
                .await()

            // ✅ Update ViewModel state immediately
            withContext(Dispatchers.Main) {
                currentVoterId = voterId
                _currentVoter.value = voter
                pollingStation = voter.pollingstation ?: ""
                Toast.makeText(context, "Voter saved Successfully", Toast.LENGTH_LONG).show()
                navController.navigate(ROUTE_VIEW_VOTER)
            }

        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Voter not saved: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}





private  fun uploadToCloudinary(context: Context, uri: Uri): String {
    val contentResolver = context.contentResolver
    val inputStream: InputStream? = contentResolver.openInputStream(uri)
    val fileBytes = inputStream?.readBytes() ?: throw Exception("Image read failed")
    val requestBody = MultipartBody.Builder().setType(MultipartBody.FORM)
        .addFormDataPart(
            "file", "image.jpg",
            RequestBody.create("image/*".toMediaTypeOrNull(), fileBytes)
        )
        .addFormDataPart("upload_preset", uploadPreset).build()
    val request = Request.Builder().url(cloudinaryUrl).post(requestBody).build()
    val response = OkHttpClient().newCall(request).execute()
    if (!response.isSuccessful) throw Exception("Upload failed")
    val responseBody = response.body?.string()
    val secureUrl = Regex("\"secure_url\":\"(.*?)\"")
        .find(responseBody ?: "")?.groupValues?.get(1)
    return secureUrl ?: throw Exception("Failed to get image URL")


}

    private val _patients = mutableStateListOf<Voter1>()
    val voters: List<Voter1> = _patients
    fun fetchVoter1(context: Context) {
        val ref = FirebaseDatabase.getInstance().getReference("Voter1")
        ref.get().addOnSuccessListener { snapshot ->
            _patients.clear()
            for (child in snapshot.children) {
                val patient = child.getValue(Voter1::class.java)
                patient?.let { _patients.add(it) }
            }
        }.addOnFailureListener {
            Toast.makeText(context, "Failed to add voter", Toast.LENGTH_LONG).show()
        }

    }

    fun deleteVoter(patientId: String, context: Context) {
        val ref = FirebaseDatabase.getInstance()
            .getReference("Voter1").child(patientId)
        ref.removeValue().addOnSuccessListener {
            _patients.removeAll { it.id == patientId }
        }.addOnFailureListener {
            Toast.makeText(context, "Voter not deleted", Toast.LENGTH_LONG).show()
        }
    }

    fun updateVoter(
        voterId: String,
        imageUri: Uri?,
        fullname: String,
        idnumber: String,
        nationality: String,
        pollingstation: String,
        phonenumber: String,
        age: String,
        context: Context,
        navController: NavController
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val imageUrl = imageUri?.let { uploadToCloudinary(context, it) }
                val updatePatient = mapOf(
                    "id" to voterId,
                    "fullname" to fullname,
                    "idnumber" to idnumber,
                    "nationality" to nationality,
                    "pollingstation" to pollingstation,
                    "phonenumber" to phonenumber,
                    "age" to age,
                    "imageUrl" to imageUrl,

                    )
                val ref = FirebaseDatabase.getInstance()
                    .getReference("Voter1").child(voterId)
                ref.setValue(updatePatient).await()
                fetchVoter1(context)
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Voter updated successfully", Toast.LENGTH_LONG)
                        .show()
                    navController.navigate(ROUTE_VIEW_VOTER)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Update failed", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

//
fun updatePollingStationForCurrentVoter(
    newStation: String,
    context: Context,
    onSuccess: () -> Unit = {},
    onError: (Exception) -> Unit = {}
) {
    val voterId = currentVoterId
    if (voterId.isNullOrEmpty()) {
        Toast.makeText(context, "No voter identified", Toast.LENGTH_SHORT).show()
        onError(Exception("No voter identified"))
        return
    }

    val ref = FirebaseDatabase.getInstance().getReference("Voter1").child(voterId)

    viewModelScope.launch(Dispatchers.IO) {
        try {
            // ✅ Update Firebase
            ref.child("pollingstation").setValue(newStation).await()

            // ✅ Refresh voter after successful update
            withContext(Dispatchers.Main) {
                refreshCurrentVoter(
                    context = context,
                    onComplete = {
                        Toast.makeText(context, "Polling station updated", Toast.LENGTH_SHORT).show()
                        onSuccess()
                    }
                )
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Failed to update polling station", Toast.LENGTH_SHORT).show()
                onError(e)
            }
        }
    }
}




//    fun updatePollingStationForCurrentVoter(
//        newStation: String,
//        context: Context,
//        onSuccess: () -> Unit,
//        onError: (Exception) -> Unit
//    ) {
//        val voterId = currentVoterId
//        if (voterId == null) {
//            Toast.makeText(context, "No voter selected", Toast.LENGTH_SHORT).show()
//            return
//        }
//
//        val ref = FirebaseDatabase.getInstance().getReference("Voter1").child(voterId)
//
//        val updateMap = mapOf("pollingstation" to newStation)
//
//        viewModelScope.launch(Dispatchers.IO) {
//            try {
//                ref.updateChildren(updateMap).await()
//                withContext(Dispatchers.Main) {
////                    currentVoter?.pollingstation = newStation // optional
//                    pollingStation = newStation // update local state too
//                    onSuccess()
//                }
//            } catch (e: Exception) {
//                withContext(Dispatchers.Main) {
//                    onError(e)
//                }
//            }
//        }
//    }



//    fun refreshCurrentVoter(context: Context) {
//        val voterId = currentVoterId ?: return
//        val ref = FirebaseDatabase.getInstance().getReference("Voter1").child(voterId)
//
//        viewModelScope.launch(Dispatchers.IO) {
//            try {
//                val snapshot = ref.get().await()
//                val voter = snapshot.getValue(Voter1::class.java)
//
//                withContext(Dispatchers.Main) {
//                    _currentVoter.value = voter
//                }
//            } catch (e: Exception) {
//                withContext(Dispatchers.Main) {
//                    Toast.makeText(context, "Failed to load voter data", Toast.LENGTH_SHORT).show()
//                }
//            }
//        }
//    }
//fun refreshCurrentVoter(
//    context: Context,
//    onComplete: () -> Unit = {}
//) {
//    val voterId = currentVoterId ?: run {
//        Log.d("VoterViewModel", "refreshCurrentVoter: No currentVoterId set")
//        Toast.makeText(context, "No voter ID set", Toast.LENGTH_SHORT).show()
//        onComplete()
//        return
//    }
//
//    val ref = FirebaseDatabase.getInstance().getReference("Voter1").child(voterId)
//
//    Log.d("VoterViewModel", "Fetching voter with ID: $voterId")
//
//    viewModelScope.launch(Dispatchers.IO) {
//        try {
//            val snapshot = ref.get().await()
//            val voter = snapshot.getValue(Voter1::class.java)
//
//            withContext(Dispatchers.Main) {
//                if (voter != null) {
//                    Log.d("VoterViewModel", "Voter fetched: ${voter.fullname}")
//                    _currentVoter.value = voter
//                    pollingStation = voter.pollingstation ?: ""
//                } else {
//                    Log.d("VoterViewModel", "Voter not found in DB")
//                    Toast.makeText(context, "Voter not found", Toast.LENGTH_SHORT).show()
//                }
//                onComplete()
//            }
//        } catch (e: Exception) {
//            Log.e("VoterViewModel", "Error fetching voter: ${e.message}")
//            withContext(Dispatchers.Main) {
//                Toast.makeText(context, "Failed to load voter data", Toast.LENGTH_SHORT).show()
//                onComplete()
//            }
//        }
//    }
//}

    fun refreshCurrentVoter(
        context: Context,
        onComplete: () -> Unit = {}
    ) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid

        if (currentVoterId == null && uid != null) {
            // ✅ Try to fetch from UserVoterMap
            FirebaseDatabase.getInstance().getReference("UserVoterMap").child(uid)
                .get()
                .addOnSuccessListener { snapshot ->
                    val mappedId = snapshot.getValue(String::class.java)
                    if (!mappedId.isNullOrEmpty()) {
                        currentVoterId = mappedId
                        fetchAndSetVoter(context, mappedId, onComplete)
                    } else {
                        Toast.makeText(context, "No voter mapping found", Toast.LENGTH_SHORT).show()
                        onComplete()
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(context, "Failed to load voter mapping", Toast.LENGTH_SHORT).show()
                    onComplete()
                }
        } else {
            val voterId = currentVoterId ?: return
            fetchAndSetVoter(context, voterId, onComplete)
        }
    }

    // 🔹 Small helper to avoid duplication
    private fun fetchAndSetVoter(context: Context, voterId: String, onComplete: () -> Unit) {
        val ref = FirebaseDatabase.getInstance().getReference("Voter1").child(voterId)
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val snapshot = ref.get().await()
                val voter = snapshot.getValue(Voter1::class.java)
                withContext(Dispatchers.Main) {
                    _currentVoter.value = voter
                    pollingStation = voter?.pollingstation ?: ""
                    onComplete()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Failed to load voter data", Toast.LENGTH_SHORT).show()
                    onComplete()
                }
            }
        }
    }

    fun isCurrentUserVoter(voterId: String): Boolean {
        return voterId == currentVoterId
    }




//fun refreshCurrentVoter(
//    context: Context,
//    onComplete: () -> Unit = {}
//) {
//    val voterId = currentVoterId ?: run {
//        Log.e("VoterApp", "No currentVoterId set")
//        onComplete()
//        return
//    }
//
//    Log.d("VoterApp", "Refreshing voter with ID: $voterId")
//
//    val ref = FirebaseDatabase.getInstance().getReference("Voter1").child(voterId)
//
//    viewModelScope.launch(Dispatchers.IO) {
//        try {
//            val snapshot = ref.get().await()
//            Log.d("VoterApp", "Snapshot exists: ${snapshot.exists()} - ${snapshot.value}")
//
//            val voter = snapshot.getValue(Voter1::class.java)
//
//            if (voter == null) {
//                Log.e("VoterApp", "Parsed voter is null")
//            }
//
//            withContext(Dispatchers.Main) {
//                _currentVoter.value = voter
//                onComplete()
//            }
//        } catch (e: Exception) {
//            Log.e("VoterApp", "Error fetching voter", e)
//            withContext(Dispatchers.Main) {
//                Toast.makeText(context, "Failed to load voter data", Toast.LENGTH_SHORT).show()
//                onComplete()
//            }
//        }
//    }
//}






//    fun refreshCurrentVoter(
//        context: Context,
//        onComplete: () -> Unit = {}  // ✅ optional callback with default
//    ) {
//        val voterId = currentVoterId ?: run {
//            onComplete()  // ✅ if no ID, call onComplete anyway
//            return
//        }
//
//        val ref = FirebaseDatabase.getInstance().getReference("Voter1").child(voterId)
//
//        viewModelScope.launch(Dispatchers.IO) {
//            try {
//                val snapshot = ref.get().await()
//                val voter = snapshot.getValue(Voter1::class.java)
//
//                withContext(Dispatchers.Main) {
//                    _currentVoter.value = voter
//                    onComplete()  // ✅ success - call callback
//                }
//            } catch (e: Exception) {
//                withContext(Dispatchers.Main) {
//                    Toast.makeText(context, "Failed to load voter data", Toast.LENGTH_SHORT).show()
//                    onComplete()  // ✅ still call even on failure
//                }
//            }
//        }
//    }


//    fun refreshCurrentVoter(context: Context) {
//        val voterId = currentVoterId ?: return
//        val ref = FirebaseDatabase.getInstance().getReference("Voter1").child(voterId)
//        ref.get().addOnSuccessListener {
//            currentVoter = it.getValue(Voter1::class.java)
//        }.addOnFailureListener {
//            Toast.makeText(context, "Failed to refresh voter data", Toast.LENGTH_SHORT).show()
//        }
//    }


}