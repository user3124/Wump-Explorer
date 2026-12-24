package services

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.security.MessageDigest

@Service
class SecurityService {
    // ДЛЯ ПРИМЕР ЛОГОВ
    private val logger = LoggerFactory.getLogger(SecurityService::class.java)

    fun hashPassword(password: String, salt: String): String {
        logger.info("Hashing password with salt")
        val input = password + salt
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(input.toByteArray(Charsets.UTF_8))
        return hashBytes.joinToString("") { "%02x".format(it) }
    }
}