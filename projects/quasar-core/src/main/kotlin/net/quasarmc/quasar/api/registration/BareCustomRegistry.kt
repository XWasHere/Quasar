package net.quasarmc.quasar.api.registration

import net.quasarmc.quasar.api.registration.exceptions.KeyAlreadyRegisteredException
import org.bukkit.NamespacedKey

/**
 * Bare minimum custom registry implementation, for use by the root registry.
 * Prefer SimpleCustomRegistry for normal registries.
 */
open class BareCustomRegistry<TValue>(
    override val key: NamespacedKey
) : ICustomRegistry<TValue> {
    /**
     * Registered values
     */
    protected val data = HashMap<NamespacedKey, TValue>();

    /**
     * Is the registry no longer accepting new values?
     */
    protected var frozen = false;

    override fun register(key: NamespacedKey, value: TValue) {
        if (data.contains(key))
            throw KeyAlreadyRegisteredException("Attempted to register already registered key \"${key}\"");

        if (frozen)
            throw IllegalStateException("Attempted to register to a frozen registry")

        data[key] = value;
    }

    override fun get(key: NamespacedKey): TValue {
        return data.getValue(key)
    }

    override fun getOrNull(key: NamespacedKey): TValue? {
        return data[key];
    }

    override fun contains(key: NamespacedKey): Boolean {
        return data.contains(key)
    }

    override fun iterator(): Iterator<Pair<NamespacedKey, TValue>> {
        return CustomRegistryIteratorLow();
    }

    override fun keyIterator(): Iterator<NamespacedKey> {
        return data.keys.iterator()
    }

    override fun valueIterator(): Iterator<TValue> {
        return data.values.iterator()
    }

    override fun freeze() {
        frozen = true
    }

    inner class CustomRegistryIteratorLow : Iterator<Pair<NamespacedKey, TValue>> {
        val iterator = data.iterator()

        override fun next(): Pair<NamespacedKey, TValue> = iterator.next().toPair()
        override fun hasNext(): Boolean = iterator.hasNext()
    }
}
