package com.maixr.client;

import java.util.Locale;

import net.minecraft.client.Minecraft;

/** 客户端当前语言判定：物品改名/介绍只对中文客户端生效（玩家 2026-12-11 裁定）。 */
public final class ClientLang {

    private ClientLang() {
    }

    public static boolean isChinese() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.getLanguageManager() == null) {
            return false;
        }
        String code = mc.getLanguageManager().getSelected();
        return code != null && code.toLowerCase(Locale.ROOT).startsWith("zh");
    }
}
