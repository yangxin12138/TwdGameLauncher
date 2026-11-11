package com.twd.twdgamelauncher;

import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class OtherAppActivity extends AppCompatActivity {
    private static final String TAG = "OtherAppActivity";
    private ImageView im_youtube,im_facebook,im_tiktok;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_otherapp);
        initView();
    }

    private void initView(){
        im_youtube = findViewById(R.id.im_youtube);
        im_facebook = findViewById(R.id.im_facebook);
        im_tiktok = findViewById(R.id.im_tiktok);

        setFocusListener(im_youtube);
        setFocusListener(im_facebook);
        setFocusListener(im_tiktok);
        im_youtube.requestFocus();

    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        switch (keyCode){
            case KeyEvent.KEYCODE_BUTTON_A:
                Log.d(TAG, "onKeyDown: onKeyDown-------------buttonA ");
                if (im_youtube.hasFocus()) {
                    openApp("com.google.android.youtube.tv","com.google.android.apps.youtube.tv.activity.MainActivity");
                    return true; // youtube
                } else if (im_facebook.hasFocus()) {
                    openAppByPkg("com.twd.facebook");
                    return true; // facebook
                } else if (im_tiktok.hasFocus()) {
                    openAppByPkg("com.twd.tiktok");
                    return true; // tiktok
                }

        }
        return super.onKeyDown(keyCode, event);
    }


    @Override
    protected void onPause() {
        super.onPause();
    }
    @Override
    protected void onResume() {
        super.onResume();
    }

    private void setFocusListener(View layout){
        layout.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus){
                layout.animate().scaleX(1.2f).scaleY(1.2f).setDuration(180).start();
            }else{
                layout.animate().scaleX(1f).scaleY(1f).setDuration(180).start();
            }
        });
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
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        try {
            startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "启动失败", e);
        }
    }
}
