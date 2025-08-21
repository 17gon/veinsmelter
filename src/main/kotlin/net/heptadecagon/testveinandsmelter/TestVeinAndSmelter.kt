package net.heptadecagon.testveinandsmelter

import io.papermc.paper.command.brigadier.CommandSourceStack
import net.heptadecagon.testveinandsmelter.commands.CommandListener
import net.heptadecagon.testveinandsmelter.configs.config.Config
import net.heptadecagon.testveinandsmelter.configs.config.Lang
import net.heptadecagon.testveinandsmelter.configs.config.IConfig
import net.heptadecagon.testveinandsmelter.configs.config.ILang
import net.heptadecagon.testveinandsmelter.tools.PluginData
import net.heptadecagon.testveinandsmelter.events.EventListener
import net.heptadecagon.testveinandsmelter.features.RuneEnchantment
import org.bukkit.plugin.java.JavaPlugin
import org.incendo.cloud.execution.ExecutionCoordinator
import org.incendo.cloud.paper.PaperCommandManager
import java.io.File

class TestVeinAndSmelter : JavaPlugin() {
    private val config: IConfig = Config(File(this.dataFolder, "config.yml")).loadAndSave()
    private val lang: ILang = Lang(File(this.dataFolder, "lang.yml")).loadAndSave()
    init {
        PluginData.init(this, config, lang, RuneEnchantment(this, config, lang))
    }

    override fun onEnable() {

        server.pluginManager.registerEvents(EventListener(), PluginData.plugin)

        val manager: PaperCommandManager<CommandSourceStack> = PaperCommandManager
            .builder()
            .executionCoordinator(
                ExecutionCoordinator.simpleCoordinator()
            ).buildOnEnable(PluginData.plugin)

        CommandListener(manager).run()
        // Plugin startup logic
    }

    override fun onDisable() {
        // Plugin shutdown logic
    }
}
