package com.twd.twdgamelauncher.utils;

import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * 极简时间更新工具类
 * 仅负责：每秒更新单个TextView的时间显示（时分/时分秒）
 */
public class TimeUpdateManager {
    private TextView tvTime;
    private Handler mainHandler;
    private Runnable timeUpdateRunnable;

    // 时间格式（可根据需求修改：HH:mm 是24小时制时分，HH:mm:ss 是时分秒）
    private String TIME_FORMAT = "HH:mm";

    /**
     * 构造方法：仅需传入显示时间的TextView
     * @param tvTime 显示时间的TextView控件
     */
    public TimeUpdateManager(TextView tvTime) {
        this.tvTime = tvTime;
        this.mainHandler = new Handler(Looper.getMainLooper());
        // 初始化时间更新任务
        initTimeRunnable();
    }

    /**
     * 初始化时间更新的Runnable
     */
    private void initTimeRunnable() {
        timeUpdateRunnable = new Runnable() {
            @Override
            public void run() {
                // 1. 更新当前时间到TextView
                updateCurrentTime();
                // 2. 每秒重复执行一次
                if (mainHandler != null) {
                    mainHandler.postDelayed(this, 1000);
                }
            }
        };
    }

    /**
     * 核心方法：获取当前时间并更新到TextView
     */
    private void updateCurrentTime() {
        // 判空：避免控件为空导致空指针
        if (tvTime == null) return;

        // 格式化当前时间
        SimpleDateFormat sdf = new SimpleDateFormat(TIME_FORMAT, Locale.getDefault());
        String currentTime = sdf.format(new Date());

        // 更新到TextView
        tvTime.setText(currentTime);
    }

    /**
     * 对外暴露：开始更新时间（页面初始化时调用）
     */
    public void startTimeUpdate() {
        // 先移除旧任务，避免重复执行
        if (mainHandler != null && timeUpdateRunnable != null) {
            mainHandler.removeCallbacks(timeUpdateRunnable);
            mainHandler.post(timeUpdateRunnable);
        }
    }

    /**
     * 对外暴露：停止更新时间（页面销毁时必须调用，防止内存泄漏）
     */
    public void stopTimeUpdate() {
        if (mainHandler != null && timeUpdateRunnable != null) {
            mainHandler.removeCallbacks(timeUpdateRunnable);
        }
        // 清空引用，帮助GC回收
        tvTime = null;
        mainHandler = null;
        timeUpdateRunnable = null;
    }

    /**
     * 可选：自定义时间格式（比如改成12小时制 hh:mm aa）
     * @param format 时间格式字符串，如 "hh:mm aa"
     */
    public void setTimeFormat(String format) {
        this.TIME_FORMAT = format;
    }
}
