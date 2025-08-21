package net.heptadecagon.testveinandsmelter.commands

import io.papermc.paper.command.brigadier.CommandSourceStack
import net.heptadecagon.testveinandsmelter.configs.config.IConfig
import net.heptadecagon.testveinandsmelter.tools.PluginData
import org.bukkit.Bukkit
import org.incendo.cloud.CommandManager
import org.incendo.cloud.component.CommandComponent
import org.incendo.cloud.parser.standard.StringParser.stringParser
import org.incendo.cloud.suggestion.Suggestion
import java.util.concurrent.CompletableFuture


class CommandListener(private val manager: CommandManager<CommandSourceStack>) {
    private val config: IConfig = PluginData.config
    private val handler = CommandHandler()

    fun run() {
        giveRuneOfVeinSmelting()
    }

    private fun giveRuneOfVeinSmelting() = manager.command(
        manager.commandBuilder(config.runeCommandName)
            .permission(config.permissionGiveVeinSmelting)
            .literal(config.commandSet)
            .argument(
                CommandComponent.builder<CommandSourceStack, String>("player", stringParser())
                    .suggestionProvider { _, input ->
                        CompletableFuture.completedFuture(
                            Bukkit.getOnlinePlayers().map { it.name }//We get players
                                .filter {
                                    it.startsWith(//match and select players
                                        prefix = input.input().substringAfterLast(" "),
                                        ignoreCase = true)
                                }
                                .map {//turn they into suggestions
                                    Suggestion.suggestion(it) }
                        )
                    }.build()
            )
            .argument(
                CommandComponent.builder<CommandSourceStack, String>("type", stringParser())
                    .suggestionProvider { _, input ->
                        CompletableFuture.completedFuture(
                            listOf(Suggestion.suggestion(config.enchantmentSystemName))
                        //this shit must work with list of types, but we have only one so sorry for mess
                            //So for real stuff it will look like for player
                        )
                    }.build()
            )
            .handler(handler::runeGiveHandler)
    )
}