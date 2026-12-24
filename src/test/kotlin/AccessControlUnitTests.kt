import domain.models.Action
import domain.models.Permission
import domain.models.Resource
import domain.models.User
import infrastructure.cli.CliManager
import infrastructure.cli.ParseResult
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import services.AccessControlService
import services.AccessResult
import services.AuthenticationService
import services.AuthorizationService
import services.SecurityService
import services.rules.ResourceLimitRule

class SecurityServiceTest {
    private val security = SecurityService()

    @Test
    fun shouldReturnConsistentSha256HashForSamePasswordAndSalt() {
        val hash = security.hashPassword("qwerty", "salt1")
        assertEquals("077317626a29b193cf722eb4ac84e22ccd50a69e2d88072c1f3b33b154cfc9b8", hash)
    }

    @Test
    fun shouldProduceDifferentHashesWhenSaltDiffers() {
        val first = security.hashPassword("qwerty", "salt1")
        val second = security.hashPassword("qwerty", "salt2")
        assertFalse(first == second)
    }
}

class AuthenticationServiceTest {
    private val security = SecurityService()
    private val validUser = User(id = null, login = "alice", hash = security.hashPassword("qwerty", "salt1"), salt = "salt1")
    private val authService = AuthenticationService(FakeUserRepository(listOf(validUser)), security)

    @Test
    fun shouldReturnSuccessWhenLoginAndPasswordAreValid() {
        assertEquals(AccessResult.SUCCESS, authService.authenticate("alice", "qwerty"))
    }

    @Test
    fun shouldReturnWrongPasswordWhenPasswordDoesNotMatch() {
        assertEquals(AccessResult.WRONG_PASSWORD, authService.authenticate("alice", "wrong"))
    }

    @Test
    fun shouldReturnUserNotFoundWhenLoginDoesNotExist() {
        assertEquals(AccessResult.USER_NOT_FOUND, authService.authenticate("ghost", "qwerty"))
    }
}

class AuthorizationServiceTest {
    private val resources = FakeResourceRepository(
        listOf(
            Resource(id = null, path = "A", maxVolume = 100),
            Resource(id = null, path = "A.B", maxVolume = 50),
            Resource(id = null, path = "A.B.C", maxVolume = 10)
        )
    )
    private val alice = User(id = null, login = "alice", hash = "", salt = "")
    private val bob = User(id = null, login = "bob", hash = "", salt = "")
    private val permissions = FakePermissionRepository(
        listOf(
            Permission(id = null, user = alice, resource = Resource(id = null, path = "A", maxVolume = 100), action = Action.READ),
            Permission(id = null, user = bob, resource = Resource(id = null, path = "A.B", maxVolume = 50), action = Action.WRITE)
        )
    )
    private val rules = listOf(
        ResourceLimitRule(Action.READ),
        ResourceLimitRule(Action.WRITE),
        ResourceLimitRule(Action.EXECUTE)
    )
    private val authzService = AuthorizationService(resources, permissions, rules)

    @Test
    fun shouldReturnUnknownActionWhenActionIsNotSupported() {
        assertEquals(AccessResult.UNKNOWN_ACTION, authzService.authorize("alice", "delete", "A", 5))
    }

    @Test
    fun shouldReturnInvalidResourceFormatWhenPathHasEmptySegment() {
        assertEquals(AccessResult.INVALID_RESOURCE_FORMAT, authzService.authorize("alice", "read", "A..B", 5))
    }

    @Test
    fun shouldReturnInvalidResourceFormatWhenSegmentExceeds20Chars() {
        val longSegment = "a".repeat(21)
        assertEquals(AccessResult.INVALID_RESOURCE_FORMAT, authzService.authorize("alice", "read", longSegment, 5))
    }

    @Test
    fun shouldReturnResourceNotFoundWhenPathDoesNotExist() {
        assertEquals(AccessResult.RESOURCE_NOT_FOUND, authzService.authorize("alice", "read", "A.UNKNOWN", 5))
    }

    @Test
    fun shouldReturnAccessDeniedWhenUserHasNoPermission() {
        assertEquals(AccessResult.ACCESS_DENIED, authzService.authorize("bob", "read", "A.B", 5))
    }

    @Test
    fun shouldAllowAccessWhenPermissionIsInheritedFromParentResource() {
        assertEquals(AccessResult.SUCCESS, authzService.authorize("alice", "read", "A.B.C", 10))
    }

    @Test
    fun shouldReturnVolumeExceededWhenRequestedVolumeIsAboveLimit() {
        assertEquals(AccessResult.VOLUME_EXCEEDED, authzService.authorize("alice", "read", "A.B.C", 11))
    }

    @Test
    fun shouldCheckExecuteRule() {
        assertEquals(AccessResult.ACCESS_DENIED, authzService.authorize("alice", "execute", "A", 5))
    }
}

class AccessControlServiceTest {
    private val security = SecurityService()
    private val alice = User(id = null, login = "alice", hash = security.hashPassword("qwerty", "salt1"), salt = "salt1")
    private val userRepo = FakeUserRepository(listOf(alice))
    private val resourceA = Resource(id = null, path = "A", maxVolume = 100)
    private val resourceRepo = FakeResourceRepository(listOf(resourceA))
    private val permissionRepo = FakePermissionRepository(
        listOf(Permission(id = null, user = alice, resource = resourceA, action = Action.READ))
    )

    private val service = AccessControlService(
        AuthenticationService(userRepo, security),
        AuthorizationService(resourceRepo, permissionRepo, listOf(ResourceLimitRule(Action.READ)))
    )

    @Test
    fun shouldFailOnAuthenticationBeforeCheckingAuthorization() {
        val result = service.check("unknown", "123", "invalid_action", "bad..path", 999)
        assertEquals(AccessResult.USER_NOT_FOUND, result)
    }

    @Test
    fun shouldReturnSuccessWhenBothAuthAndAuthzPass() {
        val result = service.check("alice", "qwerty", "read", "A", 50)
        assertEquals(AccessResult.SUCCESS, result)
    }
}

class ResourceLimitRuleTest {
    private val rule = ResourceLimitRule(Action.READ)
    private val resource = Resource(id = null, path = "A", maxVolume = 10)

    @Test
    fun shouldAllowVolumeEqualToMaxLimit() {
        assertTrue(rule.isVolumeAllowed(resource, 10))
    }

    @Test
    fun shouldRejectVolumeGreaterThanMaxLimit() {
        assertFalse(rule.isVolumeAllowed(resource, 11))
    }
}

class CliManagerTest {
    private val cli = CliManager()

    @Test
    fun shouldParseValidArgumentsIntoSuccessResult() {
        val args = arrayOf("-l", "alice", "-p", "qwerty", "-a", "read", "-r", "A.B", "-v", "15")
        val result = cli.parse(args)
        assertTrue(result is ParseResult.Success)
        val options = (result as ParseResult.Success).options
        assertEquals("alice", options.login)
        assertEquals(15, options.volume)
    }

    @Test
    fun shouldParseLongFlags() {
        val args = arrayOf("--login", "alice", "--password", "qwerty",
            "--action", "read", "--resource", "A.B", "--volume", "15")
        val result = cli.parse(args)
        assertTrue(result is ParseResult.Success)
        assertEquals("alice", (result as ParseResult.Success).options.login)
    }

    @Test
    fun shouldReturnShowHelpWhenHelpFlagIsPassed() {
        assertEquals(ParseResult.ShowHelp, cli.parse(arrayOf("-h")))
        assertEquals(ParseResult.ShowHelp, cli.parse(emptyArray()))
    }

    @Test
    fun shouldReturnShowHelpWhenUnknownFlagOrMissingValueIsPassed() {
        assertEquals(ParseResult.ShowHelp, cli.parse(arrayOf("-l", "alice", "-x")))
        assertEquals(ParseResult.ShowHelp, cli.parse(arrayOf("-l", "alice", "-p")))
    }

    @Test
    fun shouldReturnShowHelpWhenFlagIsRepeated() {
        val args = arrayOf("-l", "alice", "-l", "bob", "-p", "qwerty",
            "-a", "read", "-r", "A", "-v", "1")
        assertEquals(ParseResult.ShowHelp, cli.parse(args))
    }

    @Test
    fun shouldReturnInvalidVolumeWhenVolumeIsNotAnInteger() {
        val args = arrayOf("-l", "alice", "-p", "qwerty", "-a", "read", "-r", "A.B", "-v", "abc")
        assertEquals(ParseResult.InvalidVolume, cli.parse(args))
    }
}