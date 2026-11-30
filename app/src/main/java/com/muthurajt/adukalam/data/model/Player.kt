package com.muthurajt.adukalam.data.model

import java.util.UUID

data class Player(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val dob: String,
    val isActive: Boolean = true
)
