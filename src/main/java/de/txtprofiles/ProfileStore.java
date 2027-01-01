package de.txtprofiles;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.repository.PackRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public class ProfileStore {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("txtprofiles.json");
    public static final LinkedHashMap<String, List<String>> PROFILES = load();

    private static LinkedHashMap<String, List<String>> load() {
        try {
            if (Files.exists(FILE)) {
                LinkedHashMap<String, List<String>> data = new Gson().fromJson(Files.readString(FILE),
                        new TypeToken<LinkedHashMap<String, List<String>>>() {}.getType());
                if (data != null) return data;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new LinkedHashMap<>();
    }

    public static void save() {
        try {
            Files.writeString(FILE, new Gson().toJson(PROFILES));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void apply(String name) {
        Minecraft mc = Minecraft.getInstance();
        PackRepository repo = mc.getResourcePackRepository();
        repo.reload();
        // Pflicht-Packs (z. B. Vanilla) bleiben aktiv
        List<String> ids = new ArrayList<>(PROFILES.get(name));
        repo.setSelected(ids);
        // speichert die Auswahl und laedt die Texturen neu
        mc.options.updateResourcePacks(repo);
    }
}
