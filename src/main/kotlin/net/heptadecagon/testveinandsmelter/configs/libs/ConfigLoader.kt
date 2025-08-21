package net.heptadecagon.testveinandsmelter.configs.libs

import org.spongepowered.configurate.CommentedConfigurationNode
import org.spongepowered.configurate.ConfigurateException
import org.spongepowered.configurate.kotlin.objectMapperFactory
import org.spongepowered.configurate.serialize.TypeSerializerCollection
import org.spongepowered.configurate.yaml.NodeStyle
import org.spongepowered.configurate.yaml.YamlConfigurationLoader
import java.io.File
import java.lang.RuntimeException
import java.util.*


class ConfigLoader(
    private val baseFilePath : File,
    private val serializers : TypeSerializerCollection,
    private var config : ConfigHolder<*>
) {

    fun <T : ConfigHolder<T>> load(type : Class<T>) : T {
        return load(type, true)
    }

    fun <T : ConfigHolder<T>> load(type : Class<T>, save : Boolean) : T {
        try {
            val loader : YamlConfigurationLoader = getLoader()
            val node : CommentedConfigurationNode = loader.load()
            val config : T? = node.get(type)
            Objects.requireNonNull(config)
            config!!.rootNode = node
            config.onPostLoad()
            this.config = config
            if (save) {
                node.set(type, config)

                try {
                    loader.save(node)
                } catch (e : ConfigurateException) {
                    e.printStackTrace()
                }
            }
            return config
        } catch (e : Exception) {
            throw RuntimeException(e)
        }
    }

    fun save() {
        try {
            val loader : YamlConfigurationLoader = getLoader()
            val node : CommentedConfigurationNode = loader.load()
            node.set(config)
            loader.save(node)
        } catch (e : Exception) {
            e.printStackTrace()
        }
    }

    private fun getLoader() : YamlConfigurationLoader {
        val builder : YamlConfigurationLoader.Builder = YamlConfigurationLoader.builder()
            .indent(2)
            .nodeStyle(NodeStyle.BLOCK)
            .file(baseFilePath)
        builder.defaultOptions { opts ->
            opts.serializers { builder ->
                builder.registerAnnotatedObjects(objectMapperFactory())
                builder.registerAll(serializers)
            }
        }
        return builder.build()
    }

}