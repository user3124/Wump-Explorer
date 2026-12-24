package infrastructure.database

import domain.models.Action
import domain.models.Permission
import domain.models.Resource
import domain.models.User
import services.interfaces.PermissionRepository
import services.interfaces.ResourceRepository
import services.interfaces.UserRepository
import java.sql.Connection
import java.sql.DriverManager
import org.springframework.stereotype.Repository

@Repository
class JdbcDatabase(private val url: String = "jdbc:h2:file:./output/wump") :
    UserRepository, ResourceRepository, PermissionRepository {

    private fun connect(): Connection = DriverManager.getConnection(url, "sa", "")

    override fun findByLogin(login: String): User? =
        connect().use { conn ->
            conn.prepareStatement("SELECT login, hash, salt FROM users WHERE login = ?").use { ps ->
                ps.setString(1, login)
                ps.executeQuery().use { rs ->
                    if (!rs.next()) null
                    else User(
                        id = null,
                        login = rs.getString("login"),
                        hash = rs.getString("hash"),
                        salt = rs.getString("salt")
                    )
                }
            }
        }

    override fun findByPath(path: String): Resource? =
        connect().use { conn ->
            conn.prepareStatement("SELECT path, max_volume FROM resources WHERE path = ?").use { ps ->
                ps.setString(1, path)
                ps.executeQuery().use { rs ->
                    if (!rs.next()) null
                    else Resource(rs.getString("path"), rs.getInt("max_volume"))
                }
            }
        }

    override fun find(login: String, resource: String, action: Action): Permission? =
        connect().use { conn ->
            conn.prepareStatement(
                "SELECT login, resource, action FROM permissions WHERE login = ? AND resource = ? AND action = ?"
            ).use { ps ->
                ps.setString(1, login)
                ps.setString(2, resource)
                ps.setString(3, action.name)
                ps.executeQuery().use { rs ->
                    if (!rs.next()) null
                    else Permission(
                        rs.getString("login"),
                        rs.getString("resource"),
                        Action.valueOf(rs.getString("action"))
                    )
                }
            }
        }
}