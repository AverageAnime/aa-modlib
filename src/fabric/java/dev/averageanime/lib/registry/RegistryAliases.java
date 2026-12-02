package dev.averageanime.lib.registry;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;

/**
 * Points ids a mod no longer registers at the ones that replaced them, so saved worlds load the new
 * entry in their place. {@code addAlias} is Fabric API's, injected onto {@link Registry}; the NeoForge
 * copy has the same signature over NeoForge's own.
 */
public final class RegistryAliases {

    private RegistryAliases() {}

    /**
     * Call during registration, before the registry freezes, and only for targets that were actually
     * registered -- an alias to an absent id resolves to nothing rather than failing.
     *
     * @param renames old path to new path, both under {@code namespace}
     */
    public static <T> void alias(Registry<T> registry, String namespace, Map<String, String> renames) {
        renames.forEach((from, to) -> registry.addAlias(
                ResourceLocation.fromNamespaceAndPath(namespace, from),
                ResourceLocation.fromNamespaceAndPath(namespace, to)));
    }
}
