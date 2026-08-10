package cn.autoforged.infinite_stack.mixin;

import cn.autoforged.infinite_stack.InfiniteStackMod;
import cn.autoforged.infinite_stack.config.InfiniteStackConfig;
import net.minecraft.world.Container;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 将容器（箱子、合成网格、背包槽等）的单格堆叠上限提升到配置值，
 * 配合 {@link ItemStackMixin} 让槽位可以容纳大量物品。
 */
@Mixin(Container.class)
public interface ContainerMixin {
    @Inject(method = "getMaxStackSize", at = @At("RETURN"), cancellable = true)
    private void infiniteContainerStack(CallbackInfoReturnable<Integer> cir) {
        InfiniteStackConfig config = InfiniteStackMod.config();
        cir.setReturnValue(config != null ? config.getMaxStackSize() : InfiniteStackMod.DEFAULT_MAX_STACK);
    }
}
