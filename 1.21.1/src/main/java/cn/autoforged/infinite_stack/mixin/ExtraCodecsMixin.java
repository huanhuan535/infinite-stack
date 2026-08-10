package cn.autoforged.infinite_stack.mixin;

import cn.autoforged.infinite_stack.config.InfiniteStackConfig;
import net.minecraft.util.ExtraCodecs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * 放宽 {@link ExtraCodecs#intRange(int, int)} 的上限参数：
 * 当调用形如 {@code intRange(1, 99)} 时，把 99 改为允许的最大堆叠上限 131071，
 * 从而允许 {@code DataComponents.MAX_STACK_SIZE} 与 {@code ItemStack} 数量
 * 序列化 / 存档 / 网络校验时接受大数值（原版限制 1~99）。
 * <p>
 * 注意：该 codec 在 {@code DataComponents.<clinit>}（游戏启动最早）即被求值，
 * 运行时不可变，因此必须放宽到固定的配置上限最大值，而非当前配置值。
 * 实际堆叠数量由 {@code ItemStack.getMaxStackSize()} 按运行时配置控制。
 */
@Mixin(ExtraCodecs.class)
public class ExtraCodecsMixin {
    @ModifyVariable(
            method = "intRange",
            at = @At("HEAD"),
            argsOnly = true,
            index = 1
    )
    private static int infiniteRangeMax(int j) {
        return j == 99 ? InfiniteStackConfig.MAX_STACK : j;
    }
}

