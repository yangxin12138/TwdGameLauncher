package com.twd.twdgamelauncher.adapter;

import com.twd.twdgamelauncher.R;

import java.util.HashMap;
import java.util.Map;

public final class WhiteListRes {
    private WhiteListRes() {}

    public static final Map<String, Integer> WHITE_ICON_MAP = new HashMap<>();
    public static final Map<String, Integer> WHITE_LABEL_MAP = new HashMap<>();

    static {
        WHITE_ICON_MAP.put("com.google.android.youtube.tv", R.drawable.youtube);
        WHITE_ICON_MAP.put("com.twd.facebook", R.drawable.facebook);
        WHITE_ICON_MAP.put("com.twd.mytiktok", R.drawable.tiktok);       // 按实际资源名改
        WHITE_ICON_MAP.put("com.seefun.castscreen", R.drawable.castscreen);

        WHITE_LABEL_MAP.put("com.google.android.youtube.tv", R.string.label_youtube);
        WHITE_LABEL_MAP.put("com.twd.facebook", R.string.label_facebook); // 你原文是 lable，按实际改
        WHITE_LABEL_MAP.put("com.twd.mytiktok", R.string.label_tiktok);
        WHITE_LABEL_MAP.put("com.seefun.castscreen", R.string.label_castscreen);
    }
}