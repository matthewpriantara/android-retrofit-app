// ApiService.kt

package com.example.employeeapp.network

import com.example.employeeapp.model.CreateEmployeeRequest
import com.example.employeeapp.model.DeleteEmployeeResponse // We will modify this model
import com.example.employeeapp.model.Employee // We will use this directly
import com.example.employeeapp.model.UpdateEmployeeRequest
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {
    // GET /api/employees
    @GET("api/employees")
    fun getAllEmployees(): Call<List<Employee>>

    // GET /api/employees/{id}
    @GET("api/employees/{id}")
    fun getEmployeeDetail(
        @Path("id") id: Int
    ): Call<Employee>

    // POST /api/employees
    @POST("api/employees")
    fun createEmployee(
        @Body body: CreateEmployeeRequest
    ): Call<Employee>

    // PATCH /api/employees/{id}
    @PATCH("api/employees/{id}")
    fun updateEmployee(
        @Path("id") id: Int,
        @Body body: UpdateEmployeeRequest
    ): Call<Employee>

    // DELETE /api/employees/{id}
    @DELETE("api/employees/{id}")
    fun deleteEmployee(
        @Path("id") id: Int
    ): Call<DeleteEmployeeResponse>
}