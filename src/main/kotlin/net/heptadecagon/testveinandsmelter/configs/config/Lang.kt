package net.heptadecagon.testveinandsmelter.configs.config

import net.heptadecagon.testveinandsmelter.configs.libs.ConfigHolder
import net.heptadecagon.testveinandsmelter.configs.libs.RawComponent
import org.spongepowered.configurate.objectmapping.ConfigSerializable
import java.io.File

@ConfigSerializable
class Lang(_baseFilePath: File?): ConfigHolder<Lang>(_baseFilePath), ILang {

    private constructor(): this(null)

    override val enchantmentUserName: RawComponent = RawComponent("Rune: VeinSmelt")

    override val runeGivenSuccessful: RawComponent = RawComponent(
        "<green><bold>Rune %type% given successfully</bold></green>")
    override val runeTypeNotExists: RawComponent = RawComponent(
        "<red><italic>❌ Rune type %type% didn't exists</italic></red>")
    override val playerNotFind: RawComponent = RawComponent(
        "<gold><underlined>⚠ Player didn't find</underlined></gold>")
    override val playerRecivedRune: RawComponent = RawComponent(
        "<aqua><bold>✨ You received a %type% rune!</bold></aqua>")

    override val enchantmentLore: List<RawComponent> = listOf(
        RawComponent("Ancient Rune infused with smelting power...")
    )
}