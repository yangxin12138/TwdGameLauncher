package com.twd.twdgamelauncher;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.GridView;
import android.content.IntentFilter;
import androidx.appcompat.app.AppCompatActivity;

import com.twd.twdgamelauncher.adapter.ApplicationAdapter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MyApplicationActivity extends AppCompatActivity {
    GridView gridView ;
    ApplicationAdapter adapter;
    int MyPosition ;
    Context context;
    // 存储用户后续新增安装的app包名（持久化SP）
    private Set<String> addedPkgSet = new HashSet<>();
    private SharedPreferences sp;

    private final List<String> whitePackageList = new ArrayList<String>(){{
        add("com.twd.gamesetting");
        add("com.xugame.gameconsoleMenu");
    }};

    private PackageChangeReceiver packageChangeReceiver;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_application);
        context = this;

        // 初始化SP，读取之前保存的新增包名
        sp = getSharedPreferences("app_list_sp", Context.MODE_PRIVATE);
        addedPkgSet = sp.getStringSet("added_pkg_set", new HashSet<String>());

        initView();
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Android5.0 动态注册安装卸载广播，完全支持
        packageChangeReceiver = new PackageChangeReceiver();
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_PACKAGE_ADDED);
        filter.addAction(Intent.ACTION_PACKAGE_REMOVED);
        filter.addAction(Intent.ACTION_PACKAGE_REPLACED); //应用升级
        filter.addDataScheme("package"); //监听包变化必须配置
        registerReceiver(packageChangeReceiver, filter);
    }

    @Override
    protected void onStop() {
        super.onStop();
        // 注销广播，防止内存泄漏
        if(packageChangeReceiver != null){
            unregisterReceiver(packageChangeReceiver);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        initView();
    }

    private void initView(){
        gridView = findViewById(R.id.gridView);
        PackageManager pm = getPackageManager();
        List<ResolveInfo> showAppList = new ArrayList<>();

        // 合并：固定白名单 + 持久化保存的新增包名
        List<String> allPkgList = new ArrayList<>();
        allPkgList.addAll(whitePackageList);
        allPkgList.addAll(addedPkgSet);


        for(String pkgName : allPkgList){
            try {
                PackageInfo pkgInfo = pm.getPackageInfo(pkgName, PackageManager.GET_ACTIVITIES);
                if(pkgInfo == null) continue;

                // 查询该包的Launcher Activity（普通/TV leanback两种都查）
                Intent intentCheck = new Intent(Intent.ACTION_MAIN);
                intentCheck.addCategory(Intent.CATEGORY_LAUNCHER);
                intentCheck.setPackage(pkgName);
                List<ResolveInfo> resList = pm.queryIntentActivities(intentCheck, 0);

                if(resList.isEmpty()){
                    Intent intentLean = new Intent(Intent.ACTION_MAIN);
                    intentLean.addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
                    intentLean.setPackage(pkgName);
                    resList = pm.queryIntentActivities(intentLean, 0);
                }

                if(!resList.isEmpty()){
                    showAppList.add(resList.get(0));
                }
            } catch (PackageManager.NameNotFoundException e) {
                Log.d("AppLoad", pkgName + " 已卸载，从列表移除");
                // 包不存在，从保存集合移除
                addedPkgSet.remove(pkgName);
            }
        }

        // 更新SP持久化
        SharedPreferences.Editor editor = sp.edit();
        editor.putStringSet("added_pkg_set", addedPkgSet);
        editor.apply();


        adapter = new ApplicationAdapter(this, showAppList);
        gridView.setAdapter(adapter);

        gridView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                    ResolveInfo app = showAppList.get(position);
                    String packageName = app.activityInfo.packageName;
                    String className = app.activityInfo.name;
                    try{
                        Intent intent = new Intent();
                        intent.setClassName(packageName,className);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                    }catch (Exception e){
                        e.printStackTrace();
                    }
            }
        });

        gridView.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                MyPosition = (int) adapter.getItemId(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        switch (keyCode) {
            case KeyEvent.KEYCODE_BUTTON_X:
                //菜单键
                Log.i("yangxin", "onKeyDown: X键被按下");
                ResolveInfo app = (ResolveInfo) adapter.getItem(MyPosition);
                String packageName = app.activityInfo.packageName;
                String appName = null;
                Drawable appIcon = null;
                PackageManager manager = getPackageManager();
                try {
                    ApplicationInfo applicationInfo = manager.getApplicationInfo(packageName,0);
                    appName = (String) applicationInfo.loadLabel(manager);
                    appIcon = app.activityInfo.loadIcon(manager);
                        if (appName!=null && appIcon != null){
                            showUninstallDialog(packageName,appName,appIcon);
                        }else {
                            Log.i("yangxin","获取不到appName和icon");
                        }
                } catch (PackageManager.NameNotFoundException e) {
                    e.printStackTrace();
                }
                break;
        }
        return super.onKeyDown(keyCode, event);
    }

    private void showUninstallDialog(String packageName,String appName,Drawable appIcon){
        UninstallDialog uninstallDialog = new UninstallDialog(this,appName,appIcon);
        uninstallDialog.setOnDialogButtonClickListener(new OnDialogButtonClickListener() {
            @Override
            public void onConfirmClick() {
                uninstallApp(packageName);
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        initView();
                        uninstallDialog.dismiss();
                    }
                },2000);

            }
            @Override
            public void onCancelClick() {
                uninstallDialog.dismiss();
            }
        });
        uninstallDialog.show();
    }

    public void uninstallApp(String packageName){
        Uri uri = Uri.fromParts("package", packageName, null);
        Intent intent = new Intent(Intent.ACTION_DELETE, uri);
        startActivity(intent);
    }

    public class PackageChangeReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if(action == null) return;
            String pkgName = intent.getData().getSchemeSpecificPart();
            Log.i("yangxin_broadcast","收到包事件："+action +" pkg:"+pkgName);
            PackageManager pm = getPackageManager();

            if(Intent.ACTION_PACKAGE_ADDED.equals(action)){
                try {
                    PackageInfo pkgInfo = pm.getPackageInfo(pkgName,0);
                    // 过滤系统预装APP，只保留用户安装第三方应用
                    boolean isSystemApp = (pkgInfo.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) !=0;
                    boolean isUpdatedSystemApp = (pkgInfo.applicationInfo.flags & ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) !=0;
                    if(!isSystemApp && !isUpdatedSystemApp){
                        //用户新安装第三方app，加入集合
                        addedPkgSet.add(pkgName);
                        //保存到SP
                        SharedPreferences.Editor editor = sp.edit();
                        editor.putStringSet("added_pkg_set", addedPkgSet);
                        editor.apply();
                        //刷新GridView
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                initView();
                            }
                        });
                    }
                } catch (PackageManager.NameNotFoundException e) {
                    e.printStackTrace();
                }
            }else if(Intent.ACTION_PACKAGE_REMOVED.equals(action)){
                //卸载，移除包名
                addedPkgSet.remove(pkgName);
                SharedPreferences.Editor editor = sp.edit();
                editor.putStringSet("added_pkg_set", addedPkgSet);
                editor.apply();
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        initView();
                    }
                });
            }else if(Intent.ACTION_PACKAGE_REPLACED.equals(action)){
                //应用升级，刷新列表
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        initView();
                    }
                });
            }
        }
    }
}