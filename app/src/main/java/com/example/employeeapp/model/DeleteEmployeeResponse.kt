package com.example.employeeapp.model
import com.google.gson.annotations.SerializedName

data class DeleteEmployeeResponse(
    @SerializedName("message")
    val message: String
)