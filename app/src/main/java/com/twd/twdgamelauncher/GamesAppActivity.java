package com.twd.twdgamelauncher;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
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
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.twd.twdgamelauncher.adapter.GamesAdapter;
import com.twd.twdgamelauncher.adapter.GamesWhiteListRes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GamesAppActivity extends AppCompatActivity {

    GridView games_gridView;
    GamesAdapter adapter;
    Context context;
    private SharedPreferences game_sp;
    private final List<String[]> game_whiteComponentList = new ArrayList<String[]>() {{
        add(new String[]{"com.xugame.gameconsoleMenu",
                "com.xugame.gameconsole.activity.localgamelist.PSPGameListActivity"});
        add(new String[]{"com.xugame.gameconsoleMenu",
                "com.xugame.gameconsole.activity.home.NewLocalGameScanActivity"});
        add(new String[]{"com.seefun.nds",
                "com.dsemu.drastic.DraSticActivity"});
    }};
    private int lastClickedPos = -1;
    private int currentSelectedPos = -1;

    private PackageUiRefreshReceiver uiRefreshReceiver;
    private final List<ResolveInfo> showGameList = new ArrayList<>();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_games_app);
        context = this;
        game_sp = getSharedPreferences("games_list_sp", Context.MODE_PRIVATE);

        adapter = new GamesAdapter(this,showGameList);
        games_gridView = findViewById(R.id.games_gridView);
        games_gridView.setAdapter(adapter);
        loadGameList();

        games_gridView.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= showGameList.size()) return;

            if (position != adapter.getSelectedPos()) {
                // 第一次点击：只选中
                adapter.setSelectedPos(position);
                currentSelectedPos = position;
            } else {
                // 第二次点击同一项：打开
                ResolveInfo app = showGameList.get(position);
                openApp(app.activityInfo.packageName, app.activityInfo.name);
            }
        });
        games_gridView.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                for (int i = 0; i < parent.getChildCount(); i++) {
                    View child = parent.getChildAt(i);
                    View content = child.findViewById(R.id.itemContent);
                    if (content != null) {
                        content.animate().scaleX(1f).scaleY(1f).setDuration(180).start();
                    }
                }
                if (view != null) {
                    View content = view.findViewById(R.id.itemContent);
                    if (content != null) {
                        content.animate().scaleX(1.2f).scaleY(1.2f).setDuration(180).start();
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        // 卸载按钮：
        findViewById(R.id.btn_uninstall).setOnClickListener(v -> {
            if (currentSelectedPos < 0 || currentSelectedPos >= showGameList.size()) {
                Toast.makeText(this, "请先选择一个应用", Toast.LENGTH_SHORT).show();
                return;
            }
            uninstallSelected(currentSelectedPos);
        });

// 确认按钮：
        findViewById(R.id.btn_confirm).setOnClickListener(v -> {
            if (currentSelectedPos < 0 || currentSelectedPos >= showGameList.size()) {
                Toast.makeText(this, "请先选择一个应用", Toast.LENGTH_SHORT).show();
                return;
            }
            ResolveInfo app = showGameList.get(currentSelectedPos);
            openApp(app.activityInfo.packageName, app.activityInfo.name);
        });

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }
    private void uninstallSelected(int pos) {
        if (pos < 0 || pos >= showGameList.size()) return;
        ResolveInfo app = showGameList.get(pos);
        PackageManager manager = getPackageManager();
        String packageName = app.activityInfo.packageName;
        try {
            ApplicationInfo ai = manager.getApplicationInfo(packageName, 0);
            String appName = (String) ai.loadLabel(manager);
            Drawable appIcon = app.activityInfo.loadIcon(manager);
            if (appName != null && appIcon != null) {
                showUninstallDialog(packageName, appName, appIcon);
            }
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
    }
    private void openApp(String packageName, String className) {
        try {
            Intent intent = new Intent();
            intent.setClassName(packageName, className);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "打开失败", Toast.LENGTH_SHORT).show();
        }
    }
    @Override
    protected void onStart() {
        super.onStart();
        uiRefreshReceiver = new PackageUiRefreshReceiver();
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_PACKAGE_ADDED);
        filter.addAction(Intent.ACTION_PACKAGE_REMOVED);
        filter.addAction(Intent.ACTION_PACKAGE_REPLACED);
        filter.addDataScheme("package");
        registerReceiver(uiRefreshReceiver, filter);
    }
    @Override
    protected void onStop() {
        super.onStop();
        if(uiRefreshReceiver != null){
            unregisterReceiver(uiRefreshReceiver);
        }
    }
    @Override
    protected void onResume() {
        super.onResume();
        loadGameList();
    }
    public class PackageUiRefreshReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            Uri data = intent.getData();
            if (data == null) return;
            String pkgName = data.getSchemeSpecificPart();

            // 直接在本 receiver 里更新 SP，保证"先写后读"
            SharedPreferences sp = context.getSharedPreferences("games_list_sp", Context.MODE_PRIVATE);
            Set<String> addedPkgSet = new HashSet<>(sp.getStringSet("added_pkg_set", new HashSet<>()));

            if (Intent.ACTION_PACKAGE_ADDED.equals(action)) {
                addedPkgSet.add(pkgName);
                Log.i("ui_refresh_receiver", "新增包：" + pkgName);
            } else if (Intent.ACTION_PACKAGE_REMOVED.equals(action)) {
                addedPkgSet.remove(pkgName);
                Log.i("ui_refresh_receiver", "移除包：" + pkgName);
            } else if (Intent.ACTION_PACKAGE_REPLACED.equals(action)) {
                // 替换不用改 set
            }

            sp.edit().putStringSet("added_pkg_set", addedPkgSet).apply();

            runOnUiThread(() -> loadGameList());
        }
    }

    private void loadGameList(){
        // 每次读取SP，新建局部集合
        Set<String> addedPkgSet = new HashSet<>(game_sp.getStringSet("added_pkg_set", new HashSet<String>()));
        Log.i("loadAppList", "addedPkgSet=" + addedPkgSet);
        PackageManager pm = getPackageManager();
        showGameList.clear();

        Set<String> shownComponentSet = new HashSet<>(); // component 去重

        // ---- 1. 固定白名单（同包可多条）----
        for (String[] entry : game_whiteComponentList) {
            String pkg = entry[0];
            String cls = entry[1];
            ResolveInfo ri = resolveWhiteEntry(pm, pkg, cls);
            if (ri == null) continue;
            String key = GamesWhiteListRes.componentKey(
                    ri.activityInfo.packageName, ri.activityInfo.name);
            if (shownComponentSet.add(key)) {
                showGameList.add(ri);
            }
        }

        // ---- 2. 新增包（按包名，每包一次）----
        List<String> addedList = new ArrayList<>(addedPkgSet);
        Collections.sort(addedList);
        for (String pkg : addedList) {
            ResolveInfo ri = resolveLauncherActivity(pm, pkg);
            if (ri == null) continue;
            String key = GamesWhiteListRes.componentKey(
                    ri.activityInfo.packageName, ri.activityInfo.name);
            if (shownComponentSet.add(key)) {
                showGameList.add(ri);
            }
        }

        adapter.notifyDataSetChanged();
        Log.i("loadAppList", "列表size=" + showGameList.size());
    }

    /** 白名单条目：指定了 cls 直接构造 ResolveInfo；cls==null 走 launcher 查询 */
    private ResolveInfo resolveWhiteEntry(PackageManager pm, String pkg, String cls) {
        if (cls != null) {
            try {
                ActivityInfo ai = pm.getActivityInfo(new ComponentName(pkg, cls), 0);
                ResolveInfo ri = new ResolveInfo();
                ri.activityInfo = ai;
                return ri;
            } catch (PackageManager.NameNotFoundException e) {
                Log.d("AppLoad", pkg + "/" + cls + " 不存在");
                return null;
            }
        }
        return resolveLauncherActivity(pm, pkg);
    }

    private ResolveInfo resolveLauncherActivity(PackageManager pm, String pkgName) {
        try {
            pm.getPackageInfo(pkgName, PackageManager.GET_ACTIVITIES);
        } catch (PackageManager.NameNotFoundException e) {
            Log.d("AppLoad", pkgName + " 不存在");
            return null;
        }
        Intent intentCheck = new Intent(Intent.ACTION_MAIN);
        intentCheck.addCategory(Intent.CATEGORY_LAUNCHER);
        intentCheck.setPackage(pkgName);
        List<ResolveInfo> resList = pm.queryIntentActivities(intentCheck, 0);
        if (resList.isEmpty()) {
            Intent intentLean = new Intent(Intent.ACTION_MAIN);
            intentLean.addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
            intentLean.setPackage(pkgName);
            resList = pm.queryIntentActivities(intentLean, 0);
        }
        return resList.isEmpty() ? null : resList.get(0);
    }
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        int pos = games_gridView.getSelectedItemPosition();
        if (pos == GridView.INVALID_POSITION || pos >= showGameList.size()){
            return super.onKeyDown(keyCode, event);
        }
        ResolveInfo app = showGameList.get(pos);
        PackageManager manager = getPackageManager();
        String packageName = app.activityInfo.packageName;

        switch (keyCode){
            case KeyEvent.KEYCODE_BUTTON_A:
                String className = app.activityInfo.name;
                try {
                    Intent intent = new Intent();
                    intent.setClassName(packageName,className);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                }catch (Exception e){
                    e.printStackTrace();
                }
                return true;
            case KeyEvent.KEYCODE_BUTTON_X:
                // X键卸载弹窗
                String appName = null;
                Drawable appIcon = null;
                try {
                    ApplicationInfo applicationInfo = manager.getApplicationInfo(packageName,0);
                    appName = (String) applicationInfo.loadLabel(manager);
                    appIcon = app.activityInfo.loadIcon(manager);
                    if (appName!=null && appIcon != null){
                        showUninstallDialog(packageName,appName,appIcon);
                    }
                } catch (PackageManager.NameNotFoundException e) {
                    e.printStackTrace();
                }
                return true;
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
                        loadGameList();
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
}