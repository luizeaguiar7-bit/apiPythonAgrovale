package com.example.meuaplicativo

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.meuaplicativo.databinding.ActivityMainBinding
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var apiService: ApiService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val retrofit = Retrofit.Builder()
            .baseUrl("http://10.0.2.2:5001/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        apiService = retrofit.create(ApiService::class.java)

        // Fetch the initial list of machines
        fetchMachines()

        // Set up the button click listener to register a new machine
        binding.buttonRegister.setOnClickListener {
            registerNewMachine()
        }
    }

    private fun fetchMachines() {
        lifecycleScope.launch {
            binding.textViewData.text = "Fetching machines..."
            try {
                val response = apiService.getMachines()
                if (response.isSuccessful) {
                    val stringBuilder = StringBuilder()
                    stringBuilder.append("--- Registered Machines ---\n\n")
                    response.body()?.forEach { machine ->
                        stringBuilder.append("ID: ${machine.id}\n")
                        stringBuilder.append("  Nome: ${machine.machineName}\n")
                        stringBuilder.append("  Código: ${machine.identificationCode}\n")
                        stringBuilder.append("  Setor: ${machine.setor}\n")
                        stringBuilder.append("  Plantio: ${if (machine.plantio) "Yes" else "No"}\n")
                        stringBuilder.append("  Status: ${machine.status}\n")
                        stringBuilder.append("  Aquisição: ${machine.acquisitionDate}\n")
                        stringBuilder.append("  User ID: ${machine.userId}\n\n")
                    }
                    binding.textViewData.text = stringBuilder.toString()
                } else {
                    binding.textViewData.text = "Error fetching machines: ${response.code()}"
                }
            } catch (e: Exception) {
                binding.textViewData.text = "API Exception: ${e.message}"
            }
        }
    }

    private fun registerNewMachine() {
        val machineName = binding.editTextMachineName.text.toString()
        val idCode = binding.editTextIdCode.text.toString()
        val sector = binding.editTextSector.text.toString()
        val plantio = binding.switchPlantio.isChecked
        val status = binding.editTextStatus.text.toString()
        val acquisitionDate = binding.editTextAcquisitionDate.text.toString()
        val userIdString = binding.editTextUserId.text.toString()

        if (machineName.isEmpty() || idCode.isEmpty() || userIdString.isEmpty()) {
            Toast.makeText(this, "Nome, Código e User ID são obrigatórios", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            val newMachine = Machine(
                id = 0, // Server will assign ID
                machineName = machineName,
                identificationCode = idCode,
                setor = sector,
                plantio = plantio,
                status = status,
                acquisitionDate = acquisitionDate,
                userId = userIdString.toInt()
            )

            try {
                val response = apiService.registerMachine(newMachine)
                if (response.isSuccessful) {
                    Toast.makeText(this@MainActivity, "Machine registered!", Toast.LENGTH_SHORT).show()
                    clearInputFields()
                    // Refresh the list to show the new machine
                    fetchMachines()
                } else {
                    Toast.makeText(this@MainActivity, "Error: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Exception: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun clearInputFields() {
        binding.editTextMachineName.text.clear()
        binding.editTextIdCode.text.clear()
        binding.editTextSector.text.clear()
        binding.switchPlantio.isChecked = false
        binding.editTextStatus.text.clear()
        binding.editTextAcquisitionDate.text.clear()
        binding.editTextUserId.text.clear()
    }
}
