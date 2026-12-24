package domain.models

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.Table

@Entity
@Table(name = "users")
class User(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(unique = true, nullable = false, length = 20)
    var login: String,

    @Column(nullable = false, length = 64)
    var hash: String,

    @Column(nullable = false, length = 64)
    var salt: String,

    @OneToMany(mappedBy = "user")
    var permissions: MutableList<Permission> = mutableListOf()
) {
    constructor() : this(null, "", "", "")
}