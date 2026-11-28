package com.meghraj.notifbubble;

import android.service.notification.*;
import android.app.*;
import android.content.*;
import java.util.concurrent.ConcurrentHashMap;

public class NotificationRelayService extends NotificationListenerService {
    static final ConcurrentHashMap<String,PendingIntent> ACTIONS=new ConcurrentHashMap<>();
    static boolean open(String key){ PendingIntent p=ACTIONS.get(key); if(p==null)return false; try{p.send();return true;}catch(Exception ignored){return false;} }
    @Override public void onNotificationPosted(StatusBarNotification sbn){
        if(sbn==null||sbn.getNotification()==null)return;
        if(getPackageName().equals(sbn.getPackageName()))return;
        if(sbn.getNotification().contentIntent==null)return;
        ACTIONS.put(sbn.getKey(),sbn.getNotification().contentIntent);
        if(ACTIONS.size()>300)ACTIONS.clear();
        java.util.Set<String> selected=getSharedPreferences(MainActivity.PREF,0).getStringSet(MainActivity.SELECTED,new java.util.HashSet<>());
        if(!selected.contains(sbn.getPackageName()))return;
        Intent i=new Intent(this,BubbleService.class).putExtra("package",sbn.getPackageName()).putExtra("key",sbn.getKey());
        try{startService(i);}catch(Exception ignored){}
    }
    @Override public void onNotificationRemoved(StatusBarNotification sbn){if(sbn!=null)ACTIONS.remove(sbn.getKey());}
}
