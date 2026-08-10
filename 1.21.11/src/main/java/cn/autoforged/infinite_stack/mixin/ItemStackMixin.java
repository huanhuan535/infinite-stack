package cn.autoforged.infinite_stack.mixin;

import cn.autoforged.infinite_stack.InfiniteStackMod;
import cn.autoforged.infinite_stack.config.InfiniteStackConfig;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 将可堆叠物品的堆叠上限提升到配置值（默认 9999，1~131071）。
 * 装备（含 MAX_DAMAGE 组件）保持原样；附魔书/药水可按配置开关。
 */
@Mixin(ItemStack.class)
public class ItemStackMixin {
    @Inject(method = "getMaxStackSize", at = @At("RETURN"), cancellable = true)
    private void infiniteStackSize(CallbackInfoReturnable<Integer> cir) {
        ItemStack self = (ItemStack) (Object) this;
        InfiniteStackConfig config = InfiniteStackMod.config();
        // 配置尚未加载（极端时序）时用默认值
        if (config == null) {
            cir.setReturnValue(InfiniteStackMod.DEFAULT_MAX_STACK);
            return;
        }
        // 装备（有耐久）保持原堆叠上限
        if (self.has(DataComponents.MAX_DAMAGE)) {
            return;
        }
        // 附魔书堆叠开关
        if (self.is(Items.ENCHANTED_BOOK) && !config.stackEnchantedBooks()) {
            return;
        }
        // 药水堆叠开关（普通/喷溅/滞留药水都是 PotionItem 子类）
        if (self.getItem() instanceof PotionItem && !config.stackPotions()) {
            return;
        }
        cir.setReturnValue(config.getMaxStackSize());
    }
}
