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
import android.widget.TextView;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class SystemStatusManager {
    private static final String TAG = "SystemStatusManager";

    private Context mContext;
    private ImageView ivSdCard;
    private ImageView ivCharging;

    private int icSdCard;          // SD卡存在图标
    private int icCharging;          // 正在充电图标
    private TextView tvBattery;

    // 广播接收器：监听SD卡、WiFi、电池状态变化
    private BroadcastReceiver mStatusReceiver;

    public SystemStatusManager(Context context, ImageView ivSdCard, int icSdCard,
                               ImageView ivCharging,int icCharging,TextView tvBattery) {
        this.mContext = context.getApplicationContext();
        this.ivSdCard = ivSdCard;
        this.icSdCard = icSdCard;
        this.ivCharging = ivCharging;
        this.icCharging = icCharging;
        this.tvBattery = tvBattery;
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
                    case Intent.ACTION_BATTERY_CHANGED:
                        updateChargingStatus(intent);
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
        Intent batteryIntent = mContext.registerReceiver(null,
                new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (batteryIntent != null) {
            updateChargingStatus(batteryIntent);  // 这个方法会更新 ivCharging 和 tvBattery
        }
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

    /**
     * 更新充电图标UI
     * @param batteryIntent 电池广播Intent，null则主动查询当前电池状态
     */
    private void updateChargingStatus(Intent batteryIntent) {
        Intent batteryStatus;
        if (batteryIntent != null) {
            batteryStatus = batteryIntent;
        } else {
            batteryStatus = mContext.registerReceiver(null,
                    new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (batteryStatus == null) return;
        }

        boolean charging = isDeviceCharging(batteryStatus);
        Log.i(TAG, "充电状态：" + (charging ? "正在充电" : "未充电"));

        if (ivCharging != null) {
            if (charging) {
                ivCharging.setImageResource(icCharging);
                ivCharging.setVisibility(ImageView.VISIBLE);
            } else {
                ivCharging.setVisibility(ImageView.GONE);
            }
        }

        if (tvBattery != null) {
            int level = batteryStatus.getIntExtra(BatteryManager.EXTRA_LEVEL, 0);
            int scale = batteryStatus.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
            int batteryPercent = level * 100 / scale;
            tvBattery.setText(batteryPercent + "%");
            Log.i(TAG, "当前电量：" + batteryPercent + "%");
        }
    }

    /**
     * 判断设备是否正在充电（交流/USB充电都算）
     * @param intent BATTERY_CHANGED广播intent，传null则主动查询系统电池服务
     * @return true=充电中
     */
    public boolean isDeviceCharging(Intent intent) {
        Intent batteryStatus;
        if (intent != null) {
            batteryStatus = intent;
        } else {
            // 主动获取当前电池状态
            batteryStatus = mContext.registerReceiver(null,
                    new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (batteryStatus == null) {
                return false;
            }
        }

        // 获取充电类型
        int chargePlug = batteryStatus.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1);
        // USB充电 / AC交流电充电 / 无线充电 都判定为充电中
        boolean usbCharge = chargePlug == BatteryManager.BATTERY_PLUGGED_USB;
        boolean acCharge = chargePlug == BatteryManager.BATTERY_PLUGGED_AC;
        boolean wirelessCharge = chargePlug == BatteryManager.BATTERY_PLUGGED_WIRELESS;

        return usbCharge || acCharge || wirelessCharge;
    }
}
