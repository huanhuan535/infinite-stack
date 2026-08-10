package cn.autoforged.infinite_stack.client;

import cn.autoforged.infinite_stack.InfiniteStackMod;
import cn.autoforged.infinite_stack.config.InfiniteStackConfig;
import cn.autoforged.infinite_stack.networking.ConfigSyncPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * 「堆叠设置」界面：自定义堆叠数量（1~131071），开关附魔书/药水堆叠。
 * 修改后写入全局配置并即时生效。
 */
public class StackSettingsScreen extends Screen {
    private static final Component TITLE = Component.literal("堆叠设置");
    private static final Component STACK_LABEL = Component.literal("堆叠数量 (1~131071)");

    private final InfiniteStackConfig config;
    private EditBox stackBox;
    private Button booksButton;
    private Button potionsButton;
    private Button doneButton;

    public StackSettingsScreen() {
        super(TITLE);
        this.config = InfiniteStackMod.config() != null ? InfiniteStackMod.config() : InfiniteStackConfig.load();
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int top = this.height / 2 - 70;

        this.stackBox = new EditBox(this.font, centerX - 75, top, 150, 20, Component.literal("堆叠数量"));
        this.stackBox.setMaxLength(6);
        this.stackBox.setFilter(s -> s.chars().allMatch(Character::isDigit));
        this.stackBox.setValue(String.valueOf(this.config.getMaxStackSize()));
        this.addRenderableWidget(this.stackBox);

        this.booksButton = Button.builder(
                Component.literal(this.toggleLabel("附魔书堆叠", this.config.stackEnchantedBooks())),
                button -> {
                    this.config.setStackEnchantedBooks(!this.config.stackEnchantedBooks());
                    button.setMessage(Component.literal(this.toggleLabel("附魔书堆叠", this.config.stackEnchantedBooks())));
                    this.config.save();
                }
        ).bounds(centerX - 75, top + 30, 150, 20).build();
        this.addRenderableWidget(this.booksButton);

        this.potionsButton = Button.builder(
                Component.literal(this.toggleLabel("药水堆叠", this.config.stackPotions())),
                button -> {
                    this.config.setStackPotions(!this.config.stackPotions());
                    button.setMessage(Component.literal(this.toggleLabel("药水堆叠", this.config.stackPotions())));
                    this.config.save();
                }
        ).bounds(centerX - 75, top + 55, 150, 20).build();
        this.addRenderableWidget(this.potionsButton);

        this.doneButton = Button.builder(
                Component.literal("完成"),
                button -> this.onClose()
        ).bounds(centerX - 75, top + 85, 150, 20).build();
        this.addRenderableWidget(this.doneButton);

        this.setInitialFocus(this.stackBox);
    }

    private String toggleLabel(String base, boolean enabled) {
        return base + ": " + (enabled ? "开" : "关");
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta) {
        // 背景由 Screen.renderWithTooltipAndSubtitles 自动渲染，此处不能再调 renderBackground（会重复 blur 崩溃）
        super.render(guiGraphics, mouseX, mouseY, delta);
        guiGraphics.drawString(this.font, TITLE, this.width / 2 - this.font.width(TITLE) / 2, this.height / 2 - 95, 0xFFFFFFFF, false);
        guiGraphics.drawString(this.font, STACK_LABEL, this.width / 2 - 75, this.height / 2 - 85, 0xFFAAAAAA, false);
    }

    @Override
    public void onClose() {
        String text = this.stackBox.getValue().trim();
        if (!text.isEmpty()) {
            try {
                int value = Integer.parseInt(text);
                this.config.setMaxStackSize(value);
            } catch (NumberFormatException ignored) {
            }
        }
        this.config.save();
        // 通知服务端配置已更改并重组背包
        if (this.minecraft != null && this.minecraft.getConnection() != null) {
            ClientPlayNetworking.send(new ConfigSyncPayload(
                    this.config.getMaxStackSize(),
                    this.config.stackEnchantedBooks(),
                    this.config.stackPotions()));
        }
        super.onClose();
    }
}
