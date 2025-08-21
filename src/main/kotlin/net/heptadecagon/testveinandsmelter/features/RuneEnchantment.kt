package net.heptadecagon.testveinandsmelter.features

import net.heptadecagon.testveinandsmelter.configs.config.IConfig
import net.heptadecagon.testveinandsmelter.configs.config.ILang
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import org.bukkit.plugin.Plugin

class RuneEnchantment(
    plugin: Plugin,
    config: IConfig,
    private val lang: ILang
) {
    private val runeNamespacedKey = NamespacedKey(plugin, config.enchantmentSystemName)
    private val rune: ItemStack = attachRune(ItemStack(Material.ENCHANTED_BOOK, 1))

    fun getRune(): ItemStack {
        return rune
    }

    fun hasItemRune(item: ItemStack): Boolean {
        return item.itemMeta.persistentDataContainer.has(runeNamespacedKey, PersistentDataType.STRING)
    }

    fun enchantTool(tool: ItemStack): ItemStack? {
        if (checkIfToolCanEnchanted(tool)) return attachRune(tool)
        return null
    }

    private fun attachRune(item: ItemStack): ItemStack {
        //we're modifying actual metadata, be warned!
        item.editMeta { meta ->
            meta.displayName(lang.enchantmentUserName.bake.decoration(TextDecoration.ITALIC, false))
            meta.setEnchantmentGlintOverride(true)
            meta.persistentDataContainer.set(
                runeNamespacedKey,
                PersistentDataType.STRING,
                "veinminer_and_autosmelter"
            )
            meta.lore( lang.enchantmentLore.map { it.bake } )
        //can overwrite actual lore, but I don't care before this become a problem
        }
        return item
    }

    fun checkIfToolCanEnchanted(tool: ItemStack): Boolean {
        val toolMeta = tool.itemMeta ?: return false
        if (toolMeta.persistentDataContainer.has(runeNamespacedKey, PersistentDataType.STRING)) return false
        if (Enchantment.SILK_TOUCH in toolMeta.enchants) return false
        return true
    }
}