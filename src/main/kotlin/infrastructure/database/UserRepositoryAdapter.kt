package infrastructure.database

import domain.models.User
import org.springframework.stereotype.Repository
import services.interfaces.UserRepository

@Repository
class UserRepositoryAdapter(
    private val jpa: UserJpaRepository
) : UserRepository {
    override fun findByLogin(login: String): User? = jpa.findByLogin(login)
}