package com.example.employeeapp.model

import com.google.gson.annotations.SerializedName

data class Employee(
    @SerializedName("id")
    val id: Int,

    @SerializedName("name")
    val name: String,

    @SerializedName("salary")
    val salary: Int,

    @SerializedName("age")
    val age: Int
)