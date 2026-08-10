package cn.autoforged.infinite_stack.networking;

import cn.autoforged.infinite_stack.InfiniteStackMod;
import cn.autoforged.infinite_stack.config.InfiniteStackConfig;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;

/**
 * 配置同步：客户端保存堆叠设置后，服务端更新配置并对玩家背包按新上限重组。
 */
public class ModNetworking {
    public static void register() {
        PayloadTypeRegistry.playC2S().register(ConfigSyncPayload.TYPE, ConfigSyncPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ConfigSyncPayload.TYPE, (payload, context) -> {
            // Fabric 保证此回调在服务端线程执行，可直接安全修改
            ServerPlayer player = context.player();
            // 更新服务端全局配置
            InfiniteStackConfig config = InfiniteStackMod.config();
            if (config == null) {
                config = InfiniteStackConfig.load();
            }
            config.setMaxStackSize(payload.maxStackSize());
            config.setStackEnchantedBooks(payload.stackEnchantedBooks());
            config.setStackPotions(payload.stackPotions());
            config.save();
            // 重组玩家背包
            rebalanceInventory(player, config);
        });
    }

    /** 对玩家背包按新上限重组：拆分超限堆叠，放不下的丢到地上。 */
    private static void rebalanceInventory(ServerPlayer player, InfiniteStackConfig config) {
        Inventory inv = player.getInventory();
        boolean changed = false;
        // 逐槽处理（0~35：热键+背包）
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            int effectiveMax = effectiveMaxFor(stack, config);
            if (stack.getCount() <= effectiveMax) {
                continue;
            }
            // 拆出超出 effectiveMax 的部分，尝试放入背包其他槽，放不下则丢弃
            int overflow = stack.getCount() - effectiveMax;
            stack.setCount(effectiveMax);
            // 若原来整组超出，剩余溢出量需要重新分配
            ItemStack toAdd = stack.copyWithCount(overflow);
            if (!inv.add(toAdd)) {
                player.drop(toAdd, false);
            }
            changed = true;
        }
        if (changed) {
            inv.setChanged();
            player.inventoryMenu.broadcastChanges();
        }
    }

    /** 计算某物品在当前配置下的有效堆叠上限。 */
    public static int effectiveMaxFor(ItemStack stack, InfiniteStackConfig config) {
        // 装备（有耐久）保持原样——但这里只处理已存在于背包的物品，装备 count 恒为 1 无需处理
        if (stack.is(Items.ENCHANTED_BOOK) && !config.stackEnchantedBooks()) {
            return 1;
        }
        if (stack.getItem() instanceof PotionItem && !config.stackPotions()) {
            return 1;
        }
        return config.getMaxStackSize();
    }
}
