package red.man10.permission2whitelist.listener

import net.kyori.adventure.text.Component
import org.bukkit.Bukkit
import org.bukkit.World
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerChangedWorldEvent
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerTeleportEvent
import org.bukkit.event.world.WorldLoadEvent
import org.bukkit.event.world.WorldUnloadEvent
import red.man10.permission2whitelist.PermissionRegistry

class WorldAccessListener(
    private val registry: PermissionRegistry,
    private val denyMessage: () -> Component,
) : Listener {

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    fun onTeleport(event: PlayerTeleportEvent) {
        val to = event.to.world ?: return
        if (to == event.from.world) return
        if (registry.canAccess(event.player, to)) return
        event.isCancelled = true
        event.player.sendMessage(denyMessage())
    }

    @EventHandler
    fun onJoin(event: PlayerJoinEvent) {
        evictIfDisallowed(event.player)
    }

    @EventHandler
    fun onChangedWorld(event: PlayerChangedWorldEvent) {
        evictIfDisallowed(event.player)
    }

    @EventHandler
    fun onWorldLoad(event: WorldLoadEvent) {
        registry.registerWorld(event.world.name)
    }

    @EventHandler
    fun onWorldUnload(event: WorldUnloadEvent) {
        registry.unregisterWorld(event.world.name)
    }

    private fun evictIfDisallowed(player: Player) {
        if (registry.canAccess(player, player.world)) return
        val fallback = findFallbackWorld(player)
        if (fallback == null) {
            player.kick(denyMessage())
            return
        }
        player.sendMessage(denyMessage())
        player.teleport(fallback.spawnLocation)
    }

    private fun findFallbackWorld(player: Player): World? {
        val current = player.world
        return Bukkit.getWorlds().firstOrNull { it != current && registry.canAccess(player, it) }
    }
}
