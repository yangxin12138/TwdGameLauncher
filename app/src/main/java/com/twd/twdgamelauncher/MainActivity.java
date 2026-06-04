package com.twd.twdgamelauncher;

import android.annotation.SuppressLint;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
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
    LinearLayout ll_game;
    LinearLayout ll_youtube;
    LinearLayout ll_files;
    LinearLayout ll_settings;

    private ImageView im_game, im_youtube, im_files, im_settings;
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
        ll_game = findViewById(R.id.ll_game);
        ll_youtube = findViewById(R.id.ll_youtube);
        ll_files = findViewById(R.id.ll_files);
        ll_settings = findViewById(R.id.ll_settings);
        im_game = findViewById(R.id.im_game);
        im_youtube = findViewById(R.id.im_youtube);
        im_files = findViewById(R.id.im_files);
        im_settings = findViewById(R.id.im_settings);


        // 统一绑定焦点监听
        setFocusListener(ll_game, im_game, R.drawable.game_normal, R.drawable.game_focus);
        setFocusListener(ll_youtube, im_youtube, R.drawable.youtube_normal, R.drawable.youtube_focus);
        setFocusListener(ll_files, im_files, R.drawable.file_normal, R.drawable.file_focus);
        setFocusListener(ll_settings, im_settings, R.drawable.settings_normal, R.drawable.settings_focus);

        tv_time = findViewById(R.id.tv_time);
        timeUpdateManager = new TimeUpdateManager(tv_time);
        timeUpdateManager.startTimeUpdate();
        ll_game.requestFocus();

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

    @SuppressLint("MissingSuperCall")
    @Override
    public void onBackPressed() {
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
        if (timeUpdateManager != null) timeUpdateManager.startTimeUpdate();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        switch (keyCode){
            case KeyEvent.KEYCODE_BUTTON_A:
                Log.d(TAG, "onKeyDown: onKeyDown-------------buttonA ");
                if (ll_settings.hasFocus()) {
                    openApp("com.twd.gamesetting","com.twd.gamesetting.MainActivity");
                    return true; // 设置
                } else if (ll_game.hasFocus()) {
                    openApp("com.xugame.gameconsoleMenu","com.xugame.gameconsole.activity.home.NewLocalGameScanActivity");
                    return true; // 本地游戏
                } else if (ll_youtube.hasFocus()) {
                    openApp("com.google.android.youtube.tv","com.google.android.apps.youtube.tv.activity.MainActivity");
                    return true; // youtube
                }else if (ll_files.hasFocus()) {
                    openApp("com.vsoontech.mos.filemanager","com.vsoontech.filemanager.business.index.IndexAty");
                    return true; // 文件管理
                }
        }
        return super.onKeyDown(keyCode, event);
    }


    private void setFocusListener(View layout, ImageView iv, int normalRes, int focusRes){
        layout.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus){
                layout.animate().scaleX(1.1f).scaleY(1.1f).setDuration(180).start();
                iv.setImageResource(focusRes);
            }else{
                layout.animate().scaleX(1f).scaleY(1f).setDuration(180).start();
                iv.setImageResource(normalRes);
            }
        });
    }
}