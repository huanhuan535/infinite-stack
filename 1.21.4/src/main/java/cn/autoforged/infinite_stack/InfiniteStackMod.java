package cn.autoforged.infinite_stack;

import cn.autoforged.infinite_stack.config.InfiniteStackConfig;
import cn.autoforged.infinite_stack.guide.GuideBook;
import cn.autoforged.infinite_stack.guide.GuideBookSavedData;
import cn.autoforged.infinite_stack.networking.ModNetworking;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InfiniteStackMod implements ModInitializer {
    public static final String MOD_ID = "infinite_stack";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    /** 默认堆叠上限。 */
    public static final int DEFAULT_MAX_STACK = 9999;

    private static InfiniteStackConfig config;

    public static InfiniteStackConfig config() {
        return config;
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        config = InfiniteStackConfig.load();
        registerGuideOnFirstJoin();
        ModNetworking.register();
        LOGGER.info("Infinite Stack initialized. maxStack={}, stackBooks={}, stackPotions={}",
                config.getMaxStackSize(), config.stackEnchantedBooks(), config.stackPotions());
    }

    /** 每个玩家第一次进入游戏时赠送一本《无限堆叠模组使用指南》。 */
    private static void registerGuideOnFirstJoin() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.player;
            if (player == null) {
                return;
            }
            GuideBookSavedData data = GuideBookSavedData.get(server);
            if (data.hasReceived(player.getUUID())) {
                return;
            }
            ItemStack book = GuideBook.create();
            if (!player.getInventory().add(book)) {
                player.drop(book, false);
            }
            data.markReceived(player.getUUID());
        });
    }
}
