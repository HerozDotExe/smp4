package dev.hrz0.smp4.States;

import com.google.gson.Gson;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class StatesParser {
    private static final Gson gson = new Gson();

    public static String serialize(Object data) {
        return gson.toJson(data);
    }

    public static States deserialize(String src) {
        return gson.fromJson(src, States.class);
    }

    public static Path getStatesPath(JavaPlugin plugin) {
        return Paths.get(plugin.getDataPath().toString(), "states.yml");
    }

    public static void save(Path path, Object data) throws IOException {
        Files.writeString(path, serialize(data));
    }

    public static String load(Path path) throws IOException {
        return Files.readString(path);
    }
}