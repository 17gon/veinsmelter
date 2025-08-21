package net.heptadecagon.testveinandsmelter.events

import net.heptadecagon.testveinandsmelter.features.Smelter
import net.heptadecagon.testveinandsmelter.features.VeinMainer
import net.heptadecagon.testveinandsmelter.tools.PluginData
import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.inventory.PrepareAnvilEvent
import org.bukkit.event.world.LootGenerateEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.Damageable
import java.util.concurrent.ThreadLocalRandom

class EventListener: Listener {
    private val veinMainer = VeinMainer()
    private val smelter = Smelter()
    private val config = PluginData.config
    private val runeEnchantment = PluginData.runeEnchantment


    @EventHandler
    fun onBreak(event: BlockBreakEvent) {
        val player: Player = event.player
        val block: Block = event.block

        if (!event.isDropItems) return

        val tool: ItemStack = player.inventory.itemInMainHand

        if (tool.type.isAir) return
        if (tool.type.maxDurability < 0 || tool.itemMeta !is Damageable) return

        if (!runeEnchantment.hasItemRune(tool)) return

        if (!veinMainer.checkBlock(block)) return

        val blocks = if (config.veinMiner) { veinMainer.getSameType(block) } else listOf(block)

        if (config.autoSmelter) {
            val world = block.world
            val location = block.location
            smelterStuff(blocks, tool).forEach { world.dropItemNaturally(location, it) }
        }


        if (config.veinMiner) event.isDropItems = false; veinMinerStuff(player, blocks, tool)
    }

    @EventHandler
    fun onAnvilFire(event: PrepareAnvilEvent) {
        val inventory = event.inventory
        val tool = inventory.getItem(0)
        val book = inventory.getItem(1)

        if (tool == null || book == null) return

        if (runeEnchantment.hasItemRune(book)) {
            if (!runeEnchantment.checkIfToolCanEnchanted(tool)) return
            if (!checkForPickaxe(tool)) return

            event.result  = runeEnchantment.enchantTool(tool.clone())
        }
    }

    @EventHandler
    fun onLootGen(event: LootGenerateEvent) {
        val key = event.lootTable.key.toString()

        //better if we move this into list aka spawnIn
        if (key == "minecraft:chests/simple_dungeon" ||
            key == "minecraft:chests/nether_bridge") {
            val customItem: ItemStack = runeEnchantment.getRune()

            val rng = ThreadLocalRandom.current() //RNG like Math.random()
            if (rng.nextDouble(0.0, 100.0) < config.runeRarity) {
                //rng in range 0.0 - 100.0 so there runeRarity in x%
                event.loot.add(customItem)
            }
        }
    }

    private fun veinMinerStuff(player: Player, blocks: List<Block>, tool: ItemStack) {
        val postTool: ItemStack = veinMainer.processBlocks(blocks, tool)//break block and count tool usage
        player.inventory.setItemInMainHand(postTool)//damage tool
    }

    private fun smelterStuff(blocks: List<Block>, tool: ItemStack): List<ItemStack> {
        val drops: List<ItemStack> = blocks.flatMap{ it.getDrops(tool) }//get drops, silk touch or if tool have luch on
        val toDrop: MutableList<ItemStack> = mutableListOf()

        for (ore: ItemStack in drops) {//each drop
            if (smelter.checkIsSmelting(ore)) {//check if drop fit in furnace as ore
                val smelted = ItemStack(smelter.smelt(ore), ore.amount)//smelt but i not drop xp for this
                toDrop.add(smelted)
            } else toDrop.add(ore)//or just add out
        }
        return toDrop
    }

    private fun checkForPickaxe(tool: ItemStack): Boolean {
        //in if else statment it looks much worse
        return when (tool.type) {
            Material.NETHERITE_PICKAXE,
            Material.DIAMOND_PICKAXE,
            Material.IRON_PICKAXE,
            Material.GOLDEN_PICKAXE,
            Material.STONE_PICKAXE,
            Material.WOODEN_PICKAXE -> true
            else -> false
        }
    }
}