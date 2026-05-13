package red.man10.permission2whitelist

import org.bukkit.plugin.java.JavaPlugin

class Permission2Whitelist : JavaPlugin() {

    override fun onEnable() {
        logger.info("Permission2Whitelist enabled.")
    }

    override fun onDisable() {
        logger.info("Permission2Whitelist disabled.")
    }
}
