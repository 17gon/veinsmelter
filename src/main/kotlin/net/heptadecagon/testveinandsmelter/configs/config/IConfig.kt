package net.heptadecagon.testveinandsmelter.configs.config

import org.bukkit.Material


interface IConfig {

    val veinMiner: Boolean
    val autoSmelter: Boolean

    val length: Int
    val height: Int
    val width: Int

    val enchantmentSystemName: String
    val runeRarity: Double

    val commandSet: String
    val commandRemove: String
    val commandUpdate: String

    val runeCommandName: String
    val permissionGiveVeinSmelting: String

    val listPerPickaxe: List<Material>
}