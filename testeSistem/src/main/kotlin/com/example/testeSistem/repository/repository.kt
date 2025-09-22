package com.example.testeSistem.repository

import com.example.testeSistem.domain.Client
import com.example.testeSistem.domain.EventLog
import com.example.testeSistem.domain.Provider
import com.example.testeSistem.domain.Session
import org.springframework.data.mongodb.repository.MongoRepository
import java.time.LocalDateTime

interface ClientRepository : MongoRepository<Client, String>

interface ProviderRepository : MongoRepository<Provider, Int>

interface SessionRepository : MongoRepository<Session, String> {
    fun findAllByClientCpfAndDateTimeAfter(clientCpf: String, dateTime: LocalDateTime): List<Session>
}

interface EventLogRepository : MongoRepository<EventLog, String>
