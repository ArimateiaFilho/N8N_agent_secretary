package com.example.testeSistem.domain

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import java.time.LocalDateTime
import java.time.DayOfWeek
import java.time.LocalTime

@Document("clients")
data class Client(
    @Id val cpf: String,
    var credits: Int,
    var name: String,
    var availableReschedules: Int = 1
)

enum class SlotStatus {
    ABERTO,    // disponível para marcar
    FECHADO,   // indisponível
    PENDENTE   // reservado, aguardando confirmação
}

data class Slot(
    val dia: DayOfWeek,
    val inicio: LocalTime,
    val fim: LocalTime,
    var status: SlotStatus = SlotStatus.ABERTO
)

@Document("provider")
data class Provider(
    @Id val id: Int = 1,
    var name: String,
    var clients: List<String> = listOf(),
    var slots: List<Slot> = listOf()
)

@Document("sessions")
data class Session(
    @Id val id: String? = null,
    val clientCpf: String,
    var dateTime: LocalDateTime,
    var endDate: LocalDateTime? = null,
    var consumed: Boolean = false,
    var rescheduled: Boolean = false
)

@Document("event_log")
data class EventLog(
    @Id val id: String? = null,
    val cpf: String,
    val event: String,
    val timestamp: LocalDateTime = LocalDateTime.now()
)