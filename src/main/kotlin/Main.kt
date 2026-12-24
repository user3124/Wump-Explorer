package com.wump

import domain.models.Action
import infrastructure.cli.CliManager
import infrastructure.cli.HelpPrinter
import infrastructure.cli.InputParser
import infrastructure.cli.ParseResult
import infrastructure.database.JdbcDatabase
import org.springframework.boot.CommandLineRunner
import org.springframework.stereotype.Component
import services.AccessControlService
import services.AccessResult
import services.AuthenticationService
import services.AuthorizationService
import services.SecurityService
import services.rules.ResourceLimitRule
import kotlin.system.exitProcess

@Component
class Main(
    private val parser: InputParser,
    private val helpPrinter: HelpPrinter,
    private val accessControl: AccessControlService
) : CommandLineRunner {

    override fun run(vararg args: String) {
        exitProcess(runApplication(args.toList()))
    }

    private fun runApplication(args: List<String>): Int {
        return when (val parsed = parser.parse(args.toTypedArray())) {
            is ParseResult.ShowHelp -> {
                helpPrinter.print()
                1
            }
            is ParseResult.InvalidVolume -> 7
            is ParseResult.Success -> {
                val options = parsed.options
                try {
                    val result = accessControl.check(
                        options.login, options.password, options.action, options.resource, options.volume
                    )
                    toExitCode(result)
                } catch (e: java.sql.SQLException) {
                    if (e.sqlState?.startsWith("08") == true ||
                        e.message?.contains("Connection", ignoreCase = true) == true) 9 else 10
                }
            }
        }
    }

    private fun toExitCode(result: AccessResult): Int = when (result) {
        AccessResult.SUCCESS -> 0
        AccessResult.WRONG_PASSWORD -> 2
        AccessResult.USER_NOT_FOUND -> 3
        AccessResult.UNKNOWN_ACTION -> 4
        AccessResult.ACCESS_DENIED -> 5
        AccessResult.RESOURCE_NOT_FOUND -> 6
        AccessResult.INVALID_RESOURCE_FORMAT -> 7
        AccessResult.VOLUME_EXCEEDED -> 8
        AccessResult.DB_CONNECTION_ERROR -> 9
        AccessResult.SQL_ERROR -> 10
    }
}