package dev.mrmulle.waxedup;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

record WaxedUpConfig(boolean alwaysEnableCraftingTableRecipes, int waxMaxUse, int oxiMaxUse) {
    private static final String CRAFTING = "alwaysEnableCraftingTableRecipes";
    private static final String WAX_USES = "waxMaxUse";
    private static final String OXI_USES = "oxiMaxUse";
    private static final int DEFAULT_USES = 128;

    static WaxedUpConfig load() {
        Path config = FabricLoader.getInstance().getConfigDir().resolve("waxedup.properties");
        Properties values = new Properties();
        try {
            if (Files.notExists(config)) {
                values.setProperty(CRAFTING, "false");
                values.setProperty(WAX_USES, String.valueOf(DEFAULT_USES));
                values.setProperty(OXI_USES, String.valueOf(DEFAULT_USES));
                Files.createDirectories(config.getParent());
                try (var writer = Files.newBufferedWriter(config)) {
                    values.store(writer, "Create: Waxed Up");
                }
            } else {
                try (var reader = Files.newBufferedReader(config)) {
                    values.load(reader);
                }
            }
        } catch (IOException | IllegalArgumentException failure) {
            LoggerFactory.getLogger(WaxedUp.MOD_ID).warn("Could not load {}", config, failure);
        }
        return new WaxedUpConfig(Boolean.parseBoolean(values.getProperty(CRAFTING)),
                uses(values, WAX_USES), uses(values, OXI_USES));
    }

    private static int uses(Properties values, String key) {
        try {
            return Math.max(1, Integer.parseInt(values.getProperty(key, String.valueOf(DEFAULT_USES)).trim()));
        } catch (NumberFormatException ignored) {
            return DEFAULT_USES;
        }
    }
}
