package com.example.testeSistem.domain

data class UpdateSlotStatusRequest(
    val dia: String,
    val inicio: String,
    val status: SlotStatus
)

data class GenerateSlotsRequest(
    val intervaloMinutos: Int,
    val duracaoMinutos: Int,
    val disponibilidade: Map<String, List<String>>
)