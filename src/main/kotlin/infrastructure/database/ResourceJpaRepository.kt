package infrastructure.database

import domain.models.Resource
import org.springframework.data.jpa.repository.JpaRepository

interface ResourceJpaRepository : JpaRepository<Resource, Long> {
    fun findByPath(path: String): Resource?
}