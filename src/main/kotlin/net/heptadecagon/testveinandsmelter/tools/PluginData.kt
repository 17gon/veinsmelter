package net.heptadecagon.testveinandsmelter.tools

import net.heptadecagon.testveinandsmelter.configs.config.IConfig
import net.heptadecagon.testveinandsmelter.configs.config.ILang
import net.heptadecagon.testveinandsmelter.features.RuneEnchantment
import org.bukkit.plugin.Plugin

object PluginData{
    lateinit var plugin: Plugin
    val config: IConfig get() = _config ?: error("PluginData.config not initialized")
    val lang: ILang get() = _lang ?: error("PluginData.lang not initialized")
    val runeEnchantment: RuneEnchantment get() = _runeEnchantment

    private var _config: IConfig? = null
    private var _lang: ILang? = null
    private lateinit var _runeEnchantment: RuneEnchantment

    fun init(refToPlugin: Plugin, config: IConfig, lang: ILang, runeEnchant: RuneEnchantment) {
        plugin = refToPlugin; setConfig(config); setLang(lang); _runeEnchantment = runeEnchant
    }
    fun setConfig(newConfig: IConfig) {
        _config = newConfig
    }
    fun setLang(newLang: ILang) {
        _lang = newLang
    }
}
