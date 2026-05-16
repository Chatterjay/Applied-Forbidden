package org.chatterjay.applied_forbidden;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class StructureConfig {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static List<StructureBlueprint> structures = Collections.emptyList();
    private static boolean loaded = false;

    private StructureConfig() {}

    /**
     * Returns the list of loaded structure blueprints.
     */
    public static List<StructureBlueprint> getStructures() {
        if (!loaded) {
            load();
        }
        return structures;
    }

    /**
     * Invalidates the cache so the next call to getStructures() re-reads the file.
     */
    public static void invalidateCache() {
        loaded = false;
    }

    /**
     * Loads structures from the config JSON file.
     */
    private static void load() {
        loaded = true;
        Path configDir = FMLPaths.GAMEDIR.get().resolve("config").resolve(Applied_forbidden.MODID);
        Path configFile = configDir.resolve("structures.json");

        if (!Files.exists(configFile)) {
            // Copy bundled default to config directory
            try (InputStream in = StructureConfig.class.getClassLoader()
                    .getResourceAsStream("config/" + Applied_forbidden.MODID + "/structures.json")) {
                if (in != null) {
                    Files.createDirectories(configDir);
                    Files.copy(in, configFile, StandardCopyOption.REPLACE_EXISTING);
                    LOGGER.info("Copied default structures.json to {}", configFile);
                } else {
                    LOGGER.warn("Bundled structures.json not found, using empty list");
                    structures = Collections.emptyList();
                    return;
                }
            } catch (Exception e) {
                LOGGER.error("Failed to copy default structures.json", e);
                structures = Collections.emptyList();
                return;
            }
        }

        try {
            String json = Files.readString(configFile);
            JsonArray array = GSON.fromJson(json, JsonArray.class);
            if (array == null) {
                structures = Collections.emptyList();
                return;
            }

            List<StructureBlueprint> result = new ArrayList<>();
            List<String> defaultTrigger = List.of("forbidden_arcanus:gilded_chiseled_polished_darkstone");
            for (JsonElement elem : array) {
                JsonObject obj = elem.getAsJsonObject();
                String name = obj.get("name").getAsString();
                int[] start = jsonArrayToInt(obj.get("offsetStart").getAsJsonArray());
                int[] end = jsonArrayToInt(obj.get("offsetEnd").getAsJsonArray());
                List<String> palette = new ArrayList<>();
                for (JsonElement p : obj.getAsJsonArray("palette")) {
                    palette.add(p.getAsString());
                }
                JsonArray blocksArray = obj.getAsJsonArray("blocks");
                int[] blocks = new int[blocksArray.size()];
                for (int i = 0; i < blocksArray.size(); i++) {
                    blocks[i] = blocksArray.get(i).getAsInt();
                }
                List<String> trigger = defaultTrigger;
                if (obj.has("trigger") && obj.get("trigger").isJsonArray()) {
                    trigger = new ArrayList<>();
                    for (JsonElement t : obj.getAsJsonArray("trigger")) {
                        trigger.add(t.getAsString());
                    }
                }
                int[] anchor = null;
                if (obj.has("anchor") && obj.get("anchor").isJsonArray()) {
                    anchor = jsonArrayToInt(obj.getAsJsonArray("anchor"));
                }
                result.add(new StructureBlueprint(name, start, end, palette, blocks, trigger, anchor));
            }
            structures = result;
            LOGGER.info("Loaded {} structure(s) from {}", structures.size(), configFile);
        } catch (Exception e) {
            LOGGER.error("Failed to load structures.json", e);
            structures = Collections.emptyList();
        }
    }

    private static int[] jsonArrayToInt(JsonArray arr) {
        return new int[]{arr.get(0).getAsInt(), arr.get(1).getAsInt(), arr.get(2).getAsInt()};
    }
}
