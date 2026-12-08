
package com.knightgost.sdh;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.*;
import java.nio.file.Path;
import java.util.*;

public class SDHConfig {

    public static final Set<String> HIGHLIGHTED_ITEMS = new HashSet<>();

    private static final Path CONFIG_FILE =
            FabricLoader.getInstance().getConfigDir()
                    .resolve("sdh_config.json");

    private static final Gson GSON =
            new GsonBuilder().setPrettyPrinting().create();

    public static void save() {
        try (Writer writer = new FileWriter(CONFIG_FILE.toFile())) {
            GSON.toJson(HIGHLIGHTED_ITEMS, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void load() {
        if (!CONFIG_FILE.toFile().exists()) return;

        try (Reader reader = new FileReader(CONFIG_FILE.toFile())) {
            List<String> ids = GSON.fromJson(
                    reader,
                    new TypeToken<List<String>>() {}.getType()
            );

            HIGHLIGHTED_ITEMS.clear();

            if (ids != null) {
                HIGHLIGHTED_ITEMS.addAll(ids);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static boolean shouldHighlight(String itemId) {
        return HIGHLIGHTED_ITEMS.contains(itemId);
    }
}
