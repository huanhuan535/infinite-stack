package cn.autoforged.infinite_stack.networking;

import cn.autoforged.infinite_stack.InfiniteStackMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * 客户端 -> 服务端：告知堆叠配置已更改，并请求对玩家背包按新上限重组。
 *
 * @param maxStackSize      新的堆叠上限（1~131071）
 * @param stackEnchantedBooks 附魔书是否堆叠
 * @param stackPotions        药水是否堆叠
 */
public record ConfigSyncPayload(int maxStackSize,
                                boolean stackEnchantedBooks,
                                boolean stackPotions) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ConfigSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(InfiniteStackMod.id("config_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ConfigSyncPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    ConfigSyncPayload::maxStackSize,
                    ByteBufCodecs.BOOL,
                    ConfigSyncPayload::stackEnchantedBooks,
                    ByteBufCodecs.BOOL,
                    ConfigSyncPayload::stackPotions,
                    ConfigSyncPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
