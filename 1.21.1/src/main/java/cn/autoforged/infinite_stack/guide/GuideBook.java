package cn.autoforged.infinite_stack.guide;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WritableBookContent;

import java.util.List;

/**
 * 新手赠送的《无限堆叠模组使用指南》（纸与笔）。
 */
public final class GuideBook {
    public static final Component TITLE = Component.literal("无限堆叠模组使用指南");

    private GuideBook() {
    }

    public static ItemStack create() {
        ItemStack book = new ItemStack(Items.WRITABLE_BOOK);
        book.set(DataComponents.CUSTOM_NAME, TITLE);
        book.set(DataComponents.WRITABLE_BOOK_CONTENT, new WritableBookContent(pages()));
        return book;
    }

    private static List<Filterable<String>> pages() {
        return List.of(
                Filterable.passThrough("§l§6无限堆叠模组使用指南§r\n\n"
                        + "本模组将所有可堆叠物品的\n"
                        + "堆叠上限大幅提升，并支持\n"
                        + "在游戏内自定义。\n\n"
                        + "下面介绍全部特点与设置方\n"
                        + "法。"),

                Filterable.passThrough("§l§a【核心功能】§r\n\n"
                        + "· 原版可堆叠物品（64/16）\n"
                        + "  堆叠上限提升至 9999。\n\n"
                        + "· 完全一样的附魔书可以\n"
                        + "  堆叠到 9999。\n\n"
                        + "· 完全一样的药水可以\n"
                        + "  堆叠到 9999。\n\n"
                        + "· 掉落物同样按 9999 堆叠。"),

                Filterable.passThrough("§l§a【装备不受影响】§r\n\n"
                        + "带耐久的装备（剑、镐、弓、\n"
                        + "盔甲等）保持原有堆叠上限\n"
                        + "（通常为 1），不可堆叠。\n\n"
                        + "只有无耐久的物品才能享受\n"
                        + "无限堆叠。"),

                Filterable.passThrough("§l§b【堆叠设置】§r\n\n"
                        + "按 §aEsc§r 打开暂停菜单，\n"
                        + "点击 §a「堆叠设置」§r 按钮\n"
                        + "进入设置界面：\n\n"
                        + "· 堆叠数量：可填 1~131071\n"
                        + "· 附魔书堆叠：开关\n"
                        + "· 药水堆叠：开关\n\n"
                        + "修改后即时生效并保存。"),

                Filterable.passThrough("§l§6【注意事项】§r\n\n"
                        + "· 设置全局共享，保存在\n"
                        + "  config/infinite_stack.json\n\n"
                        + "· 降低堆叠数量不会自动\n"
                        + "  拆分已超限的物品。\n\n"
                        + "· 完全一样的判定：物品\n"
                        + "  与所有属性完全相同才\n"
                        + "  会合并；不同附魔/药水\n"
                        + "  不会混在一起。\n\n"
                        + "§7（完）§r")
        );
    }
}
