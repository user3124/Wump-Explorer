package services

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import services.interfaces.UserRepository

@Service
class AuthenticationService(
    private val users: UserRepository,
    private val security: SecurityService
) {
    private val logger = LoggerFactory.getLogger(AuthenticationService::class.java)

    fun authenticate(login: String, password: String): AccessResult {
        logger.info("Authenticating user: $login")
        val user = users.findByLogin(login) ?: return AccessResult.USER_NOT_FOUND

        val calculatedHash = security.hashPassword(password, user.salt)
        if (calculatedHash != user.hash) {
            return AccessResult.WRONG_PASSWORD
        }
        return AccessResult.SUCCESS
    }
}