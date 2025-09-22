package com.example.testeSistem.controller

import com.example.testeSistem.domain.*
import com.example.testeSistem.service.ProviderService
import com.example.testeSistem.service.SessionService
import org.springframework.web.bind.annotation.*
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime

@RestController
@RequestMapping("/api")
class SessionController(
    private val sessionService: SessionService,
    private val providerService: ProviderService
) {

    @DeleteMapping("/slots")
    fun deleteSlotStatus(@RequestParam dia: String, @RequestParam inicio: String): Provider =
        providerService.deleteSlot(dia, inicio)

    @GetMapping("/slots")
    fun getSlots(): List<Slot> = providerService.getSlots()

    @PutMapping("/slots")
    fun updateSlotStatus(@RequestBody request: UpdateSlotStatusRequest): Provider =
        providerService.updateSlotStatus(request.dia, request.inicio, request.status)

    @PostMapping("/generate-slots")
    fun generateSlots(@RequestBody request: GenerateSlotsRequest): Provider {
        val disponibilidade = request.disponibilidade
            .mapKeys { DayOfWeek.valueOf(it.key.uppercase()) }
            .mapValues { LocalTime.parse(it.value[0]) to LocalTime.parse(it.value[1]) }
        return providerService.generateSlots(request.intervaloMinutos, request.duracaoMinutos, disponibilidade)
    }

    @PostMapping("/client")
    fun createClient(@RequestParam cpf: String, @RequestParam credits: Int, @RequestParam name: String): String =
        sessionService.createClient(cpf, credits, name)

    @PostMapping("/schedule-sessions")
    fun scheduleSessions(@RequestParam cpf: String, @RequestParam firstDate: String, @RequestParam credits: Int ) =
        sessionService.scheduleSessions(cpf, LocalDateTime.parse(firstDate), credits)

    @PostMapping("/reschedule")
    fun rescheduleSession(
        @RequestParam cpf: String,
        @RequestParam date: String,
        @RequestParam newDate: String,
        @RequestParam(required = false) provider: Boolean = false
    ) = sessionService.rescheduleSession(cpf, date, LocalDateTime.parse(newDate), provider)

    @PostMapping("/cancel")
    fun cancelSession(
        @RequestParam cpf: String,
        @RequestParam date: String,
        @RequestParam(required = false) provider: Boolean = false
    ) = sessionService.cancelSession(cpf, date, provider)

    @GetMapping("/future-sessions")
    fun getFutureSessions(@RequestParam cpf: String) = sessionService.getFutureSessions(cpf)

    @GetMapping("/available-reschedules")
    fun availableReschedules(@RequestParam cpf: String) = sessionService.availableReschedules(cpf)

    @GetMapping("/getCredits")
    fun getCredits(@RequestParam cpf: String) = sessionService.getCredits(cpf)

    @PostMapping("/payment")
    fun payment(
        @RequestParam cpf: String,
        @RequestParam credits: Int,
        @RequestParam firstDate: String
    ) = sessionService.paymentReceived(cpf, credits, LocalDateTime.parse(firstDate))
}
