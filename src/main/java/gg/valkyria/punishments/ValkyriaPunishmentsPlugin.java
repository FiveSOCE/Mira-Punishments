package gg.valkyria.punishments;

import java.nio.file.*;
import java.io.IOException;

public final class ValkyriaPunishmentsPlugin extends gg.mira.punishments.MiraPunishmentsPlugin {
    @Override public void onEnable() {
        Path target = getDataFolder().toPath();
        Path legacy = target.resolveSibling("MiraPunishments");
        Path marker = target.resolve(".legacy-migration-complete");
        try {
            if (!Files.exists(marker) && Files.isDirectory(legacy)) {
                Path sourceData = legacy.resolve("punishments.yml");
                Path destinationData = target.resolve("punishments.yml");
                if (Files.exists(sourceData) && Files.exists(destinationData)
                        && Files.mismatch(sourceData, destinationData) != -1L) {
                    throw new IOException("Conflicting punishment databases; reconcile them before starting the server");
                }
                try (var paths = Files.walk(legacy)) {
                    for (Path source : paths.toList()) {
                        Path destination = target.resolve(legacy.relativize(source));
                        if (Files.isSymbolicLink(source)) throw new IOException("Unexpected symbolic link in legacy data");
                        if (Files.isDirectory(source)) Files.createDirectories(destination);
                        else if (Files.isRegularFile(source) && !Files.exists(destination)) {
                            Files.createDirectories(destination.getParent());
                            Files.copy(source, destination);
                        }
                    }
                }
                Files.createDirectories(target);
                Files.writeString(marker, "Legacy files copied without overwriting.\n", StandardOpenOption.CREATE_NEW);
            }
            Path data = target.resolve("punishments.yml");
            if (Files.exists(data)) {
                var yaml = new org.bukkit.configuration.file.YamlConfiguration();
                yaml.load(data.toFile());
                if (yaml.contains("records") && !yaml.isConfigurationSection("records")) {
                    throw new IOException("Invalid punishment records section");
                }
            }
        } catch (IOException | org.bukkit.configuration.InvalidConfigurationException ex) {
            getLogger().severe("Punishment data migration failed; stopping server to prevent moderation bypass: " + ex.getMessage());
            getServer().shutdown();
            return;
        }
        super.onEnable();
    }
}
