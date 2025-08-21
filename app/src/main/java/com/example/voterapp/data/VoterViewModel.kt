package com.example.voterapp.data

import android.content.Context
import android.net.Uri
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
    var currentVoter by mutableStateOf<Voter1?>(null) // Optional: full voter object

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
                val imageUrl = imageUri?.let { uploadToCloudinary(context, it) }
                val ref = FirebaseDatabase.getInstance().getReference("Voter1").push()
                val voterData = mapOf(
                    "id" to ref.key,
                    "fullname" to fullname,
                    "idnumber" to idnumber,
                    "nationality" to nationality,
                    "pollingstation" to pollingstation,
                    "phonenumber" to phonenumber,
                    "age" to age,
                    "imageUrl" to imageUrl,
                    "email" to email,
                )
                ref.setValue(voterData).await()
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Voter saved Successfully", Toast.LENGTH_LONG).show()
                    navController.navigate(ROUTE_VIEW_VOTER)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Voter not saved", Toast.LENGTH_LONG).show()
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
        patientId: String,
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
                    "id" to patientId,
                    "fullname" to fullname,
                    "idnumber" to idnumber,
                    "nationality" to nationality,
                    "pollingstation" to pollingstation,
                    "phonenumber" to phonenumber,
                    "age" to age,
                    "imageUrl" to imageUrl,

                    )
                val ref = FirebaseDatabase.getInstance()
                    .getReference("Voter1").child(patientId)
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

//    fun updatePollingStation(newStation:String){
//        pollingStation = newStation
//    }
    fun updatePollingStationForCurrentVoter(
        newStation: String,
        context: Context,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        val voterId = currentVoterId
        if (voterId == null) {
            Toast.makeText(context, "No voter selected", Toast.LENGTH_SHORT).show()
            return
        }

        val ref = FirebaseDatabase.getInstance().getReference("Voter1").child(voterId)

        val updateMap = mapOf("pollingstation" to newStation)

        viewModelScope.launch(Dispatchers.IO) {
            try {
                ref.updateChildren(updateMap).await()
                withContext(Dispatchers.Main) {
                    currentVoter?.pollingstation = newStation // optional
                    pollingStation = newStation // update local state too
                    onSuccess()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onError(e)
                }
            }
        }
    }

    fun refreshCurrentVoter(context: Context) {
        val voterId = currentVoterId ?: return
        val ref = FirebaseDatabase.getInstance().getReference("Voter1").child(voterId)
        ref.get().addOnSuccessListener {
            currentVoter = it.getValue(Voter1::class.java)
        }.addOnFailureListener {
            Toast.makeText(context, "Failed to refresh voter data", Toast.LENGTH_SHORT).show()
        }
    }


}