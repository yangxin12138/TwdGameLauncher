package com.twd.twdgamelauncher;

// MyAppsDialog.java
import android.app.AlertDialog;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.AsyncTask;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.GridView;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.twd.twdgamelauncher.adapter.AppGridAdapter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MyAppsDialog implements AppGridAdapter.OnAppClickListener{
    private static final String TAG = "MyAppsDialog";

    // 在这里配置允许显示的包名白名单
    private static final Set<String> ALLOWED_PACKAGES = new HashSet<>(Arrays.asList(
            "com.example.app1",
            "com.example.app2",
            "com.example.app3",
            // 添加你需要的包名
            "com.twd.gamesetting",
            "com.xugame.gameconsoleMenu"
            // ... 更多包名
    ));

    private Context mContext;
    private AlertDialog mDialog;
    private OnAppSelectedListener mListener;

    @Override
    public void onAppClick(String packageName) {
        if (mListener != null) {
            mListener.onAppSelected(packageName);
        }
        dismiss();
    }

    public interface OnAppSelectedListener {
        void onAppSelected(String packageName);
    }

    public MyAppsDialog(Context context) {
        this.mContext = context;
    }

    public void setOnAppSelectedListener(OnAppSelectedListener listener) {
        this.mListener = listener;
    }

    public void show() {
        // 创建Dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
        View dialogView = View.inflate(mContext, R.layout.dialog_my_apps, null);
        builder.setView(dialogView);

        mDialog = builder.create();

        // 设置半透明背景
        mDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        mDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        mDialog.getWindow().setGravity(Gravity.CENTER);

        // 设置Dialog宽高
        WindowManager.LayoutParams lp = mDialog.getWindow().getAttributes();
        lp.width = (int) (mContext.getResources().getDisplayMetrics().widthPixels * 0.85);
        lp.height = (int) (mContext.getResources().getDisplayMetrics().heightPixels * 0.75);
        mDialog.getWindow().setAttributes(lp);

        // 初始化Views
        GridView gridView = dialogView.findViewById(R.id.gv_apps);
        ProgressBar progressBar = dialogView.findViewById(R.id.progress_bar);

        // 异步加载应用列表
        new LoadAppsTask(gridView, progressBar).execute();

        mDialog.show();
    }

    public void dismiss() {
        if (mDialog != null && mDialog.isShowing()) {
            mDialog.dismiss();
        }
    }

    public boolean isShowing() {
        return mDialog != null && mDialog.isShowing();
    }

    // 异步加载应用列表
    private class LoadAppsTask extends AsyncTask<Void, Void, List<AppGridAdapter.AppInfo>> {
        private GridView mGridView;
        private ProgressBar mProgressBar;

        LoadAppsTask(GridView gridView, ProgressBar progressBar) {
            this.mGridView = gridView;
            this.mProgressBar = progressBar;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            mProgressBar.setVisibility(View.VISIBLE);
            mGridView.setVisibility(View.GONE);
        }

        @Override
        protected List<AppGridAdapter.AppInfo> doInBackground(Void... voids) {
            List<AppGridAdapter.AppInfo> appList = new ArrayList<>();
            PackageManager pm = mContext.getPackageManager();

            // 获取所有已安装的应用
            List<ApplicationInfo> installedApps = pm.getInstalledApplications(PackageManager.GET_META_DATA);

            for (ApplicationInfo appInfo : installedApps) {
                String packageName = appInfo.packageName;

                // 检查是否在白名单中
                if (ALLOWED_PACKAGES.contains(packageName)) {
                    try {
                        Drawable icon = appInfo.loadIcon(pm);
                        String appName = pm.getApplicationLabel(appInfo).toString();
                        appList.add(new AppGridAdapter.AppInfo(icon, appName, packageName));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }

            return appList;
        }

        @Override
        protected void onPostExecute(List<AppGridAdapter.AppInfo> appList) {
            super.onPostExecute(appList);
            mProgressBar.setVisibility(View.GONE);

            if (appList.isEmpty()) {
                Toast.makeText(mContext, "No matching apps found", Toast.LENGTH_SHORT).show();
                mDialog.dismiss();
                return;
            }

            AppGridAdapter adapter = new AppGridAdapter(mContext, appList, MyAppsDialog.this);
            mGridView.setAdapter(adapter);
            mGridView.setVisibility(View.VISIBLE);
        }
    }

    // 动态添加包名到白名单的方法
    public static void addAllowedPackage(String packageName) {
        ALLOWED_PACKAGES.add(packageName);
    }

    // 批量添加包名
    public static void addAllowedPackages(String... packageNames) {
        ALLOWED_PACKAGES.addAll(Arrays.asList(packageNames));
    }
}
