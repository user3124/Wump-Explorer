package com.wump

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication(scanBasePackages = ["com.wump", "services", "infrastructure", "domain"])
open class WumpApplication

fun main(args: Array<String>) {
    runApplication<WumpApplication>(*args)
}