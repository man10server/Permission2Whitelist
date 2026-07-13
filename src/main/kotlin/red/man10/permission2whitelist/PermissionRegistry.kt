package red.man10.permission2whitelist

import org.bukkit.Bukkit
import org.bukkit.World
import org.bukkit.entity.Player
import org.bukkit.permissions.Permission
import org.bukkit.permissions.PermissionDefault

class PermissionRegistry {

    fun registerStatic() {
        register(BYPASS_PERMISSION, "Bypass all Permission2Whitelist world access checks", PermissionDefault.OP)
        register(ADMIN_PERMISSION, "Administer Permission2Whitelist", PermissionDefault.OP)
    }

    fun rebuildWorldPermissions() {
        val pm = Bukkit.getPluginManager()
        pm.permissions
            .filter { it.name.startsWith(ACCESS_PREFIX) }
            .toList()
            .forEach { pm.removePermission(it) }
        Bukkit.getWorlds().forEach { registerWorld(it.name) }
    }

    fun registerWorld(worldName: String) {
        register(
            accessPermission(worldName),
            "Allow Permission2Whitelist access to world '$worldName'",
            PermissionDefault.OP,
        )
    }

    fun unregisterWorld(worldName: String) {
        Bukkit.getPluginManager().removePermission(accessPermission(worldName))
    }

    fun unregisterAll() {
        val pm = Bukkit.getPluginManager()
        pm.permissions
            .filter { it.name == BYPASS_PERMISSION || it.name == ADMIN_PERMISSION || it.name.startsWith(ACCESS_PREFIX) }
            .toList()
            .forEach { pm.removePermission(it) }
    }

    fun canAccess(player: Player, world: World): Boolean {
        if (player.isOp) return true
        if (player.hasPermission(BYPASS_PERMISSION)) return true

        val exact = accessPermission(world.name)
        if (player.isPermissionSet(exact)) return player.hasPermission(exact)

        val worldName = world.name.lowercase()
        return player.effectivePermissions.any { info ->
            info.value &&
                info.permission.startsWith(ACCESS_PREFIX, ignoreCase = true) &&
                globMatches(info.permission.substring(ACCESS_PREFIX.length).lowercase(), worldName)
        }
    }

    private fun globMatches(pattern: String, worldName: String): Boolean {
        if (!pattern.contains('*')) return pattern == worldName
        val regex = pattern.split('*').joinToString(".*") { Regex.escape(it) }
        return Regex("^$regex$").matches(worldName)
    }

    private fun register(name: String, description: String, default: PermissionDefault) {
        val pm = Bukkit.getPluginManager()
        if (pm.getPermission(name) != null) return
        pm.addPermission(Permission(name, description, default))
    }

    companion object {
        const val BYPASS_PERMISSION: String = "perm2whitelist.bypass"
        const val ADMIN_PERMISSION: String = "perm2whitelist.admin"
        const val ACCESS_PREFIX: String = "perm2whitelist.access."

        fun accessPermission(worldName: String): String = "$ACCESS_PREFIX$worldName"
    }
}
