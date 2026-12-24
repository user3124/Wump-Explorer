package infrastructure.database

import domain.models.Action
import domain.models.Permission
import org.springframework.data.jpa.repository.JpaRepository

interface PermissionJpaRepository : JpaRepository<Permission, Long> {
    fun findByUserLoginAndResourcePathAndAction(
        login: String, path: String, action: Action
    ): Permission?
}