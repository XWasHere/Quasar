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
     * Tags
     */
    protected val tags = HashMap<NamespacedKey, MutableCollection<NamespacedKey>>()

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

    override fun appendTag(tag: NamespacedKey, key: NamespacedKey) {
        if (frozen)
            throw IllegalStateException("Attempted to register to a frozen registry")

        if (tag !in tags) {
            tags[tag] = hashSetOf(key)
        } else {
            tags[tag]!!.add(key)
        }
    }

    override fun appendTag(tag: NamespacedKey, keys: Iterable<NamespacedKey>) {
        if (frozen)
            throw IllegalStateException("Attempted to register to a frozen registry")

        if (tag !in tags) {
            tags[tag] = keys.toHashSet()
        } else {
            tags[tag]!!.addAll(keys)
        }
    }

    override fun replaceTag(tag: NamespacedKey, keys: Iterable<NamespacedKey>) {
        if (frozen)
            throw IllegalStateException("Attempted to register to a frozen registry")

        if (tag !in tags) {
            tags[tag] = keys.toHashSet()
        } else {
            tags[tag]!!.clear()
            tags[tag]!!.addAll(keys)
        }
    }

    override fun getTagFlatOrNull(key: NamespacedKey): Collection<NamespacedKey>? {
        return tags[key]
    }

    override fun checkTag(tag: NamespacedKey, key: NamespacedKey): Boolean {
        return key in (tags[tag] ?: return false)
    }

    override fun contains(key: NamespacedKey): Boolean {
        return data.contains(key)
    }

    override fun iterator(): Iterator<Pair<NamespacedKey, TValue>> {
        return CustomRegistryIteratorLow(this.data.iterator());
    }

    override fun keyIterator(): Iterator<NamespacedKey> {
        return data.keys.iterator()
    }

    override fun valueIterator(): Iterator<TValue> {
        return data.values.iterator()
    }

    override fun tagIterator(): Iterator<Pair<NamespacedKey, Collection<NamespacedKey>>> {
        return CustomRegistryIteratorLow(this.tags.iterator())
    }

    override fun freeze() {
        frozen = true
    }

    private class CustomRegistryIteratorLow<TIterates>(val iterator: Iterator<Map.Entry<NamespacedKey, TIterates>>) : Iterator<Pair<NamespacedKey, TIterates>> {
        override fun next(): Pair<NamespacedKey, TIterates> = iterator.next().toPair()
        override fun hasNext(): Boolean = iterator.hasNext()
    }
}
