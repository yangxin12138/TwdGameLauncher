package com.twd.twdgamelauncher;

import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.twd.twdgamelauncher.utils.TimeUpdateManager;

public class MainActivity extends AppCompatActivity {

    FrameLayout flLocalGame;
    FrameLayout flOnlineGame;
    FrameLayout flSetting;
    FrameLayout flFiles;
    FrameLayout flYoutube;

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
    }
}