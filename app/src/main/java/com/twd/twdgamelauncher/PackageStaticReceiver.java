package com.twd.twdgamelauncher;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.util.Log;
import java.util.HashSet;
import java.util.Set;

public class PackageStaticReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        Uri data = intent.getData();
        if (data == null) return;
        String pkgName = data.getSchemeSpecificPart();

        SharedPreferences sp = context.getSharedPreferences("app_list_sp", Context.MODE_PRIVATE);
        Set<String> addedPkgSet = new HashSet<>(sp.getStringSet("added_pkg_set", new HashSet<>()));

        if (Intent.ACTION_PACKAGE_ADDED.equals(action)) {
            addedPkgSet.add(pkgName);
            Log.i("static_pkg_rec", "【静态】新增包：" + pkgName);
        } else if (Intent.ACTION_PACKAGE_REMOVED.equals(action)) {
            addedPkgSet.remove(pkgName);
            Log.i("static_pkg_rec", "【静态】移除包：" + pkgName);
        }
        sp.edit().putStringSet("added_pkg_set", addedPkgSet).apply();
        Log.i("static_pkg_rec", "写入后读取=" + sp.getStringSet("added_pkg_set", new HashSet<>()));
    }
}
