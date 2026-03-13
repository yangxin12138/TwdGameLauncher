package com.twd.twdgamelauncher.utils;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.BatteryManager;
import android.os.Environment;
import android.os.StatFs;
import android.util.Log;
import android.widget.ImageView;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class SystemStatusManager {
    private static final String TAG = "SystemStatusManager";

    private Context mContext;
    private ImageView ivSdCard;
    private ImageView ivWifi;
    private ImageView ivBattery;

    private int icSdCard;          // SD卡存在图标
    private int icWifiConnected;   // WiFi已连接图标
    private int icBatteryFull;     // 电池满电 (≥80%)
    private int icBatteryThreeQuarter; // 电池3/4电 (60%-79%)
    private int icBatteryHalf;     // 电池一半电 (20%-59%)
    private int icBatteryQuarter;  // 电池1/4电 (<20%)

    // 广播接收器：监听SD卡、WiFi、电池状态变化
    private BroadcastReceiver mStatusReceiver;

    public SystemStatusManager(Context context, ImageView ivSdCard, ImageView ivWifi, ImageView ivBattery,
                               int icSdCard, int icWifiConnected,
                               int icBatteryFull, int icBatteryThreeQuarter,
                               int icBatteryHalf, int icBatteryQuarter) {
        this.mContext = context.getApplicationContext();
        this.ivSdCard = ivSdCard;
        this.ivWifi = ivWifi;
        this.ivBattery = ivBattery;
        this.icSdCard = icSdCard;
        this.icWifiConnected = icWifiConnected;
        this.icBatteryFull = icBatteryFull;
        this.icBatteryThreeQuarter = icBatteryThreeQuarter;
        this.icBatteryHalf = icBatteryHalf;
        this.icBatteryQuarter = icBatteryQuarter;
    }

    /*
    * 注册状态检讨广播*/
    public void registerStatusBroadcasts(){
        if (mStatusReceiver != null){
            return;//避免重复注册
        }

        //初始化广播接收器
        mStatusReceiver = new android.content.BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                String action = intent.getAction();
                if (action == null){
                    return;
                }

                //根据广播类型更新对应状态
                switch (action){
                    //SD卡挂载/卸载事件
                    case Intent.ACTION_MEDIA_MOUNTED:
                    case Intent.ACTION_MEDIA_UNMOUNTED:
                    case Intent.ACTION_MEDIA_REMOVED:
                        Log.i(TAG, "收到SD卡状态变化广播：" + action);
                        updateSdCardStatus();
                        break;
                    // WiFi网络状态变化
                    case ConnectivityManager.CONNECTIVITY_ACTION:
                        Log.i(TAG, "收到WiFi状态变化广播");
                        updateWifiStatus();
                        break;
                    // 电池状态变化（电量/充电状态）
                    case Intent.ACTION_BATTERY_CHANGED:
                        Log.i(TAG, "收到电池状态变化广播");
                        updateBatteryStatus();
                        break;
                }
            }
        };

        //注册广播过滤器
        IntentFilter filter = new IntentFilter();
        //SD卡相关广播
        filter.addAction(Intent.ACTION_MEDIA_MOUNTED);
        filter.addAction(Intent.ACTION_MEDIA_UNMOUNTED);
        filter.addAction(Intent.ACTION_MEDIA_REMOVED);
        filter.addDataScheme("file");

        //wifi相关广播
        filter.addAction(ConnectivityManager.CONNECTIVITY_ACTION);

        //电池相关广播
        filter.addAction(Intent.ACTION_BATTERY_CHANGED);

        //注册广播
        mContext.registerReceiver(mStatusReceiver,filter);
        Log.i(TAG, "状态监听广播已注册");
    }

    /**
     * 注销广播接收器（在Activity onDestroy中调用）
     */
    public void unregisterStatusBroadcasts() {
        if (mStatusReceiver != null && mContext != null) {
            try {
                mContext.unregisterReceiver(mStatusReceiver);
                Log.i(TAG, "状态监听广播已注销");
            } catch (Exception e) {
                Log.e(TAG, "注销广播失败：" + e.getMessage());
            }
            mStatusReceiver = null;
        }
    }


    public void updateAllStatus() {
        updateSdCardStatus();
        updateWifiStatus();
        updateBatteryStatus();
    }

    private void updateSdCardStatus() {
        if (ivSdCard == null) return;

        boolean isSdCardAvailable = isSdCardMounted();
        Log.i(TAG, "SD卡状态：" + (isSdCardAvailable ? "已挂载" : "未挂载"));

        if (isSdCardAvailable) {
            ivSdCard.setImageResource(icSdCard);
            ivSdCard.setVisibility(ImageView.VISIBLE);
        } else {
            ivSdCard.setVisibility(ImageView.GONE);
        }
    }

    private void updateWifiStatus() {
        if (ivWifi == null) return;

        boolean isWifiConnected = isWifiAvailable();
        Log.i(TAG, "WiFi状态：" + (isWifiConnected ? "已连接" : "未连接"));

        if (isWifiConnected) {
            ivWifi.setImageResource(icWifiConnected);
            ivWifi.setVisibility(ImageView.VISIBLE);
        } else {
            ivWifi.setVisibility(ImageView.GONE);
        }
    }

    private void updateBatteryStatus() {
        if (ivBattery == null) return;

        int batteryLevel = getBatteryLevel();
        Log.i(TAG, "电池电量：" + batteryLevel + "%");

        if (batteryLevel >= 80) {
            ivBattery.setImageResource(icBatteryFull);
        } else if (batteryLevel >= 60) {
            ivBattery.setImageResource(icBatteryThreeQuarter);
        } else if (batteryLevel >= 20) {
            ivBattery.setImageResource(icBatteryHalf);
        } else {
            ivBattery.setImageResource(icBatteryQuarter);
        }
        // 电池图标始终显示
        ivBattery.setVisibility(ImageView.VISIBLE);
    }

    private boolean isSdCardMounted() {
        List<File> externalVolumes = getExternalStorageVolumes();
        boolean isExternalSdCardMounted = false;

        for (File volume : externalVolumes) {
            if (volume == null) continue;

            // 步骤2：判断该存储是否是可移除的TF卡，且已挂载、可读写
            if (isRemovableSdCard(volume)
                    && Environment.MEDIA_MOUNTED.equals(Environment.getExternalStorageState(volume))
                    && volume.exists()
                    && volume.canRead()
                    && volume.canWrite()) {

                isExternalSdCardMounted = true;
                // 步骤3：打印挂载路径和可用空间（方便调试）
                StatFs statFs = new StatFs(volume.getAbsolutePath());
                long availableBytes = statFs.getAvailableBytes();
                long totalBytes = statFs.getTotalBytes();
                Log.i(TAG, "外置TF卡已挂载 | 路径：" + volume.getAbsolutePath()
                        + " | 可用空间：" + formatSize(availableBytes)
                        + " | 总空间：" + formatSize(totalBytes));
                break; // 找到一个有效TF卡即可
            }
        }

        // 兼容旧设备：如果没找到可移除TF卡，再检查传统方式（避免漏判）
        if (!isExternalSdCardMounted) {
            File legacySdCard = Environment.getExternalStorageDirectory();
            // 排除内置存储的特征（比如路径包含"emulated"）
            if (legacySdCard != null
                    && !legacySdCard.getAbsolutePath().contains("emulated")
                    && Environment.MEDIA_MOUNTED.equals(Environment.getExternalStorageState(legacySdCard))
                    && legacySdCard.exists()
                    && legacySdCard.canRead()) {
                isExternalSdCardMounted = true;
                Log.i(TAG, "传统SD卡路径已挂载 | 路径：" + legacySdCard.getAbsolutePath());
            }
        }

        if (!isExternalSdCardMounted) {
            Log.i(TAG, "未检测到外置TF卡（已拔出/未挂载）");
        }
        return isExternalSdCardMounted;
    }
    private List<File> getExternalStorageVolumes() {
        List<File> volumes = new ArrayList<>();

        // 方式1：反射获取所有外置存储（兼容大部分设备）
        try {
            Class<?> storageManagerClass = Class.forName("android.os.StorageManager");
            Object storageManager = mContext.getSystemService(Context.STORAGE_SERVICE);
            // 获取所有存储卷的路径
            java.lang.reflect.Method getVolumeList = storageManagerClass.getMethod("getVolumeList");
            Object[] volumesArray = (Object[]) getVolumeList.invoke(storageManager);

            if (volumesArray != null) {
                for (Object volume : volumesArray) {
                    Class<?> volumeClass = volume.getClass();
                    // 判断是否是可移除存储
                    java.lang.reflect.Method isRemovable = volumeClass.getMethod("isRemovable");
                    boolean removable = (Boolean) isRemovable.invoke(volume);
                    if (removable) {
                        // 获取存储路径
                        java.lang.reflect.Method getPath = volumeClass.getMethod("getPath");
                        String path = (String) getPath.invoke(volume);
                        if (path != null && !path.isEmpty()) {
                            volumes.add(new File(path));
                        }
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "反射获取外置存储失败：" + e.getMessage());
        }

        // 方式2：备用路径（适配部分定制ROM）
        if (volumes.isEmpty()) {
            volumes.add(new File("/mnt/extsd"));
            volumes.add(new File("/mnt/sdcard2"));
            volumes.add(new File("/storage/sdcard1"));
            volumes.add(new File("/storage/external_sd"));
            volumes.add(new File("/storage/ext_sd"));
        }

        return volumes;
    }
    private boolean isWifiAvailable() {
        ConnectivityManager cm = (ConnectivityManager) mContext.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;

        NetworkInfo networkInfo = cm.getActiveNetworkInfo();
        // 精准判断：是WiFi且已连接
        return networkInfo != null
                && networkInfo.getType() == ConnectivityManager.TYPE_WIFI
                && networkInfo.isConnected();
    }

    private int getBatteryLevel() {
        Intent batteryIntent = mContext.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (batteryIntent == null) return 0;

        int level = batteryIntent.getIntExtra(BatteryManager.EXTRA_LEVEL, 0);
        int scale = batteryIntent.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
        return (level * 100) / scale;
    }

    public void release() {
        mContext = null;
        ivSdCard = null;
        ivWifi = null;
        ivBattery = null;
    }


    /**
     * 判断某个存储路径是否是可移除的TF卡
     */
    private boolean isRemovableSdCard(File file) {
        if (file == null) return false;
        String path = file.getAbsolutePath().toLowerCase();
        // 排除内置存储的特征关键词
        return !path.contains("emulated")
                && !path.contains("internal")
                && !path.contains("data")
                // 匹配TF卡常见路径特征
                && (path.contains("sdcard1")
                || path.contains("extsd")
                || path.contains("external_sd")
                || path.contains("ext_sd"));
    }

    /**
     * 格式化文件大小（字节转KB/MB/GB），方便Log显示
     */
    private String formatSize(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        } else if (bytes < 1024 * 1024) {
            return String.format("%.2f KB", (double) bytes / 1024);
        } else if (bytes < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", (double) bytes / (1024 * 1024));
        } else {
            return String.format("%.2f GB", (double) bytes / (1024 * 1024 * 1024));
        }
    }
}
