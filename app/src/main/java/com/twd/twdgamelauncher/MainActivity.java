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
import androidx.appcompat.app.AppCompatActivity;
import com.twd.twdgamelauncher.utils.SystemStatusManager;
import com.twd.twdgamelauncher.utils.Utils;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    LinearLayout ll_game;
    LinearLayout ll_youtube;
    LinearLayout ll_music;
    LinearLayout ll_video;
    LinearLayout ll_image;
    LinearLayout ll_settings;
    LinearLayout ll_myapp;
    LinearLayout ll_tiktok;

    private ImageView im_game, im_youtube, im_music, im_video, im_image, im_settings, im_myapp,im_tiktok;
    private TextView tv_game,tv_youtube,tv_music,tv_video,tv_image,tv_settings,tv_myapp,tv_tiktok;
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

        ll_game = findViewById(R.id.ll_game);
        ll_youtube = findViewById(R.id.ll_youtube);
        ll_music = findViewById(R.id.ll_music);
        ll_video = findViewById(R.id.ll_video);
        ll_image = findViewById(R.id.ll_image);
        ll_settings = findViewById(R.id.ll_settings);
        ll_myapp = findViewById(R.id.ll_myapp);
        ll_tiktok = findViewById(R.id.ll_tiktok);

        im_video = findViewById(R.id.im_video);
        im_image = findViewById(R.id.im_image);
        im_game = findViewById(R.id.im_game);
        im_youtube = findViewById(R.id.im_youtube);
        im_music = findViewById(R.id.im_music);
        im_settings = findViewById(R.id.im_settings);
        im_myapp = findViewById(R.id.im_myapp);
        im_tiktok = findViewById(R.id.im_tiktok);

        tv_video = findViewById(R.id.tv_video);
        tv_image = findViewById(R.id.tv_image);
        tv_game = findViewById(R.id.tv_game);
        tv_youtube = findViewById(R.id.tv_youtube);
        tv_music = findViewById(R.id.tv_music);
        tv_settings = findViewById(R.id.tv_settings);
        tv_myapp = findViewById(R.id.tv_myapp);
        tv_tiktok = findViewById(R.id.tv_tiktok);
        // 统一绑定焦点监听
        setFocusListener(ll_game, im_game, tv_game,R.drawable.game_normal, R.drawable.game_focus);
        setFocusListener(ll_youtube, im_youtube,tv_youtube, R.drawable.youtube_normal, R.drawable.youtube_focus);
        setFocusListener(ll_music, im_music,tv_music, R.drawable.music_normal, R.drawable.music_focus);
        setFocusListener(ll_video, im_video, tv_video,R.drawable.video_normal, R.drawable.video_focus);
        setFocusListener(ll_image, im_image, tv_image,R.drawable.image_normal, R.drawable.image_focus);
        setFocusListener(ll_settings, im_settings, tv_settings,R.drawable.settings_normal, R.drawable.settings_focus);
        setFocusListener(ll_myapp,im_myapp,tv_myapp,R.drawable.myapp_normal,R.drawable.myapp_focus);
        setFocusListener(ll_tiktok,im_tiktok,tv_tiktok,R.drawable.tiktok_normal,R.drawable.tiktok_focus);

        tv_time = findViewById(R.id.tv_time);
        ll_game.requestFocus();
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
    // 新增一个只传包名的方法
    private void openApp(String packageName) {
        try {
            Intent intent = getPackageManager().getLaunchIntentForPackage(packageName);
            if (intent != null) {
                startActivity(intent);
                Log.i(TAG, "启动应用成功: " + packageName);
            } else {
                Toast.makeText(this, "应用未安装", Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "启动应用失败: " + packageName, e);
            Toast.makeText(this, "无法启动应用", Toast.LENGTH_LONG).show();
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
                }else if (ll_tiktok.hasFocus()) {
                    openApp("com.zhiliaoapp.musically.go","com.ss.android.ugc.aweme.main.homepage.MainActivity");
                    return true; // tiktok
                }else if (ll_music.hasFocus()) {
                    launchMediaPlayer("all_storages","Music");
                    return true; // 音乐
                }else if (ll_image.hasFocus()) {
                    launchMediaPlayer("all_storages","Picture");
                    return true; // 图片
                } else if (ll_video.hasFocus()) {
                    launchMediaPlayer("all_storages","Video");
                    return true; // 视频
                }else if (ll_myapp.hasFocus()) {
                    Intent intent = new Intent(MainActivity.this, MyApplicationActivity.class);
                    startActivity(intent);
                    return true;
                }
        }
        return super.onKeyDown(keyCode, event);
    }


    private void setFocusListener(View layout, ImageView iv,TextView tv, int normalRes, int focusRes){
        layout.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus){
                layout.animate().scaleX(1.3f).scaleY(1.3f).setDuration(180).start();
                iv.setImageResource(focusRes);
                tv.setSelected(true);
            }else{
                layout.animate().scaleX(1f).scaleY(1f).setDuration(180).start();
                iv.setImageResource(normalRes);
                tv.setSelected(false);
            }
        });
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