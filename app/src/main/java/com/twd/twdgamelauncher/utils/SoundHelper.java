package com.twd.twdgamelauncher.utils;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;

import com.twd.twdgamelauncher.R;

public class SoundHelper {
    private static SoundHelper instance;
    private SoundPool soundPool;
    private final Context appContext;

    // 音效ID
    public int soundSelect;
    public int soundConfirm;

    private SoundHelper(Context context) {
        appContext = context.getApplicationContext();
        AudioAttributes attr = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        soundPool = new SoundPool.Builder()
                .setMaxStreams(4)
                .setAudioAttributes(attr)
                .build();

        // 加载音效
        soundSelect = soundPool.load(context, R.raw.select, 1);
        soundConfirm = soundPool.load(context, R.raw.checksound, 1);
    }

    public static SoundHelper getInstance(Context context) {
        if (instance == null) {
            instance = new SoundHelper(context.getApplicationContext());
        }
        return instance;
    }

    /**
     * 播放焦点切换音效
     */
    public void playSelect() {
        if (!GlobalSoundSwitchUtil.isSoundEffectOpen(appContext.getContentResolver())) {
            return;
        }
        //soundPool.play(soundSelect, 0.8f, 0.8f, 1, 0, 1f);
    }

    /**
     * 播放确认OK音效
     */
    public void playConfirm() {
        if (!GlobalSoundSwitchUtil.isSoundEffectOpen(appContext.getContentResolver())) {
            return;
        }
        //soundPool.play(soundConfirm, 0.8f, 0.8f, 1, 0, 1f);
    }

    public void release() {
        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }
        instance = null;
    }
}
