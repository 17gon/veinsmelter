package net.heptadecagon.testveinandsmelter.features

import net.heptadecagon.testveinandsmelter.configs.config.IConfig
import net.heptadecagon.testveinandsmelter.tools.PluginData
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.inventory.FurnaceRecipe
import org.bukkit.inventory.ItemStack

class Smelter {
    private val config: IConfig = PluginData.config
    private val mapOfSmeltingPair: Map<Material, Material> = bakeMap()//input is key, output are value

    fun checkIsSmelting(item: ItemStack): Boolean {
        return mapOfSmeltingPair.containsKey(item.type)
    }

    fun smelt(item: ItemStack): Material {
        return mapOfSmeltingPair[item.type]!!
    }

    private fun bakeMap(): Map<Material, Material> {
        val map: MutableMap<Material, Material> = mutableMapOf()
        val list = config.listPerPickaxe
        val testBlock = Bukkit.getWorlds()[0].getBlockAt(0,0,0)
        val testBlockType = testBlock.type

        val blocks = list.flatMap {
            testBlock.type = it//her we set a type of block
            testBlock.getDrops(//here we get a drops from block, we assume there are no silk touch
                    ItemStack(Material.NETHERITE_PICKAXE, 1)
                ).map { item -> item.type }//here we get a material of drop
        }
        testBlock.type = testBlockType

        blocks.forEach { ore: Material ->
            val result: Material = getSmeltingResult(ore)?: return@forEach
            map[ore] = result
        }

        return map
    }

    private fun getSmeltingResult(ore: Material): Material? {
        val iterator = Bukkit.recipeIterator()
        while (iterator.hasNext()) {
            val recipe = iterator.next()

            if (recipe is FurnaceRecipe) {
                if (recipe.input.type == ore) {
                    return recipe.result.clone().type
                }
            }
        }
        return null
    }
}