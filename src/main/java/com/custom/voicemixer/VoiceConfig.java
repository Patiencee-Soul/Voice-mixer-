package com.custom.voicemixer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

public class VoiceConfig {
    public boolean enabled = true;
    public float pitch = 1.0f;       // 0.50 .. 2.00
    public float softness = 0.0f;    // 0.0 .. 1.0
    public float warmth = 0.0f;      // 0.0 .. 1.0
    public float smoothness = 0.0f;  // 0.0 .. 1.0
    public float drive = 0.0f;       // 0.0 .. 1.0
    public float robot = 0.0f;       // 0.0 .. 1.0
    public float echo = 0.0f;        // 0.0 .. 1.0
    public float volume = 1.0f;      // 0.50 .. 2.00

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File FILE = new File(FabricLoader.getInstance().getConfigDir().toFile(), "svc_voice_mixer.json");

    public static VoiceConfig load() {
        if (FILE.exists()) {
            try (FileReader reader = new FileReader(FILE)) {
                VoiceConfig cfg = GSON.fromJson(reader, VoiceConfig.class);
                if (cfg != null) return cfg;
            } catch (Exception ignored) {}
        }
        return new VoiceConfig();
    }

    public void save() {
        try (FileWriter writer = new FileWriter(FILE)) {
            GSON.toJson(this, writer);
        } catch (Exception ignored) {}
    }

    public void reset() {
        pitch = 1.0f;
        softness = 0.0f;
        warmth = 0.0f;
        smoothness = 0.0f;
        drive = 0.0f;
        robot = 0.0f;
        echo = 0.0f;
        volume = 1.0f;
        save();
    }
}
