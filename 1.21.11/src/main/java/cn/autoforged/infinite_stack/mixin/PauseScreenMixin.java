package cn.autoforged.infinite_stack.mixin;

import cn.autoforged.infinite_stack.client.StackSettingsScreen;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在 ESC 暂停菜单中添加「堆叠设置」按钮，点击打开 {@link StackSettingsScreen}。
 * 使用 MixinExtras 的 {@link Local} 捕获 createPauseMenu 中的 rowHelper 局部变量。
 */
@Mixin(PauseScreen.class)
public abstract class PauseScreenMixin {
    @Inject(
            method = "createPauseMenu",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/layouts/GridLayout;arrangeElements()V")
    )
    private void addStackSettingsButton(CallbackInfo ci,
                                        @Local GridLayout gridLayout,
                                        @Local GridLayout.RowHelper rowHelper) {
        rowHelper.addChild(
                Button.builder(
                        Component.literal("堆叠设置"),
                        button -> Minecraft.getInstance().setScreen(new StackSettingsScreen())
                ).width(204).build(),
                2,
                gridLayout.newCellSettings().paddingTop(4)
        );
    }
}
