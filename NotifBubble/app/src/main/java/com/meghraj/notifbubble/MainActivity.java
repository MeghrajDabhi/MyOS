package com.meghraj.notifbubble;

import android.app.*;
import android.os.*;
import android.content.*;
import android.net.Uri;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import android.graphics.Color;
import java.util.*;

public class MainActivity extends Activity {
    static final String PREF="notifbubble", SELECTED="selected";
    LinearLayout root;
    @Override public void onCreate(Bundle b){ super.onCreate(b); build(); }
    void build(){
        root=new LinearLayout(this); root.setOrientation(1); root.setPadding(24,24,24,24); root.setBackgroundColor(Color.WHITE);
        TextView title=new TextView(this); title.setText("NotifBubble"); title.setTextSize(26); title.setTextColor(Color.BLACK); root.addView(title);
        TextView desc=new TextView(this); desc.setText("Choose apps. When a selected app posts a notification, its icon appears in a floating bubble. Tap the bubble to execute that notification's own action."); desc.setTextSize(15); desc.setTextColor(Color.DKGRAY); desc.setPadding(0,12,0,16); root.addView(desc);
        Button access=new Button(this); access.setText("Enable notification access"); access.setOnClickListener(v->startActivity(new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"))); root.addView(access);
        Button overlay=new Button(this); overlay.setText("Allow display over other apps"); overlay.setOnClickListener(v->{ if(Build.VERSION.SDK_INT>=23&&!Settings.canDrawOverlays(this)) startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:"+getPackageName()))); }); root.addView(overlay);
        Button start=new Button(this); start.setText("Show / refresh bubble"); start.setOnClickListener(v->{ if(Build.VERSION.SDK_INT>=23&&!Settings.canDrawOverlays(this)){Toast.makeText(this,"Allow overlay permission first",0).show();return;} startService(new Intent(this,BubbleService.class)); }); root.addView(start);
        TextView apps=new TextView(this); apps.setText("Select apps to watch"); apps.setTextSize(18); apps.setTextColor(Color.BLACK); apps.setPadding(0,18,0,8); root.addView(apps);
        ScrollView scroll=new ScrollView(this); LinearLayout list=new LinearLayout(this); list.setOrientation(1); scroll.addView(list); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        Set<String> selected=getSharedPreferences(PREF,0).getStringSet(SELECTED,new HashSet<>());
        List<android.content.pm.ApplicationInfo> installed=getPackageManager().getInstalledApplications(0);
        Collections.sort(installed,(a,b)->getPackageManager().getApplicationLabel(a).toString().compareToIgnoreCase(getPackageManager().getApplicationLabel(b).toString()));
        for(android.content.pm.ApplicationInfo info:installed){
            if(info.packageName.equals(getPackageName())) continue;
            CheckBox cb=new CheckBox(this); cb.setText(getPackageManager().getApplicationLabel(info)); cb.setTextColor(Color.BLACK); cb.setChecked(selected.contains(info.packageName));
            cb.setOnCheckedChangeListener((button,checked)->{ Set<String> s=new HashSet<>(getSharedPreferences(PREF,0).getStringSet(SELECTED,new HashSet<>())); if(checked)s.add(info.packageName);else s.remove(info.packageName);getSharedPreferences(PREF,0).edit().putStringSet(SELECTED,s).apply(); }); list.addView(cb);
        }
        setContentView(root);
    }
}
