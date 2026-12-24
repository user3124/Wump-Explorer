package services

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class AccessControlService(
    private val authentication: AuthenticationService,
    private val authorization: AuthorizationService
) {
    private val logger = LoggerFactory.getLogger(AccessControlService::class.java)

    fun check(login: String, password: String, action: String, resource: String, volume: Int): AccessResult {
        logger.info("Checking access for $login")
        val authResult = authentication.authenticate(login, password)
        if (authResult != AccessResult.SUCCESS) {
            return authResult
        }
        return authorization.authorize(login, action, resource, volume)
    }
}