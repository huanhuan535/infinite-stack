package cn.autoforged.infinite_stack.guide;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 记录哪些玩家已经领过《无限堆叠模组使用指南》，保证每人只在第一次进入时领取一次。
 */
public class GuideBookSavedData extends SavedData {
    public static final String ID = "infinite_stack_guide";

    private static final Codec<Set<UUID>> GRANTED_CODEC = Codec.STRING.listOf().xmap(
            list -> list.stream().map(UUID::fromString).collect(Collectors.toSet()),
            set -> set.stream().map(UUID::toString).collect(Collectors.toList())
    );

    private static final Codec<GuideBookSavedData> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    GRANTED_CODEC.fieldOf("granted").forGetter(data -> data.granted)
            ).apply(instance, GuideBookSavedData::fromCodec)
    );

    private final Set<UUID> granted = new HashSet<>();

    public static SavedDataType<GuideBookSavedData> type() {
        return new SavedDataType<>(ID, GuideBookSavedData::new, CODEC, DataFixTypes.SAVED_DATA_MAP_DATA);
    }

    public static GuideBookSavedData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(type());
    }

    private static GuideBookSavedData fromCodec(Set<UUID> granted) {
        GuideBookSavedData data = new GuideBookSavedData();
        data.granted.addAll(granted);
        return data;
    }

    public boolean hasReceived(UUID uuid) {
        return this.granted.contains(uuid);
    }

    public void markReceived(UUID uuid) {
        this.granted.add(uuid);
        this.setDirty();
    }
}
