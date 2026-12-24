import domain.models.Action
import domain.models.Permission
import domain.models.Resource
import domain.models.User
import services.interfaces.PermissionRepository
import services.interfaces.ResourceRepository
import services.interfaces.UserRepository

class FakeUserRepository(private val users: List<User>) : UserRepository {
    override fun findByLogin(login: String): User? = users.find { it.login == login }
}

class FakeResourceRepository(private val resources: List<Resource>) : ResourceRepository {
    override fun findByPath(path: String): Resource? = resources.find { it.path == path }
}

class FakePermissionRepository(private val permissions: List<Permission>) : PermissionRepository {
    override fun find(login: String, resource: String, action: Action): Permission? =
        permissions.find {
            it.user.login == login && it.resource.path == resource && it.action == action
        }
}