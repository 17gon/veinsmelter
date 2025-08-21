package net.heptadecagon.testveinandsmelter.configs.config

import net.heptadecagon.testveinandsmelter.configs.libs.RawComponent

interface ILang {
    val enchantmentUserName: RawComponent

    val runeGivenSuccessful: RawComponent
    val runeTypeNotExists: RawComponent
    val playerNotFind: RawComponent
    val playerRecivedRune: RawComponent

    val enchantmentLore: List<RawComponent>
}