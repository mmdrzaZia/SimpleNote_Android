package com.example.myapplication.data.remote.dto

data class ChangePasswordRequest(
    val old_password: String,
    val new_password: String
)
