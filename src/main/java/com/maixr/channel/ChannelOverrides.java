package com.maixr.channel;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.fml.loading.FMLPaths;

import appeng.api.parts.IPart;

/**
 * 频道占用覆盖表：{@code 方块/部件 id -> 占用频道数}。
 *
 * <p>命令 {@code /maixr channels ...} 直接改这张表；AE2 寻路通过两个 mixin 读取：
 * {@code PathingCalculation#tryUseChannel}（容量核算）与
 * {@code GridNode#propagateChannelsUpwards}（占用上报）。</p>
 *
 * <p>持久化在 {@code config/maixr-channels.json}，格式：
 * <pre>{"appeng:interface": 2}</pre></p>
 */
public final class ChannelOverrides {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Map<String, Integer> MAP = new ConcurrentHashMap<>();
    /** 被 /maixr channels hide 隐藏 tooltip 提示的 id（文件里以 "hide:<id>" 形式存）。 */
    private static final java.util.Set<String> HIDDEN = ConcurrentHashMap.newKeySet();
    private static final String HIDE_PREFIX = "hide:";
    private static volatile boolean loaded = false;

    private ChannelOverrides() {
    }

    private static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve("maixr-channels.json");
    }

    /** 读盘（幂等；首次使用时也会自动调用）。 */
    public static synchronized void reload() {
        MAP.clear();
        HIDDEN.clear();
        loaded = true;
        Path p = file();
        if (!Files.exists(p)) {
            return;
        }
        try {
            String txt = Files.readString(p);
            JsonObject obj = JsonParser.parseString(txt).getAsJsonObject();
            for (String key : obj.keySet()) {
                int v = obj.get(key).getAsInt();
                if (key.startsWith(HIDE_PREFIX)) {
                    HIDDEN.add(key.substring(HIDE_PREFIX.length()));   // tooltip 隐藏标记
                } else {
                    MAP.put(key, Math.max(0, v));   // ★ 显式设置（含 0 和 1）都要保留，用于 tooltip 提示
                }
            }
        } catch (Exception e) {
            com.maixr.MaixrMod.LOGGER.warn("[频道覆盖] 读取 {} 失败：{}", p, e.toString());
        }
    }

    public static synchronized void save() {
        Path p = file();
        try {
            Files.createDirectories(p.getParent());
            JsonObject obj = new JsonObject();
            for (Map.Entry<String, Integer> e : new TreeMap<>(MAP).entrySet()) {
                obj.addProperty(e.getKey(), e.getValue());
            }
            for (String id : new TreeMap<>(HIDDEN.stream().collect(java.util.stream.Collectors.toMap(x -> x, x -> 0))).keySet()) {
                obj.addProperty(HIDE_PREFIX + id, 1);
            }
            Files.writeString(p, GSON.toJson(obj));
        } catch (IOException e) {
            com.maixr.MaixrMod.LOGGER.warn("[频道覆盖] 写入 {} 失败：{}", p, e.toString());
        }
    }

    private static int get(String id) {
        if (!loaded) {
            reload();
        }
        return Math.max(1, MAP.getOrDefault(id, 1));
    }

    /** 某个方块/部件 id 的频道占用（默认 1）。 */
    public static int channelsFor(String id) {
        return id == null ? 1 : get(id);
    }

    /** 按 AE2 节点 owner（方块实体 / 部件）取覆盖值。 */
    public static int channelsForOwner(Object owner) {
        if (owner == null) {
            return 1;
        }
        if (owner instanceof BlockEntity be) {
            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(be.getBlockState().getBlock());
            return channelsFor(id.toString());
        }
        if (owner instanceof IPart part) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(part.getPartItem().asItem());
            return channelsFor(id.toString());
        }
        return 1;
    }

    /** 主手物品对应的 id 集合（方块物品同时给出方块 id）。 */
    public static java.util.List<String> idsOf(ItemStack stack) {
        java.util.List<String> ids = new java.util.ArrayList<>(2);
        if (stack.isEmpty()) {
            return ids;
        }
        ids.add(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
        if (stack.getItem() instanceof BlockItem bi) {
            String blockId = BuiltInRegistries.BLOCK.getKey(bi.getBlock()).toString();
            if (!ids.contains(blockId)) {
                ids.add(blockId);
            }
        }
        return ids;
    }

    /** 物品的 tooltip 是否被隐藏。 */
    public static boolean isHidden(ItemStack stack) {
        if (!loaded) {
            reload();
        }
        for (String id : idsOf(stack)) {
            if (HIDDEN.contains(id)) {
                return true;
            }
        }
        return false;
    }

    /** 切换 tooltip 隐藏；返回切换后的状态（true=已隐藏）。 */
    public static boolean toggleHidden(ItemStack stack) {
        java.util.List<String> ids = idsOf(stack);
        boolean hide = !isHidden(stack);
        for (String id : ids) {
            if (hide) {
                HIDDEN.add(id);
            } else {
                HIDDEN.remove(id);
            }
        }
        save();
        return hide;
    }

    /** 设置主手物品所有 id 的频道占用（含 1：表示「显式设为默认」），返回写入的 id 列表。 */
    public static java.util.List<String> setFor(ItemStack stack, int channels) {
        java.util.List<String> ids = idsOf(stack);
        for (String id : ids) {
            MAP.put(id, Math.max(0, channels));
        }
        save();
        return ids;
    }

    /** 是否被显式设置过（包含设为 1）。 */
    public static boolean isExplicit(String id) {
        if (!loaded) {
            reload();
        }
        return id != null && MAP.containsKey(id);
    }

    /** 物品被显式设置的频道数；没设置过返回 0。 */
    public static int overrideFor(ItemStack stack) {
        for (String id : idsOf(stack)) {
            if (isExplicit(id)) {
                return Math.max(1, MAP.get(id));
            }
        }
        return 0;
    }

    /** owner -> 频道 id（方块用方块 id，部件用部件物品 id）。 */
    public static String idOfOwner(Object owner) {
        if (owner instanceof BlockEntity be) {
            return BuiltInRegistries.BLOCK.getKey(be.getBlockState().getBlock()).toString();
        }
        if (owner instanceof IPart part) {
            return BuiltInRegistries.ITEM.getKey(part.getPartItem().asItem()).toString();
        }
        return null;
    }

    public static java.util.List<String> removeFor(ItemStack stack) {
        java.util.List<String> ids = idsOf(stack);
        for (String id : ids) {
            MAP.remove(id);
        }
        save();
        return ids;
    }

    public static Map<String, Integer> snapshot() {
        if (!loaded) {
            reload();
        }
        return new TreeMap<>(MAP);
    }
}
