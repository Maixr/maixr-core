package com.maixr.texts;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.neoforged.fml.loading.FMLPaths;

/**
 * 全局物品文本表：{@code 物品 id -> 名称 / 介绍}。
 *
 * <p>由 {@code /maixr rename}、{@code /maixr reintroduct}、{@code /maixr reremove}
 * 维护，持久化在 {@code config/maixr-item-texts.json}，可随整合包分发。</p>
 *
 * <pre>{"minecraft:apple": {"name": "§6神圣苹果", "intro": ["第一行", "第二行"]}}</pre>
 *
 * <p>显示层：客户端 mixin 覆盖 {@code ItemStack#getHoverName}（仅当物品没有
 * {@code CUSTOM_NAME} 时生效，且仅中文客户端），{@code ItemTextTooltips} 在名称下方插入介绍。</p>
 */
public final class ItemTexts {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Map<String, Entry> MAP = new ConcurrentHashMap<>();
    private static volatile boolean loaded = false;

    /** 一个物品的自定义文本；{@code name} 可为 null（只加介绍）。 */
    public record Entry(String name, List<String> intro) {
        public Entry withName(String n) {
            return new Entry(n, intro);
        }

        public Entry withIntro(List<String> i) {
            return new Entry(name, i);
        }
    }

    private ItemTexts() {
    }

    private static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve("maixr-item-texts.json");
    }

    /** 读盘（幂等；首次访问自动调用）。 */
    public static synchronized void reload() {
        MAP.clear();
        loaded = true;
        Path p = file();
        if (!Files.exists(p)) {
            return;
        }
        try {
            JsonObject root = JsonParser.parseString(Files.readString(p)).getAsJsonObject();
            for (String id : root.keySet()) {
                JsonElement el = root.get(id);
                if (!el.isJsonObject()) {
                    continue;
                }
                JsonObject obj = el.getAsJsonObject();
                String name = obj.has("name") && !obj.get("name").isJsonNull()
                        ? obj.get("name").getAsString() : null;
                List<String> intro = new ArrayList<>();
                if (obj.has("intro") && obj.get("intro").isJsonArray()) {
                    JsonArray arr = obj.getAsJsonArray("intro");
                    for (JsonElement line : arr) {
                        intro.add(line.getAsString());
                    }
                }
                if (name != null || !intro.isEmpty()) {
                    MAP.put(id, new Entry(name, List.copyOf(intro)));
                }
            }
        } catch (Exception e) {
            com.maixr.MaixrMod.LOGGER.warn("[物品文本] 读取 {} 失败：{}", p, e.toString());
        }
    }

    public static synchronized void save() {
        Path p = file();
        try {
            Files.createDirectories(p.getParent());
            JsonObject root = new JsonObject();
            for (Map.Entry<String, Entry> e : new TreeMap<>(MAP).entrySet()) {
                Entry v = e.getValue();
                JsonObject obj = new JsonObject();
                if (v.name() != null) {
                    obj.addProperty("name", v.name());
                }
                if (v.intro() != null && !v.intro().isEmpty()) {
                    JsonArray arr = new JsonArray();
                    v.intro().forEach(arr::add);
                    obj.add("intro", arr);
                }
                root.add(e.getKey(), obj);
            }
            Files.writeString(p, GSON.toJson(root));
        } catch (IOException e) {
            com.maixr.MaixrMod.LOGGER.warn("[物品文本] 写入 {} 失败：{}", p, e.toString());
        }
    }

    private static void ensure() {
        if (!loaded) {
            reload();
        }
    }

    /** 自定义名称；没有返回 null。 */
    public static String nameFor(String id) {
        ensure();
        Entry e = MAP.get(id);
        return e == null ? null : e.name();
    }

    /** 介绍行；没有返回空列表。 */
    public static List<String> introFor(String id) {
        ensure();
        Entry e = MAP.get(id);
        return e == null || e.intro() == null ? List.of() : e.intro();
    }

    /** 设置名称；{@code name == null} 表示只保留介绍。 */
    public static synchronized void setName(String id, String name) {
        ensure();
        Entry old = MAP.get(id);
        String introName = old == null ? null : old.name();
        List<String> intro = old == null || old.intro() == null ? List.of() : old.intro();
        if (name == null && intro.isEmpty()) {
            MAP.remove(id);
        } else if (name != null) {
            MAP.put(id, new Entry(name, intro));
        } else if (introName == null) {
            MAP.remove(id);
        }
        save();
    }

    /** 设置介绍（空列表等于清除介绍）。 */
    public static synchronized void setIntro(String id, List<String> lines) {
        ensure();
        Entry old = MAP.get(id);
        String name = old == null ? null : old.name();
        List<String> safe = lines == null ? List.of() : List.copyOf(lines);
        if (safe.isEmpty() && name == null) {
            MAP.remove(id);
        } else {
            MAP.put(id, new Entry(name, safe));
        }
        save();
    }

    /** 清除名称 + 介绍。 */
    public static synchronized void remove(String id) {
        ensure();
        MAP.remove(id);
        save();
    }

    /** 当前条目 ids（诊断用）。 */
    public static List<String> ids() {
        ensure();
        return List.copyOf(MAP.keySet());
    }
}
