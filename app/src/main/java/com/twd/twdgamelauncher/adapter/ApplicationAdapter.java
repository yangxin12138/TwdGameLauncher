package com.twd.twdgamelauncher.adapter;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.twd.twdgamelauncher.R;

import java.util.List;

/**
 * @Author:Yangxin
 * @Description:
 * @time: Create in 16:55 2024/5/21
 */
public class ApplicationAdapter extends BaseAdapter {

    private Context context;
    private List<ResolveInfo> appList;
    private int selectedPos = -1;
    public ApplicationAdapter(Context context, List<ResolveInfo> appList) {
        this.context = context;
        this.appList = appList;
    }
    public void setSelectedPos(int pos) {
        if (pos == selectedPos) return;
        selectedPos = pos;
        //notifyDataSetChanged();
    }
    public int getSelectedPos() {
        return selectedPos;
    }
    @Override
    public int getCount() {
        return appList.size();
    }

    @Override
    public Object getItem(int position) {
        return appList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ResolveInfo app = appList.get(position);
        PackageManager manager = context.getPackageManager();
        ViewHold viewHold = null;
        if (convertView == null){
            convertView = View.inflate(context,R.layout.index_item_layout,null);
            viewHold = new ViewHold();
            viewHold.tv_name = convertView.findViewById(R.id.appName);
            viewHold.iv_icon = convertView.findViewById(R.id.appIcon);
            viewHold.content = convertView.findViewById(R.id.itemContent);
            convertView.setTag(viewHold);
        }else {
            viewHold = (ViewHold) convertView.getTag();
        }
        viewHold.packageName = app.activityInfo.packageName;
        View content = viewHold.content;
        ViewHold finalViewHold = viewHold;
        convertView.setOnFocusChangeListener((v, hasFocus) -> {
            float scale = hasFocus ? 1.2f : 1f;
            content.animate().scaleX(scale).scaleY(scale).setDuration(180).start();
            finalViewHold.tv_name.setSelected(hasFocus); // 让 marquee 跑起来
        });
        Integer iconRes = WhiteListRes.WHITE_ICON_MAP.get(viewHold.packageName);
        Integer labelRes = WhiteListRes.WHITE_LABEL_MAP.get(viewHold.packageName);

        if (iconRes != null && labelRes != null) {
            viewHold.tv_name.setText(context.getString(labelRes));
            viewHold.iv_icon.setImageResource(iconRes);
        } else {
            try {
                ApplicationInfo applicationInfo = manager.getApplicationInfo(viewHold.packageName, 0);
                String appName = (String) applicationInfo.loadLabel(manager);
                viewHold.tv_name.setText(appName);
                viewHold.iv_icon.setImageDrawable(app.activityInfo.loadIcon(manager));
            } catch (PackageManager.NameNotFoundException e) {
                e.printStackTrace();
            }
        }
        convertView.setSelected(position == selectedPos);
        return convertView;
    }

    public class ViewHold {
        public void setTv_name(TextView tv_name) {
            this.tv_name = tv_name;
        }
        public View content;
        public TextView tv_name;
        public ImageView iv_icon;
        public String packageName;
    }
}
