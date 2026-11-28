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
    static final String PREF="notifbubble", SELECTED="selected", SIZE="bubble_size";
    LinearLayout root;
    @Override public void onCreate(Bundle b){super.onCreate(b);build();}
    void build(){
        root=new LinearLayout(this);root.setOrientation(1);root.setPadding(24,24,24,24);root.setBackgroundColor(Color.WHITE);
        TextView title=new TextView(this);title.setText("NotifBubble");title.setTextSize(26);title.setTextColor(Color.BLACK);root.addView(title);
        TextView desc=new TextView(this);desc.setText("Choose apps to watch. Tap the bubble to activate its notification. Hold it until move mode appears, then drag to reposition. Set its size below.");desc.setTextSize(15);desc.setTextColor(Color.DKGRAY);desc.setPadding(0,12,0,12);root.addView(desc);
        Button access=new Button(this);access.setText("Enable notification access");access.setOnClickListener(v->startActivity(new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")));root.addView(access);
        Button overlay=new Button(this);overlay.setText("Allow display over other apps");overlay.setOnClickListener(v->{if(Build.VERSION.SDK_INT>=23&&!Settings.canDrawOverlays(this))startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));});root.addView(overlay);
        Button start=new Button(this);start.setText("Show / refresh bubble");start.setOnClickListener(v->{if(Build.VERSION.SDK_INT>=23&&!Settings.canDrawOverlays(this)){Toast.makeText(this,"Allow overlay permission first",Toast.LENGTH_SHORT).show();return;}startService(new Intent(this,BubbleService.class));});root.addView(start);
        TextView sizeLabel=new TextView(this);sizeLabel.setTextSize(16);sizeLabel.setTextColor(Color.BLACK);sizeLabel.setPadding(0,12,0,0);root.addView(sizeLabel);
        SeekBar sizeBar=new SeekBar(this);sizeBar.setMax(132);int current=getSharedPreferences(PREF,0).getInt(SIZE,72);current=Math.max(48,Math.min(180,current));sizeBar.setProgress(current-48);sizeLabel.setText("Bubble size: "+current+" dp");root.addView(sizeBar);
        sizeBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar s,int progress,boolean fromUser){int value=progress+48;sizeLabel.setText("Bubble size: "+value+" dp");if(fromUser)getSharedPreferences(PREF,0).edit().putInt(SIZE,value).apply();}
            public void onStartTrackingTouch(SeekBar s){}
            public void onStopTrackingTouch(SeekBar s){if(Build.VERSION.SDK_INT<23||Settings.canDrawOverlays(MainActivity.this))startService(new Intent(MainActivity.this,BubbleService.class));}
        });
        TextView apps=new TextView(this);apps.setText("Select apps to watch");apps.setTextSize(18);apps.setTextColor(Color.BLACK);apps.setPadding(0,14,0,8);root.addView(apps);
        ScrollView scroll=new ScrollView(this);LinearLayout list=new LinearLayout(this);list.setOrientation(1);scroll.addView(list);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        Set<String> selected=new HashSet<>(getSharedPreferences(PREF,0).getStringSet(SELECTED,new HashSet<>()));
        List<android.content.pm.ApplicationInfo> installed=getPackageManager().getInstalledApplications(0);
        Collections.sort(installed,(a,b)->getPackageManager().getApplicationLabel(a).toString().compareToIgnoreCase(getPackageManager().getApplicationLabel(b).toString()));
        for(android.content.pm.ApplicationInfo info:installed){
            if(info.packageName.equals(getPackageName()))continue;
            CheckBox cb=new CheckBox(this);cb.setText(getPackageManager().getApplicationLabel(info));cb.setTextColor(Color.BLACK);cb.setChecked(selected.contains(info.packageName));
            cb.setOnCheckedChangeListener((button,checked)->{Set<String>s=new HashSet<>(getSharedPreferences(PREF,0).getStringSet(SELECTED,new HashSet<>()));if(checked)s.add(info.packageName);else s.remove(info.packageName);getSharedPreferences(PREF,0).edit().putStringSet(SELECTED,s).apply();});list.addView(cb);
        }
        setContentView(root);
    }
}
