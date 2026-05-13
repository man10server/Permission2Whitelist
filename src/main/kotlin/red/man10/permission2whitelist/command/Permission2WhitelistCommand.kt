package red.man10.permission2whitelist.command

import com.mojang.brigadier.Command
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.tree.LiteralCommandNode
import io.papermc.paper.command.brigadier.CommandSourceStack
import io.papermc.paper.command.brigadier.Commands
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import red.man10.permission2whitelist.PermissionRegistry
import red.man10.permission2whitelist.Permission2Whitelist

class Permission2WhitelistCommand(
    private val plugin: Permission2Whitelist,
    private val registry: PermissionRegistry,
) {

    fun build(): LiteralCommandNode<CommandSourceStack> {
        return Commands.literal(ROOT)
            .requires { it.sender.hasPermission(PermissionRegistry.ADMIN_PERMISSION) }
            .executes(::executeHelp)
            .then(
                Commands.literal("help")
                    .executes(::executeHelp)
            )
            .then(
                Commands.literal("reload")
                    .executes(::executeReload)
            )
            .then(
                Commands.literal("message")
                    .then(
                        Commands.argument("message", StringArgumentType.greedyString())
                            .executes(::executeMessage)
                    )
            )
            .build()
    }

    private fun executeHelp(ctx: CommandContext<CommandSourceStack>): Int {
        val sender = ctx.source.sender
        sender.sendMessage(Component.text("=== Permission2Whitelist ===", NamedTextColor.GOLD))
        sender.sendMessage(
            Component.text("/$ROOT help", NamedTextColor.AQUA)
                .append(Component.text(" - show this help", NamedTextColor.GRAY))
        )
        sender.sendMessage(
            Component.text("/$ROOT reload", NamedTextColor.AQUA)
                .append(Component.text(" - refresh world permission list", NamedTextColor.GRAY))
        )
        sender.sendMessage(
            Component.text("/$ROOT message <text>", NamedTextColor.AQUA)
                .append(Component.text(" - set the deny message (supports & color codes)", NamedTextColor.GRAY))
        )
        return Command.SINGLE_SUCCESS
    }

    private fun executeReload(ctx: CommandContext<CommandSourceStack>): Int {
        registry.rebuildWorldPermissions()
        ctx.source.sender.sendMessage(
            Component.text("World permissions reloaded.", NamedTextColor.GREEN)
        )
        return Command.SINGLE_SUCCESS
    }

    private fun executeMessage(ctx: CommandContext<CommandSourceStack>): Int {
        val raw = StringArgumentType.getString(ctx, "message")
        plugin.updateDenyMessage(raw)
        ctx.source.sender.sendMessage(
            Component.text("Deny message updated:", NamedTextColor.GREEN)
                .append(Component.text(" "))
                .append(plugin.denyMessage())
        )
        return Command.SINGLE_SUCCESS
    }

    companion object {
        const val ROOT: String = "perm2whitelist"
    }
}
