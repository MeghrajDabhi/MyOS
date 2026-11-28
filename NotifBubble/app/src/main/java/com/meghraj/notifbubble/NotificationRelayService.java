package com.meghraj.notifbubble;

import android.service.notification.*;
import android.app.Notification;
import android.content.*;
import android.os.Build;
import java.util.*;

public class NotificationRelayService extends NotificationListenerService {
    @Override public void onNotificationPosted(StatusBarNotification sbn){
        if(sbn==null||sbn.getNotification()==null) return;
        if(getPackageName().equals(sbn.getPackageName())) return;
        Set<String> selected=getSharedPreferences(MainActivity.PREF,0).getStringSet(MainActivity.SELECTED,new HashSet<>());
        if(!selected.contains(sbn.getPackageName())) return;
        Notification n=sbn.getNotification();
        if(n.contentIntent==null) return;
        Intent i=new Intent(this,BubbleService.class);
        i.putExtra("package",sbn.getPackageName());
        i.putExtra("key",sbn.getKey());
        i.putExtra("title",n.extras==null?"":String.valueOf(n.extras.getCharSequence(Notification.EXTRA_TITLE)));
        i.putExtra("text",n.extras==null?"":String.valueOf(n.extras.getCharSequence(Notification.EXTRA_TEXT)));
        try { startService(i); } catch(Exception ignored) {}
    }
}
