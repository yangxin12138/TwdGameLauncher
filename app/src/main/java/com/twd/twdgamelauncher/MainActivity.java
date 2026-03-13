package com.twd.twdgamelauncher;

import android.content.ComponentName;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.twd.twdgamelauncher.utils.SystemStatusManager;
import com.twd.twdgamelauncher.utils.TimeUpdateManager;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    FrameLayout flLocalGame;
    FrameLayout flOnlineGame;
    FrameLayout flSetting;
    FrameLayout flFiles;
    FrameLayout flYoutube;
    private ImageView ivSdCard, ivWifi, ivBattery;
    private SystemStatusManager statusManager;
    TextView tv_time;
    private TimeUpdateManager timeUpdateManager;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        initView();
    }

    private void initView(){
        flLocalGame = findViewById(R.id.fl_localgame);
        flOnlineGame = findViewById(R.id.fl_onlinegame);
        flSetting = findViewById(R.id.fl_setting);
        flFiles = findViewById(R.id.fl_files);
        flYoutube = findViewById(R.id.fl_youtube);

        bindFocusBorder(R.id.im_localgame, R.id.border_localgame);
        bindFocusBorder(R.id.im_onlinegame, R.id.border_onlinegame);
        bindFocusBorder(R.id.im_setting, R.id.border_setting);
        bindFocusBorder(R.id.im_files, R.id.border_files);
        bindFocusBorder(R.id.im_youtube, R.id.border_youtube);

        tv_time = findViewById(R.id.tv_time);
        timeUpdateManager = new TimeUpdateManager(tv_time);
        timeUpdateManager.startTimeUpdate();
        flLocalGame.requestFocus();

        ivSdCard = findViewById(R.id.im_sdcard);
        ivWifi = findViewById(R.id.im_wifi);
        ivBattery = findViewById(R.id.im_battery);

        statusManager = new SystemStatusManager(
                this,
                ivSdCard,
                ivWifi,
                ivBattery,
                R.drawable.ic_sdcard,          // SD卡存在图标
                R.drawable.ic_wifi,            // WiFi已连接图标
                R.drawable.ic_battery_full,    // 满电图标 (≥80%)
                R.drawable.ic_battery_more,     // 3/4电图标 (60-79%)
                R.drawable.ic_battery_half,    // 一半电图标 (20-59%)
                R.drawable.ic_battery_less      // 1/4电图标 (<20%)
        );
        statusManager.registerStatusBroadcasts();
        statusManager.updateAllStatus();
    }

    private void openApp(String packageName,String className) {
        Intent intent = new Intent();
        intent.setComponent(new ComponentName(packageName,className));
        Log.i(TAG, "onClick: intent不为空");
        try {
            startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "启动SettingActivity失败", e);
            Toast.makeText(this, "应用不存在" , Toast.LENGTH_LONG).show();
        }
    }
    private void bindFocusBorder(int imageViewId, int borderViewId) {
        ImageView imageView = findViewById(imageViewId);
        View borderView = findViewById(borderViewId);

        imageView.setOnFocusChangeListener((v, hasFocus) -> {
            // 焦点变化时切换边框显示/隐藏
            borderView.setVisibility(hasFocus ? View.VISIBLE : View.INVISIBLE);
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timeUpdateManager != null) {
            timeUpdateManager.stopTimeUpdate();
        }
        if (statusManager != null) {
            statusManager.unregisterStatusBroadcasts();
            statusManager.release();
        }
    }
    @Override
    protected void onPause() {
        super.onPause();
        if (timeUpdateManager != null) {
            timeUpdateManager.stopTimeUpdate();
        }
    }
    @Override
    protected void onResume() {
        super.onResume();
        initView();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        switch (keyCode){
            case KeyEvent.KEYCODE_BUTTON_A:
                Log.d(TAG, "onKeyDown: onKeyDown-------------buttonA ");
                if (flSetting.hasFocus()) {
                    openApp("com.xugame.gameconsoleMenu","com.xugame.gameconsole.activity.settings.SettingActivity");
                    return true; // 设置
                } else if (flLocalGame.hasFocus()) {
                    openApp("com.xugame.gameconsoleMenu","com.xugame.gameconsole.activity.home.NewLocalGameScanActivity");
                    return true; // 本地游戏
                } else if (flOnlineGame.hasFocus()) {
                    openApp("com.xugame.gameconsoleMenu","com.xugame.gameconsole.activity.handpad.HandpadActivity");
                    return true; // 联机游戏
                } else if (flYoutube.hasFocus()) {
                    openApp("com.google.android.youtube.tv","com.google.android.apps.youtube.tv.activity.MainActivity");
                    return true; // youtube
                } else if (flFiles.hasFocus()) {
                    openApp("com.vsoontech.mos.filemanager","com.vsoontech.filemanager.business.index.IndexAty");
                    return true; // 文件管理
                }
        }
        return super.onKeyDown(keyCode, event);
    }
}