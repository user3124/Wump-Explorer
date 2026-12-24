package domain.models

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.Table

@Entity
@Table(name = "resources")
class Resource(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(unique = true, nullable = false, length = 100)
    var path: String,

    @Column(name = "max_volume", nullable = false)
    var maxVolume: Int,

    @OneToMany(mappedBy = "resource")
    var permissions: MutableList<Permission> = mutableListOf()
) {
    constructor() : this(null, "", 0)
}