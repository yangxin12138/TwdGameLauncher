package com.twd.twdgamelauncher.adapter;

import com.twd.twdgamelauncher.R;

import java.util.HashMap;
import java.util.Map;

public class GamesWhiteListRes {
    private GamesWhiteListRes() {}

    public static final Map<String, Integer> GMAES_WHITE_ICON_MAP = new HashMap<>();
    public static final Map<String, Integer> GAMES_WHITE_LABEL_MAP = new HashMap<>();

    public static final String PSP_COMPONENT =
            "com.xugame.gameconsoleMenu/com.xugame.gameconsole.activity.localgamelist.PSPGameListActivity";
    public static final String OTHER_COMPONENT =
            "com.xugame.gameconsoleMenu/com.xugame.gameconsole.activity.home.NewLocalGameScanActivity";
    public static final String NDS_COMPONENT =
            "com.seefun.nds/com.dsemu.drastic.DraSticActivity";
    static {

        GMAES_WHITE_ICON_MAP.put(PSP_COMPONENT, R.drawable.psp_games);
        GMAES_WHITE_ICON_MAP.put(OTHER_COMPONENT, R.drawable.other_games);
        GMAES_WHITE_ICON_MAP.put(NDS_COMPONENT, R.drawable.nds_games);

        GAMES_WHITE_LABEL_MAP.put(PSP_COMPONENT, R.string.label_psp);
        GAMES_WHITE_LABEL_MAP.put(OTHER_COMPONENT, R.string.label_other_games);
        GAMES_WHITE_LABEL_MAP.put(NDS_COMPONENT, R.string.label_nds);
    }

    /** 拼 component key 的统一入口 */
    public static String componentKey(String pkg, String cls) {
        return pkg + "/" + cls;
    }
}
