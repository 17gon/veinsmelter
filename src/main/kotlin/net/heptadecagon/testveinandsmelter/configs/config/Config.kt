package net.heptadecagon.testveinandsmelter.configs.config

import net.heptadecagon.testveinandsmelter.configs.libs.ConfigHolder
import org.bukkit.Material
import org.spongepowered.configurate.objectmapping.ConfigSerializable
import java.io.File

@ConfigSerializable
class Config(_baseFilePath: File?): ConfigHolder<Config>(_baseFilePath), IConfig {

    private constructor(): this(null)

    override val veinMiner: Boolean = false
    override val autoSmelter: Boolean = true

    override val length = 3
    override val height = 3
    override val width = 3

    override val commandSet: String = "give"
    override val commandRemove: String = "remove"
    override val commandUpdate: String = "update"

    override val enchantmentSystemName: String = "vein_smelt"
    override val runeRarity: Double = 25.0

    override val runeCommandName: String = "rune"
    override val permissionGiveVeinSmelting: String = "rune.give"

    override val listPerPickaxe: List<Material> = listOf(
        Material.COAL_ORE,
        Material.DEEPSLATE_COAL_ORE,
        Material.IRON_ORE,
        Material.DEEPSLATE_IRON_ORE,
        Material.COPPER_ORE,
        Material.DEEPSLATE_COPPER_ORE,
        Material.REDSTONE_ORE,
        Material.DEEPSLATE_REDSTONE_ORE,
        Material.LAPIS_ORE,
        Material.DEEPSLATE_LAPIS_ORE,
        Material.GOLD_ORE,
        Material.DEEPSLATE_GOLD_ORE,
        Material.DIAMOND_ORE,
        Material.DEEPSLATE_DIAMOND_ORE
    )
}