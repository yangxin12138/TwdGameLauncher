package com.twd.twdgamelauncher;

import android.annotation.SuppressLint;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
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
import com.twd.twdgamelauncher.utils.Utils;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class MainActivity extends AppCompatActivity implements View.OnFocusChangeListener {

    private static final String TAG = "MainActivity";
    FrameLayout fl_game;
    FrameLayout fl_youtube;
    FrameLayout fl_settings;
    FrameLayout fl_music;
    FrameLayout fl_image;
    FrameLayout fl_video;
    FrameLayout fl_tiktok;

    private FrameLayout fl_border_game, fl_border_youtube, fl_border_settings, fl_border_music, fl_border_image, fl_border_video, fl_border_tiktok;
    private ImageView ivSdCard, ivWifi, ivBattery,ivCharging;
    private TextView tvBattery;
    private SystemStatusManager statusManager;
    TextView tv_time;
    private Handler timerHandler = new Handler();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        initView();
    }

    private void initView(){
        fl_game = findViewById(R.id.fl_game);
        fl_youtube = findViewById(R.id.fl_youtube);
        fl_settings = findViewById(R.id.fl_settings);
        fl_music = findViewById(R.id.fl_music);
        fl_image = findViewById(R.id.fl_image);
        fl_video = findViewById(R.id.fl_video);
        fl_tiktok = findViewById(R.id.fl_tiktok);

        fl_border_game = findViewById(R.id.fl_border_game);
        fl_border_youtube = findViewById(R.id.fl_border_youtube);
        fl_border_settings = findViewById(R.id.fl_border_settings);
        fl_border_music = findViewById(R.id.fl_border_music);
        fl_border_image = findViewById(R.id.fl_border_image);
        fl_border_video = findViewById(R.id.fl_border_video);
        fl_border_tiktok = findViewById(R.id.fl_border_tiktok);


        // 统一绑定焦点监听
        fl_game.setFocusableInTouchMode(true); fl_game.setOnFocusChangeListener(this::onFocusChange);
        fl_youtube.setFocusableInTouchMode(true); fl_youtube.setOnFocusChangeListener(this::onFocusChange);
        fl_settings.setFocusableInTouchMode(true); fl_settings.setOnFocusChangeListener(this::onFocusChange);
        fl_music.setFocusableInTouchMode(true); fl_music.setOnFocusChangeListener(this::onFocusChange);
        fl_image.setFocusableInTouchMode(true); fl_image.setOnFocusChangeListener(this::onFocusChange);
        fl_video.setFocusableInTouchMode(true); fl_video.setOnFocusChangeListener(this::onFocusChange);
        fl_tiktok.setFocusableInTouchMode(true);fl_tiktok.setOnFocusChangeListener(this::onFocusChange);

        tv_time = findViewById(R.id.tv_time);
        fl_game.requestFocus();
        ivSdCard = findViewById(R.id.im_sdcard);
        ivWifi = findViewById(R.id.im_wifi);
        ivBattery = findViewById(R.id.im_battery);
        ivCharging = findViewById(R.id.im_charging);
        tvBattery = findViewById(R.id.tv_battery);
        updateTimeRunnable.run();
        statusManager = new SystemStatusManager(this, ivSdCard, R.drawable.ic_sdcard,ivCharging,R.drawable.ic_charging,tvBattery);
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
        timerHandler.removeCallbacks(updateTimeRunnable);
        if (statusManager != null) {
            statusManager.unregisterStatusBroadcasts();
        }
    }
    @Override
    protected void onPause() {
        super.onPause();
    }
    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        switch (keyCode){
            case KeyEvent.KEYCODE_BUTTON_A:
                if (fl_settings.hasFocus()) {
                    openApp("com.twd.gamesetting","com.twd.gamesetting.MainActivity");
                    return true; // 设置
                } else if (fl_game.hasFocus()) {
                    openApp("com.xugame.gameconsoleMenu","com.xugame.gameconsole.activity.home.NewLocalGameScanActivity");
                    return true; // 本地游戏
                } else if (fl_youtube.hasFocus()) {
                    openApp("com.google.android.youtube.tv","com.google.android.apps.youtube.tv.activity.MainActivity");
                    return true; // youtube
                } else if (fl_music.hasFocus()) {
                    launchMediaPlayer("all_storages","Music");
                    return true; // youtube
                }else if (fl_image.hasFocus()) {
                    launchMediaPlayer("all_storages","Picture");
                    return true; // youtube
                }else if (fl_video.hasFocus()) {
                    launchMediaPlayer("all_storages","Video");
                    return true; // youtube
                }else if (fl_tiktok.hasFocus()) {
                    openApp("com.zhiliaoapp.musically.go","com.ss.android.ugc.aweme.main.homepage.MainActivity");
                    return true; // tiktok
                }
        }
        return super.onKeyDown(keyCode, event);
    }


    private Runnable updateTimeRunnable = new Runnable() {
        @Override
        public void run() {
            ConnectivityManager connectivityManager =(ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkInfo networkInfo = connectivityManager.getActiveNetworkInfo();
            if (networkInfo != null && networkInfo.isConnected()){
                ivWifi.setVisibility(View.VISIBLE);
                ivWifi.setImageResource(R.drawable.ic_wifi);
            }else {
                ivWifi.setVisibility(View.GONE);
            }
            getSystemTime();
            updateBatteryStatus();
            if (statusManager != null) {
                statusManager.updateAllStatus();
            }
            timerHandler.postDelayed(this, 1000);
        }
    };

    private void getSystemTime(){
        //获取当前时间和日期
        Calendar calendar = Calendar.getInstance();
        Date currentDate = calendar.getTime();


        //设置日期的格式
        TimeZone timeZone = calendar.getTimeZone();
        DateFormat dateFormat;
        if ("Asia/Shanghai".equals(timeZone.getID())){
            dateFormat = new SimpleDateFormat("yyyy/MM/dd");
        }else {
            dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        }
        String formatterDate = dateFormat.format(currentDate);

        String dayOfWeek = new SimpleDateFormat("EEEE", Locale.getDefault()).format(currentDate);
        formatterDate = dayOfWeek+"\n"+formatterDate;

        String timeFormatString = Utils.getTimeFormat(this);
        //设置时间的格式
        DateFormat timeFormat = new SimpleDateFormat(timeFormatString);
        String formatterTime = timeFormat.format(currentDate);

        tv_time.setText(formatterTime);
    }
    private int getBatteryLevel() {
        Intent batteryIntent = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (batteryIntent == null) return 0;

        int level = batteryIntent.getIntExtra(BatteryManager.EXTRA_LEVEL, 0);
        int scale = batteryIntent.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
        return (level * 100) / scale;
    }
    private void updateBatteryStatus() {
        if (ivBattery == null) return;

        int batteryLevel = getBatteryLevel();
        Log.i(TAG, "电池电量：" + batteryLevel + "%");

        if (batteryLevel >= 80) {
            ivBattery.setImageResource(R.drawable.ic_battery_full);
        } else if (batteryLevel >= 60) {
            ivBattery.setImageResource(R.drawable.ic_battery_more);
        } else if (batteryLevel >= 20) {
            ivBattery.setImageResource(R.drawable.ic_battery_half);
        } else {
            ivBattery.setImageResource(R.drawable.ic_battery_less);
        }
        // 电池图标始终显示
        ivBattery.setVisibility(ImageView.VISIBLE);
    }

    @Override
    public void onFocusChange(View view, boolean hasFocus) {
        if (hasFocus){
            view.bringToFront();
            view.animate().scaleX(1.2f).scaleY(1.2f).setDuration(100).start();

            if (view.getId() == R.id.fl_game){
                fl_border_game.setBackgroundResource(R.drawable.border_white);
            } else if (view.getId() == R.id.fl_youtube) {
                fl_border_youtube.setBackgroundResource(R.drawable.border_white);
            }else if (view.getId() == R.id.fl_settings) {
                fl_border_settings.setBackgroundResource(R.drawable.border_white);
            }else if (view.getId() == R.id.fl_music) {
                fl_border_music.setBackgroundResource(R.drawable.border_white);
            }else if (view.getId() == R.id.fl_image) {
                fl_border_image.setBackgroundResource(R.drawable.border_white);
            }else if (view.getId() == R.id.fl_video) {
                fl_border_video.setBackgroundResource(R.drawable.border_white);
            }else if (view.getId() == R.id.fl_tiktok) {
                fl_border_tiktok.setBackgroundResource(R.drawable.border_white);
            }
        }else {
            view.animate().scaleX(1f).scaleY(1f).setDuration(180).start();
            if (view.getId() == R.id.fl_game){
                fl_border_game.setBackground(null);
            } else if (view.getId() == R.id.fl_youtube) {
                fl_border_youtube.setBackground(null);
            } else if (view.getId() == R.id.fl_settings) {
                fl_border_settings.setBackground(null);
            }else if (view.getId() == R.id.fl_music) {
                fl_border_music.setBackground(null);
            }else if (view.getId() == R.id.fl_image) {
                fl_border_image.setBackground(null);
            }else if (view.getId() == R.id.fl_video) {
                fl_border_video.setBackground(null);
            }else if (view.getId() == R.id.fl_tiktok) {
                fl_border_tiktok.setBackground(null);
            }

        }
    }

    /**
     * 启动多媒体播放器界面，
     *
     * @param path 访问路径。值为all_storages，则为查看所有存储空间
     * @param fileType 文件类型值 - 图片：Picture, 音乐：Music, 视频：Video
     */
    private void launchMediaPlayer(String path, String fileType) {
        Intent intent = new Intent();
        intent.setClassName("com.ty.mediaplayer", "com.ty.mediaplayer.activity.FolderGridActivity");
        intent.putExtra("path", path);
        intent.putExtra("file_type", fileType);
        startActivity(intent);
    }
}