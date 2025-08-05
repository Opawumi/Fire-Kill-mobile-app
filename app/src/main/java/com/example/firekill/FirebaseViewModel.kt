package com.example.firekill

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.database.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn

class  FirebaseViewModel : ViewModel() {
    private val database = FirebaseDatabase.getInstance()

    private val _fireStatus = MutableStateFlow("Fetching...")
    val fireStatus: StateFlow<String> = _fireStatus

    private val _gasStatus = MutableStateFlow("Fetching...")
    val gasStatus: StateFlow<String> = _gasStatus

    private val _ledStatus = MutableStateFlow("Fetching...")
    val ledStatus: StateFlow<String> = _ledStatus

    private val _obstacleStatus = MutableStateFlow("Fetching...")
    val obstacleStatus: StateFlow<String> = _obstacleStatus



    init {
        database.getReference("Fire_Status").addValueEventListener(valueListener(_fireStatus))
        database.getReference("Gas_Status").addValueEventListener(valueListener(_gasStatus))
        database.getReference("LED_Status").addValueEventListener(valueListener(_ledStatus))
        database.getReference("Obstacle_Status").addValueEventListener(valueListener(_obstacleStatus))

    }

    private fun valueListener(state: MutableStateFlow<String>) = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            state.value = snapshot.getValue(String::class.java) ?: "Unknown"
        }

        override fun onCancelled(error: DatabaseError) {
            state.value = "Error: ${error.message}"
        }
    }

    fun sendControlCommand(command: String) {
        FirebaseDatabase.getInstance().getReference("Control_Command").setValue(command)
    }


}
