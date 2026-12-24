package infrastructure.database

import domain.models.User
import org.springframework.data.jpa.repository.JpaRepository

interface UserJpaRepository : JpaRepository<User, Long> {
    fun findByLogin(login: String): User?
}