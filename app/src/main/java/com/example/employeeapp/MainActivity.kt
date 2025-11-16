package com.example.employeeapp

import android.content.Intent
import android.os.Bundle
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.employeeapp.databinding.ActivityMainBinding
import com.example.employeeapp.databinding.DialogCreateEmployeeBinding
import com.example.employeeapp.model.CreateEmployeeRequest
// 👇 These imports are no longer needed
// import com.example.employeeapp.model.DetailEmployeeResponse
// import com.example.employeeapp.model.EmployeeResponse
import com.example.employeeapp.model.Employee // Import this
import com.example.employeeapp.network.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val client = ApiClient.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        with(binding) {
            btnCreate.setOnClickListener {
                showCreateDialog()
            }
        }

        loadEmployees()
    }

    override fun onResume() {
        super.onResume()
        loadEmployees()
    }

    private fun loadEmployees() {
        val response = client.getAllEmployees()

        response.enqueue(object : Callback<List<Employee>> {
            override fun onResponse(
                call: Call<List<Employee>>,
                response: Response<List<Employee>>
            ) {
                if (!response.isSuccessful) {
                    Toast.makeText(
                        this@MainActivity, "HTTP ${response.code()}", Toast.LENGTH_SHORT
                    ).show()
                    return
                }

                val employees = response.body().orEmpty()

                if (employees.isEmpty()) {
                    Toast.makeText(
                        this@MainActivity,
                        "Data kosong",
                        Toast.LENGTH_SHORT
                    ).show()
                    binding.lvEmployee.adapter = ArrayAdapter<String>(
                        this@MainActivity,
                        android.R.layout.simple_list_item_1,
                        emptyList()
                    )
                    return
                }

                val names = employees.map { it.name }
                val listAdapter = ArrayAdapter(
                    this@MainActivity,
                    android.R.layout.simple_list_item_1,
                    names
                )
                binding.lvEmployee.adapter = listAdapter
                binding.lvEmployee.onItemClickListener =
                    AdapterView.OnItemClickListener { _, _, position, _ ->
                        val id = employees[position].id
                        val intent = Intent(this@MainActivity, DetailEmployeeActivity::class.java)
                        intent.putExtra("EXTRA_ID", id)
                        startActivity(intent)
                    }
            }

            override fun onFailure(call: Call<List<Employee>>, t: Throwable) { // Changed
                Toast.makeText(
                    this@MainActivity,
                    "Error: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun showCreateDialog() {
        val dialogBinding = DialogCreateEmployeeBinding.inflate(layoutInflater)

        val builder = AlertDialog.Builder(this)
        builder.setTitle("Create Employee")
        builder.setView(dialogBinding.root)
        builder.setPositiveButton("Create") { dialog, _ ->
            val name = dialogBinding.etName.text.toString().trim()
            val salary = dialogBinding.etSalary.text.toString().toIntOrNull()
            val age = dialogBinding.etAge.text.toString().toIntOrNull()

            if (name.isEmpty() || salary == null || age == null) {
                Toast.makeText(
                    this@MainActivity,
                    "Isi semua data",
                    Toast.LENGTH_SHORT
                ).show()
                return@setPositiveButton
            }

            createEmployee(name, salary, age) {
                dialog.dismiss()
            }
        }

        builder.setNegativeButton("Cancel", null)
        builder.show()
    }


    private fun createEmployee(name: String, salary: Int, age: Int, onSuccess: () -> Unit) {
        val body = CreateEmployeeRequest(name, salary, age)

        client.createEmployee(body).enqueue(object : Callback<Employee> {
            override fun onResponse(
                c: Call<Employee>,
                r: Response<Employee>
            ) {
                if (!r.isSuccessful) {
                    Toast.makeText(
                        this@MainActivity,
                        "Create gagal: HTTP ${r.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                    return
                }

                Toast.makeText(
                    this@MainActivity,
                    "Employee berhasil dibuat",
                    Toast.LENGTH_SHORT
                ).show()

                onSuccess()
                loadEmployees()
            }

            override fun onFailure(c: Call<Employee>, t: Throwable) {
                Toast.makeText(
                    this@MainActivity,
                    "Gagal: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }
}