package com.twd.twdgamelauncher;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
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
import android.widget.AdapterView;
import android.widget.GridView;
import androidx.appcompat.app.AppCompatActivity;
import com.twd.twdgamelauncher.adapter.ApplicationAdapter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MyApplicationActivity extends AppCompatActivity {
    GridView gridView ;
    ApplicationAdapter adapter;
    Context context;
    private PackageUiRefreshReceiver uiRefreshReceiver;
    // Adapter数据源
    private final List<ResolveInfo> showAppList = new ArrayList<>();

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
        int pos = gridView.getSelectedItemPosition();
        if(pos == GridView.INVALID_POSITION || pos >= showAppList.size()){
            return super.onKeyDown(keyCode, event);
        }
        ResolveInfo app = showAppList.get(pos);
        PackageManager manager = getPackageManager();
        String packageName = app.activityInfo.packageName;

        switch (keyCode) {
            case KeyEvent.KEYCODE_BUTTON_A:
                // A键打开应用
                String className = app.activityInfo.name;
                try{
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
