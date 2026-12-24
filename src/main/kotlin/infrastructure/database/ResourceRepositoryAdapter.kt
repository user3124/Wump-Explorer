package infrastructure.database

import domain.models.Resource
import org.springframework.stereotype.Repository
import services.interfaces.ResourceRepository

@Repository
class ResourceRepositoryAdapter(
    private val jpa: ResourceJpaRepository
) : ResourceRepository {
    override fun findByPath(path: String): Resource? = jpa.findByPath(path)
}