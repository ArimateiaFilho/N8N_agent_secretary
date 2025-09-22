package com.example.testeSistem.service

import com.example.testeSistem.domain.EventLog
import com.example.testeSistem.domain.Provider
import com.example.testeSistem.domain.Slot
import com.example.testeSistem.domain.SlotStatus
import com.example.testeSistem.repository.EventLogRepository
import com.example.testeSistem.repository.ProviderRepository
import org.springframework.stereotype.Service
import java.time.DayOfWeek
import java.time.LocalTime

@Service
class ProviderService(
    private val providerRepository: ProviderRepository,
    private val eventLogRepository: EventLogRepository
) {

    private fun logEvent(event: String) {
        val log = EventLog(cpf = "1", event = event)
        eventLogRepository.save(log)
    }

    fun getProvider(): Provider {
        return providerRepository.findById(1).orElseGet {
            val provider = Provider(id = 1, name = "Provider Único")
            val saved = providerRepository.save(provider)
            //logEvent("Provider inicializado")
            saved
        }
    }

    fun getSlots(): List<Slot> {
        val provider = getProvider()
        //logEvent("Listagem de slots")
        return provider.slots
    }

    fun updateSlotStatus(dia: String, inicio: String, status: SlotStatus): Provider {
        val provider = getProvider()
        val diaEnum = DayOfWeek.valueOf(dia.uppercase())
        val inicioTime = LocalTime.parse(inicio)

        val novosSlots = provider.slots.map { slot ->
            if (slot.dia == diaEnum && slot.inicio == inicioTime) slot.copy(status = status)
            else slot
        }

        val saved = provider.copy(slots = novosSlots)
        providerRepository.save(saved)
        logEvent("Atualização do slot em $dia às $inicio para status $status")
        return saved
    }

    fun generateSlots(
        intervaloMinutos: Int,
        duracaoMinutos: Int,
        disponibilidade: Map<DayOfWeek, Pair<LocalTime, LocalTime>>
    ): Provider {
        val provider = getProvider()
        val novosSlots = mutableListOf<Slot>()

        disponibilidade.forEach { (dia, horario) ->
            val (inicioDia, fimDia) = horario
            var atual = inicioDia

            while (atual.plusMinutes(duracaoMinutos.toLong()) <= fimDia) {
                val fimSlot = atual.plusMinutes(duracaoMinutos.toLong())

                val conflito = provider.slots.any { slot ->
                    slot.dia == dia &&
                            ((atual >= slot.inicio && atual < slot.fim) ||
                                    (fimSlot > slot.inicio && fimSlot <= slot.fim) ||
                                    (atual <= slot.inicio && fimSlot >= slot.fim))
                }

                if (!conflito) {
                    novosSlots.add(Slot(dia, atual, fimSlot, SlotStatus.ABERTO))
                }

                atual = atual.plusMinutes(duracaoMinutos + intervaloMinutos.toLong())
            }
        }

        val providerAtualizado = provider.copy(slots = provider.slots + novosSlots)
        val saved = providerRepository.save(providerAtualizado)
        logEvent("Geração de ${novosSlots.size} novos slots sem conflito")
        return saved
    }

    fun deleteSlot(dia1: String, inicio1: String): Provider {
        val dia = DayOfWeek.valueOf(dia1.uppercase())
        val inicio = LocalTime.parse(inicio1)
        val provider = getProvider()
        val slotsAtualizados = provider.slots.filterNot { it.dia == dia && it.inicio == inicio }

        if (slotsAtualizados.size == provider.slots.size) {
            throw Exception("Nenhum slot encontrado para $dia às $inicio")
        }

        val providerAtualizado = provider.copy(slots = slotsAtualizados)
        val saved = providerRepository.save(providerAtualizado)
        logEvent("Slot $dia $inicio deletado")
        return saved
    }
}