package com.example.testeSistem.service

import com.example.testeSistem.domain.Client
import com.example.testeSistem.domain.EventLog
import com.example.testeSistem.domain.Session
import com.example.testeSistem.domain.SlotStatus
import com.example.testeSistem.repository.*
import org.springframework.stereotype.Service
import java.time.Duration
import java.time.LocalDateTime

@Service
class SessionService(
    private val clientRepository: ClientRepository,
    private val sessionRepository: SessionRepository,
    private val eventLogRepository: EventLogRepository,
    private val provider: ProviderService
) {
    fun createClient(cpf: String, credits: Int, name: String): String {
        //if(isCpfValid(cpf)) {
            val client = Client(cpf = cpf, credits = credits, name = name)
            clientRepository.save(client)
            logEvent(cpf, "Client created with $credits credits")
            return "OK!"
      //  }
      //  return "Fail CPF"
    }

    fun isCpfValid(cpf: String): Boolean {
        val cleanCpf = cpf.filter { it.isDigit() }

        if (cleanCpf.length != 11) return false

        if ((0..9).any { digit -> cleanCpf.all { it == '0' + digit } }) return false

        val firstSum = (0..8).sumOf { i -> (cleanCpf[i].digitToInt() * (10 - i)) }
        val firstDigit = ((firstSum * 10) % 11).let { if (it == 10) 0 else it }

        if (firstDigit != cleanCpf[9].digitToInt()) return false

        val secondSum = (0..9).sumOf { i -> (cleanCpf[i].digitToInt() * (11 - i)) }
        val secondDigit = ((secondSum * 10) % 11).let { if (it == 10) 0 else it }

        return secondDigit == cleanCpf[10].digitToInt()
    }


    fun scheduleSessions(cpf: String, firstDate: LocalDateTime, quantidade: Int) {
        val client = clientRepository.findById(cpf).orElseThrow { Exception("Client not found") }
        var date = firstDate

        val providerData = provider.getProvider()
        val slots = providerData.slots

        var agendados = 0

        val dia = date.dayOfWeek
        val inicio = date.toLocalTime()

        for (i in 1..quantidade) {
            if (agendados >= client.credits) {
                throw Exception("You cannot put more credits that you have")
            }

            val slot = slots.find { it.dia == dia && it.inicio == inicio }
                ?: throw Exception("Slot not found for $dia at $inicio")

            if(slot.status != SlotStatus.ABERTO){
                throw Exception("cannot set this date")
            }

            val session = Session(clientCpf = cpf, dateTime = date)
            sessionRepository.save(session)

            agendados++
            date = date.plusWeeks(1)
        }

        provider.updateSlotStatus(dia.name, inicio.toString(), SlotStatus.FECHADO)
        client.credits -= agendados
        clientRepository.save(client)

        logEvent(cpf, "Scheduled $agendados sessions out of requested $quantidade")
    }

    fun rescheduleSession(cpf: String, date: String, newDate: LocalDateTime, isProvider: Boolean = false) {
        val dateTime = LocalDateTime.parse(date)
        val client = clientRepository.findById(cpf).orElseThrow { Exception("Client not found") }
        val sessions = sessionRepository.findAllByClientCpfAndDateTimeAfter(cpf, LocalDateTime.now())
        if(sessions.isEmpty()){
            return
        }

        val s = sessions.filter { it.dateTime == dateTime }
        val session = s.get(0)

        val now = LocalDateTime.now()
        val hoursBefore = Duration.between(now, session.dateTime).toHours()

        if (!isProvider) {
            if (client.availableReschedules <= 0) throw Exception("Reschedule already used")
            if (hoursBefore < 36) throw Exception("Cannot reschedule less than 36 hours before")
            client.availableReschedules -= 1
        }

        session.dateTime = newDate
        session.rescheduled = true
        sessionRepository.save(session)
        clientRepository.save(client)
        logEvent(cpf, "Session ${session.id} rescheduled to $newDate")
    }

    fun getCredits(cpf: String): Int{
        val client = clientRepository.findById(cpf).orElseThrow { Exception("Client not found") }
        return client.credits
    }

    fun cancelSession(cpf: String, date: String, isProvider: Boolean = false) {
        val dateTime = LocalDateTime.parse(date)
        val client = clientRepository.findById(cpf).orElseThrow { Exception("Client not found") }
        val sessions = sessionRepository.findAllByClientCpfAndDateTimeAfter(cpf, LocalDateTime.now())

        if(sessions.isEmpty()){
            return
        }

        val s = sessions.filter { it.dateTime == dateTime }
        val session = s.get(0)

        val now = LocalDateTime.now()
        val hoursBefore = Duration.between(now, session.dateTime).toHours()

        if (isProvider || hoursBefore >= 36) {
            client.credits += 1
        }

        sessionRepository.delete(session)
        clientRepository.save(client)
        logEvent(cpf, "Session ${session.id} canceled by ${if (isProvider) "provider" else "client"}")
    }

    fun getFutureSessions(cpf: String): List<Session> {
        return sessionRepository.findAllByClientCpfAndDateTimeAfter(cpf, LocalDateTime.now())
    }

    fun logEvent(cpf: String, event: String) {
        eventLogRepository.save(EventLog(cpf = cpf, event = event))
    }

    fun paymentReceived(cpf: String, credits: Int, firstDate: LocalDateTime) {
        val client = clientRepository.findById(cpf).orElseThrow { Exception("Client not found") }
        client.credits += credits
        client.availableReschedules = 1
        clientRepository.save(client)
        logEvent(cpf, "Payment received: $credits credits added")
        //scheduleSessions(cpf, firstDate)
    }

    fun availableReschedules(cpf: String): Int {
        val client = clientRepository.findById(cpf).orElseThrow { Exception("Client not found") }
        return client.availableReschedules
    }
}
