package net.heptadecagon.testveinandsmelter.configs.libs

import net.kyori.adventure.audience.Audience
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.MiniMessage
import org.bukkit.Bukkit
import org.spongepowered.configurate.objectmapping.ConfigSerializable
import org.spongepowered.configurate.objectmapping.meta.Setting


@ConfigSerializable
class RawComponent(
    @Setting(nodeFromParent = true)
    private var raw: List<String>
) {

    constructor(vararg rawArg: String) : this(rawArg.toList())

    private constructor() : this(listOf())


    val bake: Component
        get() {
            var message: Component = Component.empty()
            raw.forEachIndexed { i, line ->
                message = message.append(MINI_MESSAGE.deserialize(line))
                if (i + 1 < raw.size) message = message.append(Component.newline())
            }
            return message
        }

    fun replaceText(placeholder: String, text: String): RawComponent {
        return RawComponent(
            raw.map { messageLine: String ->
                messageLine.replace(
                    placeholder, text
                )
            }.toList()
        )
    }

    fun replaceText(placeholder: String, text: Component): RawComponent {
        return replaceText(placeholder, MINI_MESSAGE.serialize(text))
    }

    fun replaceText(placeholder: String, text: RawComponent): RawComponent {
        return replaceText(placeholder, text.bake)
    }

    fun replaceText(placeholder: String, obj: Any): RawComponent {
        return replaceText(placeholder, obj.toString())
    }

    fun send(audience: Audience) {
        audience.sendMessage(bake)
    }

    fun send() {
        val msg : Component = bake;
        Bukkit.broadcast(msg)
    }

    fun <T : Audience> send(listOfAudience: List<T>) {
        val msg : Component = bake;
        listOfAudience.forEach { it.sendMessage(msg) }
    }

    companion object {
        private val MINI_MESSAGE: MiniMessage = MiniMessage.miniMessage()
    }

}