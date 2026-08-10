package cn.autoforged.infinite_stack.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 无限堆叠模组配置（保存在 .minecraft/config/infinite_stack.json）。
 * 全局共享：maxStackSize（1~131071）与 附魔书/药水堆叠开关。
 */
public class InfiniteStackConfig {
    public static final int MIN_STACK = 1;
    public static final int MAX_STACK = 131071;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir().resolve("infinite_stack.json");

    private int maxStackSize = 9999;
    private boolean stackEnchantedBooks = true;
    private boolean stackPotions = true;

    public static InfiniteStackConfig load() {
        if (Files.exists(CONFIG_PATH)) {
            try (var reader = Files.newBufferedReader(CONFIG_PATH)) {
                InfiniteStackConfig config = GSON.fromJson(reader, InfiniteStackConfig.class);
                if (config != null) {
                    config.sanitize();
                    return config;
                }
            } catch (IOException | RuntimeException ignored) {
                // 配置文件损坏时回退默认值
            }
        }
        InfiniteStackConfig defaults = new InfiniteStackConfig();
        defaults.save();
        return defaults;
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (var writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException ignored) {
        }
    }

    private void sanitize() {
        this.maxStackSize = Math.max(MIN_STACK, Math.min(this.maxStackSize, MAX_STACK));
    }

    public int getMaxStackSize() {
        return Math.max(MIN_STACK, Math.min(this.maxStackSize, MAX_STACK));
    }

    public void setMaxStackSize(int maxStackSize) {
        this.maxStackSize = Math.max(MIN_STACK, Math.min(maxStackSize, MAX_STACK));
    }

    public boolean stackEnchantedBooks() {
        return this.stackEnchantedBooks;
    }

    public void setStackEnchantedBooks(boolean stackEnchantedBooks) {
        this.stackEnchantedBooks = stackEnchantedBooks;
    }

    public boolean stackPotions() {
        return this.stackPotions;
    }

    public void setStackPotions(boolean stackPotions) {
        this.stackPotions = stackPotions;
    }
}
