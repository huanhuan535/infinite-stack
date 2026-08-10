package cn.autoforged.infinite_stack.guide;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * 记录哪些玩家已经领过《无限堆叠模组使用指南》，保证每人只在第一次进入时领取一次。
 */
public class GuideBookSavedData extends SavedData {
    public static final String ID = "infinite_stack_guide";
    private static final String TAG_GRANTED = "granted";

    private final Set<UUID> granted = new HashSet<>();

    public static GuideBookSavedData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(GuideBookSavedData::new, GuideBookSavedData::load, DataFixTypes.SAVED_DATA_MAP_DATA),
                ID);
    }

    public boolean hasReceived(UUID uuid) {
        return this.granted.contains(uuid);
    }

    public void markReceived(UUID uuid) {
        this.granted.add(uuid);
        this.setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (UUID uuid : this.granted) {
            list.add(StringTag.valueOf(uuid.toString()));
        }
        tag.put(TAG_GRANTED, list);
        return tag;
    }

    public static GuideBookSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        GuideBookSavedData data = new GuideBookSavedData();
        ListTag list = tag.getList(TAG_GRANTED, Tag.TAG_STRING);
        for (Tag element : list) {
            try {
                data.granted.add(UUID.fromString(element.getAsString()));
            } catch (IllegalArgumentException ignored) {
            }
        }
        return data;
    }
}
