package com.maixr.texts;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

/**
 * 把带 {@code §} 传统颜色/格式代码的字符串转成 {@link Component}。
 *
 * <p>Minecraft 的 {@code Component.literal} 不会解析 {@code §}，所以这里手动分段：
 * 每遇到 {@code §x} 就把当前缓冲刷成一段带样式的文本，再切换样式继续。</p>
 */
public final class LegacyText {

    private LegacyText() {
    }

    public static Component parse(String raw) {
        MutableComponent out = Component.empty();
        if (raw == null || raw.isEmpty()) {
            return out;
        }
        StringBuilder buf = new StringBuilder();
        Style style = Style.EMPTY;
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == '\u00A7' && i + 1 < raw.length()) {
                ChatFormatting f = ChatFormatting.getByCode(raw.charAt(i + 1));
                if (f != null) {
                    if (buf.length() > 0) {
                        out.append(Component.literal(buf.toString()).withStyle(style));
                        buf.setLength(0);
                    }
                    // 颜色会重置格式；格式代码只叠加
                    style = f.isFormat() ? style.applyFormat(f) : Style.EMPTY.applyFormat(f);
                    i++;
                    continue;
                }
            }
            buf.append(c);
        }
        if (buf.length() > 0) {
            out.append(Component.literal(buf.toString()).withStyle(style));
        }
        return out;
    }
}
