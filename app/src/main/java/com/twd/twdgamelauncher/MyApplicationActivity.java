package com.twd.twdgamelauncher;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.ComponentName;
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
import android.widget.AdapterView;
import android.view.View;
import android.widget.GridView;
import androidx.appcompat.app.AppCompatActivity;
import com.twd.twdgamelauncher.adapter.ApplicationAdapter;
import java.util.ArrayList;
import java.util.HashSet;
import android.widget.Toast;
import java.util.List;
import java.util.Set;

public class MyApplicationActivity extends AppCompatActivity {
    GridView gridView ;
    ApplicationAdapter adapter;
    Context context;
    private PackageUiRefreshReceiver uiRefreshReceiver;
    // Adapter数据源
    private final List<ResolveInfo> showAppList = new ArrayList<>();
    private int lastClickedPos = -1;
    private int currentSelectedPos = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_application);
        context = this;
        // 只new一次adapter，传入空数据源
        adapter = new ApplicationAdapter(this, showAppList);
        gridView = findViewById(R.id.gridView);
        gridView.setAdapter(adapter);
        loadAppList();

        gridView.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= showAppList.size()) return;

            if (position != currentSelectedPos) {
                currentSelectedPos = position;
                adapter.setSelectedPos(position);
                view.setSelected(true);
                for (int i = 0; i < gridView.getChildCount(); i++) {
                    View child = gridView.getChildAt(i);
                    int childPos = gridView.getPositionForView(child);
                    child.setSelected(childPos == position);
                }
            } else {
                // 第二次点击同一项：打开
                ResolveInfo app = showAppList.get(position);
                openApp(app.activityInfo.packageName, app.activityInfo.name);
            }
        });

        gridView.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                currentSelectedPos = pos;
                adapter.setSelectedPos(pos);
            }
            @Override public void onNothingSelected(AdapterView<?> p) { }
        });

// 卸载按钮：
        findViewById(R.id.btn_uninstall).setOnClickListener(v -> {
            if (currentSelectedPos < 0 || currentSelectedPos >= showAppList.size()) {
                Toast.makeText(this, "请先选择一个应用", Toast.LENGTH_SHORT).show();
                return;
            }
            uninstallSelected(currentSelectedPos);
        });

// 确认按钮：
        findViewById(R.id.btn_confirm).setOnClickListener(v -> {
            if (currentSelectedPos < 0 || currentSelectedPos >= showAppList.size()) {
                Toast.makeText(this, "请先选择一个应用", Toast.LENGTH_SHORT).show();
                return;
            }
            ResolveInfo app = showAppList.get(currentSelectedPos);
            openApp(app.activityInfo.packageName, app.activityInfo.name);
        });

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }

    private void uninstallSelected(int pos) {
        if (pos < 0 || pos >= showAppList.size()) return;
        ResolveInfo app = showAppList.get(pos);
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
        loadAppList();
    }
    private final Set<String> hiddenPackageSet = new HashSet<String>(){{
        add("com.android.settings");   // 系统设置
    }};
    private void loadAppList(){
        PackageManager pm = getPackageManager();
        showAppList.clear();

        String selfPkg = getPackageName();

        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> allApps = pm.queryIntentActivities(intent, 0);

        Intent leanbackIntent = new Intent(Intent.ACTION_MAIN);
        leanbackIntent.addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
        List<ResolveInfo> leanbackApps = pm.queryIntentActivities(leanbackIntent, 0);

        Set<String> seenPkg = new HashSet<>();
        for (ResolveInfo ri : allApps) {
            String pkg = ri.activityInfo.packageName;
            if (pkg.equals(selfPkg)) continue;          // 屏蔽 Launcher 自己
            if (hiddenPackageSet.contains(pkg)) continue; // 屏蔽设置等
            if (seenPkg.contains(pkg)) continue;
            seenPkg.add(pkg);
            showAppList.add(ri);
        }
        for (ResolveInfo ri : leanbackApps) {
            String pkg = ri.activityInfo.packageName;
            if (pkg.equals(selfPkg)) continue;
            if (hiddenPackageSet.contains(pkg)) continue;
            if (seenPkg.contains(pkg)) continue;
            seenPkg.add(pkg);
            showAppList.add(ri);
        }

        adapter.notifyDataSetChanged();
        currentSelectedPos = -1;
        lastClickedPos = -1;
        adapter.setSelectedPos(-1);
        Log.i("loadAppList", "列表size=" + showAppList.size());
    }

    public class PackageUiRefreshReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            Uri data = intent.getData();
            if (data == null) return;
            String pkgName = data.getSchemeSpecificPart();
            String action = intent.getAction();
            Log.i("ui_refresh_receiver", action + " -> " + pkgName);
            runOnUiThread(() -> loadAppList());
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // 遥控器场景用 getSelectedItemPosition，鼠标场景用 currentSelectedPos
        int pos = gridView.getSelectedItemPosition();
        if (pos == GridView.INVALID_POSITION) pos = currentSelectedPos;
        if (pos == GridView.INVALID_POSITION) pos = adapter.getSelectedPos();

        switch (keyCode) {
            case KeyEvent.KEYCODE_BUTTON_A:
                if (pos < 0 || pos >= showAppList.size()) return true;
                ResolveInfo app = showAppList.get(pos);
                openApp(app.activityInfo.packageName, app.activityInfo.name);
                return true;
            case KeyEvent.KEYCODE_BUTTON_X:
                if (pos < 0 || pos >= showAppList.size()) return true;
                uninstallSelected(pos);
                return true;
            case KeyEvent.KEYCODE_BACK:
                finish();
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
                        loadAppList();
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
