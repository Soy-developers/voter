package com.example.voterapp.models

data class VoterModel(
    val fullname: String="",
    val phonenumber: String="",
    val voterId: String="",
    val email: String="",
    val imageUrl: String? = null,
)
