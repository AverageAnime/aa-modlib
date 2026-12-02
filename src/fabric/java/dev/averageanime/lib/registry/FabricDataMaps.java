package dev.averageanime.lib.registry;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.fabric.api.registry.CompostingChanceRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class FabricDataMaps {
    private FabricDataMaps() {}

    private static final String COMPOSTABLES = "data/neoforge/data_maps/item/compostables.json";

    /**
     * Call after the mod's items are registered.
     *
     * <p>The file is read from the mod's own container, never the classpath, where every jar shipping the
     * same data-map path would compete. A {@code #tag} key registers the tag; an item id that is not
     * registered (a disabled or foreign item) is skipped. NeoForge's {@code replace} and {@code remove}
     * have no Fabric meaning and are ignored.
     *
     * @return the number of entries registered; 0 when the mod ships no compostables map
     * @throws IllegalStateException if the file exists but cannot be read
     */
    public static int registerCompostables(String modId) {
        Optional<Path> file = FabricLoader.getInstance().getModContainer(modId)
                .flatMap(container -> container.findPath(COMPOSTABLES));
        if (file.isEmpty()) return 0;
        JsonObject values;
        try (Reader reader = Files.newBufferedReader(file.get())) {
            values = JsonParser.parseReader(reader).getAsJsonObject().getAsJsonObject("values");
        } catch (IOException | RuntimeException e) {
            throw new IllegalStateException("Unreadable " + COMPOSTABLES + " in " + modId, e);
        }
        if (values == null) return 0;
        int registered = 0;
        for (Map.Entry<String, JsonElement> entry : values.entrySet()) {
            float chance = entry.getValue().getAsJsonObject().get("chance").getAsFloat();
            String key = entry.getKey();
            if (key.startsWith("#")) {
                CompostingChanceRegistry.INSTANCE.add(
                        TagKey.create(Registries.ITEM, ResourceLocation.parse(key.substring(1))), chance);
                registered++;
                continue;
            }
            Optional<Item> item = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(key));
            if (item.isPresent()) {
                CompostingChanceRegistry.INSTANCE.add(item.get(), chance);
                registered++;
            }
        }
        return registered;
    }
}
