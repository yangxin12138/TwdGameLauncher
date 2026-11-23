package com.twd.twdgamelauncher;

import android.annotation.SuppressLint;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.BatteryManager;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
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



    private LinearLayout ll_game, ll_other, ll_music, ll_video, ll_image, ll_settings, ll_online,ll_download;
    private TextView tv_game, tv_other, tv_music, tv_video, tv_image, tv_settings, tv_online,tv_download;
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

        ll_video = findViewById(R.id.ll_video);
        ll_image = findViewById(R.id.ll_image);
        ll_game = findViewById(R.id.ll_game);
        ll_other = findViewById(R.id.ll_other);
        ll_music = findViewById(R.id.ll_music);
        ll_settings = findViewById(R.id.ll_settings);
        ll_online = findViewById(R.id.ll_online);
        ll_download = findViewById(R.id.ll_download);

        tv_game = findViewById(R.id.tv_game);
        tv_settings = findViewById(R.id.tv_settings);
        tv_image = findViewById(R.id.tv_image);
        tv_music = findViewById(R.id.tv_music);
        tv_video = findViewById(R.id.tv_video);
        tv_other = findViewById(R.id.tv_other);
        tv_online = findViewById(R.id.tv_online);
        tv_download = findViewById(R.id.tv_download);

        // 统一绑定焦点监听
        setFocusListener(ll_video,tv_video);
        setFocusListener(ll_image,tv_image);
        setFocusListener(ll_game,tv_game);
        setFocusListener(ll_other,tv_other);
        setFocusListener(ll_music,tv_music);
        setFocusListener(ll_settings,tv_settings);
        setFocusListener(ll_online,tv_online);
        setFocusListener(ll_download,tv_download);
        ll_game.requestFocus();

        tv_time = findViewById(R.id.tv_time);
        ivSdCard = findViewById(R.id.im_sdcard);
        ivWifi = findViewById(R.id.im_wifi);
        ivBattery = findViewById(R.id.im_battery);
        ivCharging = findViewById(R.id.im_charging);
        tvBattery = findViewById(R.id.tv_battery);
        tvBattery.setVisibility(View.GONE);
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
    private void openAppByPkg(String packageName) {
        PackageManager pm = getPackageManager();
        Intent intent = pm.getLaunchIntentForPackage(packageName);
        if (intent == null) {
            Toast.makeText(this, "应用不存在", Toast.LENGTH_LONG).show();
            return;
        }
        try {
            startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "启动失败", e);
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
                } else if (ll_other.hasFocus()) {
                    Intent intent = new Intent(this,OtherAppActivity.class);
                    startActivity(intent);
                    return true; //other app
                }else if (ll_music.hasFocus()) {
                    //openApp();
                    launchMediaPlayer("all_storages","Music");
                    return true; // 音乐
                }else if (ll_image.hasFocus()) {
                    //openApp();
                    launchMediaPlayer("all_storages","Picture");
                    return true; // 图片
                }else if (ll_video.hasFocus()) {
                    //openApp();
                    launchMediaPlayer("all_storages","Video");
                    return true; // 视频
                }else if (ll_online.hasFocus()) {
                    if (!isWifiConnected(this)) {
                        openWifi();
                        return true;
                    }
                    openAppByPkg("org.arcadelobby.app");
                    return true; // 联机对抗
                }else if (ll_download.hasFocus()) {
                    if (!isWifiConnected(this)) {
                        openWifi();
                        return true;
                    }
                    openAppByPkg("org.downloadcenter.app");
                    return true; // 下载中心
                }

        }
        return super.onKeyDown(keyCode, event);
    }

    private void setFocusListener(View layout,TextView tv){
        layout.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus){
                layout.animate().scaleX(1.2f).scaleY(1.2f).setDuration(180).start();
                tv.setSelected(true);
            }else{
                layout.animate().scaleX(1f).scaleY(1f).setDuration(180).start();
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
        tv_time.setText(isDesktopTimeDisplayEnabled() ? formatterTime : "");
    }
    private boolean isDesktopTimeDisplayEnabled() {
        return Settings.Global.getInt(getContentResolver(), "desktop_time_display", 0) == 1;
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

        if (batteryLevel < 20) {
            // 低电量：红色电池图标
            ivBattery.setImageResource(R.drawable.ic_battery_lowbattery);
        } else {
            // 20% 及以上：满电图标
            ivBattery.setImageResource(R.drawable.ic_battery_full);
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

    /**
     * 判断当前是否已连接 WiFi
     */
    private boolean isWifiConnected(Context context) {
        if (context == null) return false;

        ConnectivityManager connManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connManager != null) {
            NetworkInfo networkInfo = connManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
            if (networkInfo != null && networkInfo.isConnected()) {
                return true;
            }
        }
        return false;
    }

    private void openWifi(){
        Intent intent = new Intent();
        intent.setComponent(new ComponentName("com.android.settings", "com.android.settings.wifi.WifiSettings"));
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
    }
}