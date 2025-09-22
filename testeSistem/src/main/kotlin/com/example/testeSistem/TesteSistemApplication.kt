package com.example.testeSistem

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
class TesteSistemApplication

fun main(args: Array<String>) {
	runApplication<TesteSistemApplication>(*args)
}
