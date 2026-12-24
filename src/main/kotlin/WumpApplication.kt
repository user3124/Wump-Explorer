package com.wump

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.autoconfigure.domain.EntityScan
import org.springframework.boot.runApplication
import org.springframework.data.jpa.repository.config.EnableJpaRepositories

@SpringBootApplication(scanBasePackages = ["com.wump", "services", "infrastructure", "domain"])
@EnableJpaRepositories(basePackages = ["infrastructure.database"])
@EntityScan(basePackages = ["domain.models"])
open class WumpApplication

fun main(args: Array<String>) {
    runApplication<WumpApplication>(*args)
}