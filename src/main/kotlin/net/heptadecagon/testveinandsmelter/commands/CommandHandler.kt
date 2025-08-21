package net.heptadecagon.testveinandsmelter.commands

import io.papermc.paper.command.brigadier.CommandSourceStack
import net.heptadecagon.testveinandsmelter.configs.config.IConfig
import net.heptadecagon.testveinandsmelter.configs.config.ILang
import net.heptadecagon.testveinandsmelter.tools.PluginData
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.incendo.cloud.context.CommandContext


class CommandHandler {
    private val lang: ILang = PluginData.lang
    private val config: IConfig = PluginData.config

    fun runeGiveHandler(context: CommandContext<CommandSourceStack>) {
        val sender = context.sender().sender
        val playerName: String = context.get("player")
        val type: String = context.get("type")

        if (type == config.enchantmentSystemName) {
            val player = Bukkit.getPlayerExact(playerName)?: return sender.sendMessage(lang.playerNotFind.bake)
            player.give(PluginData.runeEnchantment.getRune())

            if (isPlayer(sender)) {
                val senderPlayer = sender as Player
                if (senderPlayer.uniqueId != player.uniqueId) {
                    player.sendMessage(lang.playerRecivedRune.replaceText("%type%", type).bake)
                }
            }
            sender.sendMessage(lang.runeGivenSuccessful.replaceText("%type%", type).bake)
        } else {
            sender.sendMessage(lang.runeTypeNotExists.replaceText("%type%", type).bake)
        }

    }


    private fun isPlayer(sender: CommandSender): Boolean {
        return sender != Bukkit.getConsoleSender()
    }
}