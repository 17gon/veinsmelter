package net.heptadecagon.testveinandsmelter.configs.libs

import org.spongepowered.configurate.CommentedConfigurationNode
import org.spongepowered.configurate.objectmapping.ConfigSerializable
import org.spongepowered.configurate.serialize.TypeSerializerCollection
import java.io.File
import kotlin.reflect.KClass
import kotlin.reflect.KMutableProperty
import kotlin.reflect.KMutableProperty1
import kotlin.reflect.full.declaredMemberProperties
import kotlin.reflect.full.findAnnotation
import kotlin.reflect.full.memberProperties
import kotlin.reflect.jvm.isAccessible
import kotlin.reflect.jvm.jvmName

@ConfigSerializable
open class ConfigHolder<T : ConfigHolder<T>>(
    @field:Transient @property:NotSerialize protected var _baseFilePath : File?,
    serializers: TypeSerializerCollection = TypeSerializerCollection.builder().build()
) {

    @NotSerialize
    val baseFilePath get() = _baseFilePath

    @Transient @NotSerialize
    lateinit var loader : ConfigLoader
    @Transient @NotSerialize
    var rootNode : CommentedConfigurationNode? = null

    init {
        @Suppress("LeakingThis")
        if (_baseFilePath != null) loader = ConfigLoader(_baseFilePath!!, serializers, this)
    }

    open fun onPostLoad() { }
    open fun setFieldsOnLoad(newConfig : T) { }

    fun loadAndSave() : T = load(true)

    fun load(save : Boolean) : T {
        validateEmptyConstructor()
        validateAnnotation()
        val config : T = loader.load(getGenericClass().java, save)
        config.loader = loader
        config._baseFilePath = _baseFilePath
        setFieldsOnLoad(config)
        return config
    }

    private fun validateAnnotation() {
        val clazz : KClass<T> = getGenericClass()
        val annotation : Class<*> = ConfigSerializable::class.java
        val containsConfigSerializableAnnotation : Boolean = clazz.annotations.any {
            it is ConfigSerializable
        }
        if (!containsConfigSerializableAnnotation)
            throw RuntimeException("class " + clazz.jvmName + " don`t have " + annotation.name + " annotations")
    }

    private fun validateEmptyConstructor() {
        val clazz : KClass<T> = getGenericClass()
        var emptyConstructorExist : Boolean = clazz.constructors.any { it.parameters.isEmpty() }
        //if (!emptyConstructorExist) emptyConstructorExist = clazz.declaredConstructors.any { it.parameterCount == 0 }
        if (!emptyConstructorExist)
            throw RuntimeException("class " + clazz.jvmName + " don`t have empty constructor")
    }

    @Suppress("unchecked_cast")
    fun setFields(other : T, onlyPublic : Boolean) {
        val clazz : KClass<T> = getGenericClass()
        val fields : MutableList<KMutableProperty1<T, Any>> = clazz.memberProperties
            .filter { it is KMutableProperty<*> }
            .map { it as KMutableProperty1<T, Any> }
            .toMutableList()
        if (!onlyPublic) fields.addAll(clazz.declaredMemberProperties
            .filter { it is KMutableProperty<*> }
            .map { it as KMutableProperty1<T, Any> }
            .onEach { field -> field.isAccessible = true })
        fields.stream()
            .filter { property ->
                property.findAnnotation<NotSerialize>() == null
            }
            .forEach {field ->
                try {
                    val otherObject : Any = field.get(other)
                    field.set(this as T, otherObject)
                } catch (e : Exception) {
                    throw RuntimeException(e)
                }
            }
    }

    fun reload() {
        setFields(load(false), false)
    }

    @Suppress("UNCHECKED_CAST")
    fun getGenericClass() : KClass<T> {
        return this::class as KClass<T>
    }

    fun save() {
        loader.save()
    }

}