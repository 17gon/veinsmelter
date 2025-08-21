package net.heptadecagon.testveinandsmelter.features

import net.heptadecagon.testveinandsmelter.configs.config.IConfig
import net.heptadecagon.testveinandsmelter.tools.PluginData
import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.Damageable

class VeinMainer {
    private val config: IConfig = PluginData.config
    private val volumeOffsets: List<LitePos> = preCookShape()


    fun checkBlock(block: Block): Boolean {
        return checkBlock(block.type)
    }

    fun checkBlock(material: Material): Boolean {
        return material in config.listPerPickaxe
    }

    fun getSameType(block: Block): List<Block> {
        val material: Material = block.type
        val same: MutableList<Block> = mutableListOf()

        volumeOffsets.forEach { offset ->
            val shifted = offset.addToBlock(block)
            if (shifted.type == material) same.add(shifted)
        }

        return same
    }

    fun processBlocks(blocks: List<Block>, tool: ItemStack): ItemStack {
        var damage = 0
        blocks.forEach {
            if (config.autoSmelter) {//I call this feature!
                it.type = Material.AIR
            } else {
                it.breakNaturally(tool)
            }
            damage++
        }
        return damageTool(tool, damage)
    }

    private fun damageTool(tool: ItemStack, damage: Int): ItemStack {
        val meta = tool.itemMeta ?: return tool
        if (meta !is Damageable) return tool

        meta.damage = (meta.damage + damage).coerceAtLeast(0)
        tool.itemMeta = meta

        return tool
    }

    private fun preCookShape(): List<LitePos> {
        val cooked: MutableList<LitePos> = mutableListOf()
        val halfLength = config.length/2//half left and right create a centered box
        val halfHeight = config.height/2
        val halfWidth = config.width/2

        for (x in -halfLength..halfLength) {
            for (y in -halfHeight..halfHeight) {
                for (z in -halfWidth..halfWidth) {
                    val point = LitePos(x, y, z)
                    cooked.add(point)
                }
            }
        }
        return cooked
    }

    //Simple class to handle offsets
    class LitePos(private val x: Int, private val y: Int, private val z: Int) {
        fun addToBlock(block: Block): Block {
            return block.world.getBlockAt(block.x + x, block.y + y, block.z + z)
        }

        override fun toString(): String {
            return "x=$x, y=$y, z=$z"
        }
    }
}