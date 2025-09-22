package com.example.testeSistem.job

import com.example.testeSistem.domain.SlotStatus
import com.example.testeSistem.repository.ClientRepository
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.time.LocalDateTime
import com.example.testeSistem.repository.SessionRepository
import com.example.testeSistem.service.ProviderService
import java.time.Duration

@Component
class SecaoCleanupJob(
    private val providerService: ProviderService,
    private val sessionRepository: SessionRepository,
    private val clientRepository: ClientRepository
) {

    @Scheduled(fixedRate = 24 * 60 * 60 * 1000)
    fun removerSecoesPassadas() {
        val agora = LocalDateTime.now()
        val secoes = sessionRepository.findAll()

        val passadas = secoes.filter {
            it.dateTime.isBefore(agora.minusDays(60))
        }

        if (passadas.isNotEmpty()) {
            sessionRepository.deleteAll(passadas)
            println("🗑️ Removidas ${passadas.size} seções que estavam no passado há 60 dias ou mais.")
        }
    }

    @Scheduled(fixedRate = 12 * 60 * 60 * 1000)
    fun liberarSlotsAntigos() {
        val provider = providerService.getProvider()

        provider.slots.forEach { slot ->
            if (slot.status == SlotStatus.FECHADO) {
                val ultimaSessao = sessionRepository.findAll()
                    .filter { it.dateTime.dayOfWeek == slot.dia && it.dateTime.toLocalTime() == slot.inicio }
                    .maxByOrNull { it.dateTime }

                if (ultimaSessao != null) {
                    val diasPassados = Duration.between(ultimaSessao.dateTime, LocalDateTime.now()).toDays()
                    val cliente = clientRepository.findById(ultimaSessao.clientCpf).orElse(null)

                    if (diasPassados > 5 && cliente != null && cliente.credits == 0) {
                        providerService.updateSlotStatus(slot.dia.toString(), slot.inicio.toString(), SlotStatus.ABERTO )
                        println("Slot ${slot.dia} ${slot.inicio} reaberto automaticamente")
                    }
                }
            }
        }
    }

}