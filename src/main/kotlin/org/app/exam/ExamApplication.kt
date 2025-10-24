package org.app.exam

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.cloud.openfeign.EnableFeignClients

@SpringBootApplication

class ExamApplication

fun main(args: Array<String>) {
    runApplication<ExamApplication>(*args)
}
