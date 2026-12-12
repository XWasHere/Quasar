package net.quasarmc.quasar.api.registration

import net.quasarmc.quasar.api.registration.events.RegistrationEvent
import net.quasarmc.quasar.api.registration.registries.CustomRegistryRegistry
import org.bukkit.NamespacedKey
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener

/**
 * Helper class that automatically loads hardcoded data into a registry on registry reloads.
 */
class HardcodedCustomRegistryLoader<TValue>(private val registry: NamespacedKey) : Listener {
    constructor(registry: ICustomRegistry<TValue>) : this(registry.key)

    /**
     * Data that will be loaded into the custom registry.
     */
    private val plan = HashMap<NamespacedKey, Plan<TValue, out TValue>>()

    /**
     * Tags that will be loaded into the custom registry
     */
    private val tagPlan = HashMap<NamespacedKey, TagPlan>()

    /**
     * Add a new provider to register data for.
     *
     * @param identifier The identifier to use for the registered object.
     * @param provider   A function to provide the object to register on registry reloads.
     */
    fun <TTrue : TValue> register(identifier: NamespacedKey, provider: () -> TTrue): HardcodedCustomResourcePointer<TValue, TTrue> {
        val pointer = HardcodedCustomResourcePointer<TValue, TTrue>(CustomResourceKey(registry, identifier));

        plan[identifier] = Plan(provider, pointer);

        return pointer;
    }

    /**
     * Add a new provider to append to a tag with
     *
     * @param tag      The tag to append to
     * @param provider A provider with the values to append
     */
    fun appendTag(tag: NamespacedKey, provider: () -> Iterable<NamespacedKey>): CustomTagPointer<TValue> {
        if (tag !in tagPlan)
            tagPlan[tag] = TagPlan(CustomResourceKey(this.registry, tag))
        val plan = tagPlan[tag]!!

        plan.providers.add(provider)

        return CustomTagPointer(plan.key)
    }

    /**
     * Add a new provider to replace to a tag with
     *
     * @param tag      The tag to append to
     * @param provider A provider with the values to replace
     */
    fun replaceTag(tag: NamespacedKey, provider: (() -> Iterable<NamespacedKey>)? = null): CustomTagPointer<TValue> {
        if (tag !in tagPlan)
            tagPlan[tag] = TagPlan(CustomResourceKey(this.registry, tag))
        val plan = tagPlan[tag]!!

        plan.replace = true
        if (provider != null)
            plan.providers.add(provider)

        return CustomTagPointer(plan.key)
    }

    @EventHandler
    private fun onRegister(ev: RegistrationEvent) {
        ev.registerBase<TValue>(registry) { registry ->
            for ((identifier, value) in plan)
                registry.register(identifier, value.run())

            for ((tag, plan) in tagPlan)
                plan.run()
        }
    }

    /**
     * In order to ensure that run always contains the type that the provider provides (and to satisfy the type checker),
     * we keep them together in a class so that they're always correct.
     */
    private data class Plan<TPBase, TPValue : TPBase>(val provider: () -> TPValue, val pointer: HardcodedCustomResourcePointer<TPBase, TPValue>) {
        fun run(): TPValue {
            val value = provider()
            pointer.update(value)
            return value;
        }
    }

    /**
     * A single tag to append to/replace
     */
    private data class TagPlan(
        val key: CustomResourceKey<Collection<NamespacedKey>>,
        val providers: ArrayList<() -> Iterable<NamespacedKey>> = ArrayList(),
        var replace: Boolean = false,
    ) {
        fun run() {
            val registry = CustomRegistryRegistry[key.registry];

            if (replace)
                registry.replaceTag(key.identifier, listOf())
            for (provider in providers)
                registry.appendTag(key.identifier, provider())
        }
    }
}
