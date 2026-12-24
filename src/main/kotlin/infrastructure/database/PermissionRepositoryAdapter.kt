package infrastructure.database

import domain.models.Action
import domain.models.Permission
import org.springframework.stereotype.Repository
import services.interfaces.PermissionRepository

@Repository
class PermissionRepositoryAdapter(
    private val jpa: PermissionJpaRepository
) : PermissionRepository {
    override fun find(login: String, resource: String, action: Action): Permission? =
        jpa.findByUserLoginAndResourcePathAndAction(login, resource, action)
}