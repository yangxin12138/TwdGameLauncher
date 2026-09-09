package com.twd.twdgamelauncher.adapter;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.twd.twdgamelauncher.R;

import java.util.List;

public class AppGridAdapter extends BaseAdapter {
    private Context mContext;
    private List<AppInfo> mAppList;
    private LayoutInflater mInflater;
    private OnAppClickListener mClickListener;
    private String TAG = "AppGridAdapter";
    public AppGridAdapter(Context context, List<AppInfo> appList,OnAppClickListener listener) {
        this.mContext = context;
        this.mAppList = appList;
        this.mInflater = LayoutInflater.from(context);
        this.mClickListener = listener;
    }

    @Override
    public int getCount() {
        return mAppList != null ? mAppList.size() : 0;
    }

    @Override
    public Object getItem(int position) {
        return mAppList != null ? mAppList.get(position) : null;
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = mInflater.inflate(R.layout.item_app_grid, parent, false);
            holder = new ViewHolder();
            holder.content = convertView.findViewById(R.id.ll_item_content);
            holder.icon = convertView.findViewById(R.id.iv_app_icon);
            holder.name = convertView.findViewById(R.id.tv_app_name);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        AppInfo appInfo = mAppList.get(position);
        holder.icon.setImageDrawable(appInfo.getIcon());
        holder.name.setText(appInfo.getAppName());
        convertView.setOnKeyListener((v, keyCode, event) -> {
            if (event.getAction() == KeyEvent.ACTION_DOWN &&
                    (keyCode == KeyEvent.KEYCODE_BUTTON_A || keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER)) {
                // 直接调用监听器
                if (mClickListener != null) {
                    mClickListener.onAppClick(mAppList.get(position).getPackageName());
                }
                return true;
            }
            return false;
        });

        convertView.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus){
                    holder.content.setBackground(mContext.getDrawable(R.drawable.item_bg));
                    holder.name.setTextColor(mContext.getResources().getColor(R.color.white));
                }else {
                    holder.content.setBackground(null);
                    holder.name.setTextColor(mContext.getResources().getColor(R.color.itembg));
                }
            }
        });
        return convertView;
    }
    // 添加接口
    public interface OnAppClickListener {
        void onAppClick(String packageName);
    }
    static class ViewHolder {
        ImageView icon;
        TextView name;
        LinearLayout content;
    }

    public static class AppInfo {
        private Drawable icon;
        private String appName;
        private String packageName;

        public AppInfo(Drawable icon, String appName, String packageName) {
            this.icon = icon;
            this.appName = appName;
            this.packageName = packageName;
        }

        public Drawable getIcon() { return icon; }
        public String getAppName() { return appName; }
        public String getPackageName() { return packageName; }
    }
}
