package red.man10.permission2whitelist

import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer
import org.bukkit.plugin.java.JavaPlugin
import red.man10.permission2whitelist.command.Permission2WhitelistCommand
import red.man10.permission2whitelist.listener.WorldAccessListener

class Permission2Whitelist : JavaPlugin() {

    private val registry = PermissionRegistry()
    private val serializer = LegacyComponentSerializer.legacyAmpersand()
    private var cachedDenyMessage: Component = serializer.deserialize(DEFAULT_DENY_MESSAGE)

    override fun onEnable() {
        saveDefaultConfig()
        loadDenyMessage()

        registry.registerStatic()
        registry.rebuildWorldPermissions()

        server.pluginManager.registerEvents(
            WorldAccessListener(registry) { denyMessage() },
            this,
        )

        val command = Permission2WhitelistCommand(this, registry)
        lifecycleManager.registerEventHandler(LifecycleEvents.COMMANDS) { event ->
            event.registrar().register(
                command.build(),
                "Permission2Whitelist administration",
                listOf("p2w"),
            )
        }

        logger.info("Permission2Whitelist enabled.")
    }

    override fun onDisable() {
        registry.unregisterAll()
        logger.info("Permission2Whitelist disabled.")
    }

    fun denyMessage(): Component = cachedDenyMessage

    fun updateDenyMessage(raw: String) {
        config.set(CONFIG_KEY_DENY_MESSAGE, raw)
        saveConfig()
        cachedDenyMessage = serializer.deserialize(raw)
    }

    private fun loadDenyMessage() {
        val raw = config.getString(CONFIG_KEY_DENY_MESSAGE) ?: DEFAULT_DENY_MESSAGE
        cachedDenyMessage = serializer.deserialize(raw)
    }

    private companion object {
        const val CONFIG_KEY_DENY_MESSAGE: String = "deny-message"
        const val DEFAULT_DENY_MESSAGE: String = "&cYou do not have permission to enter this world."
    }
}
