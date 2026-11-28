package com.meghraj.notifbubble;

import android.app.*;
import android.content.*;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

public class BubbleService extends Service {
    WindowManager wm; ImageView bubble; WindowManager.LayoutParams lp;
    String pkg="",key="";
    @Override public void onCreate(){super.onCreate();wm=(WindowManager)getSystemService(WINDOW_SERVICE);}
    @Override public int onStartCommand(Intent intent,int flags,int id){
        if(intent!=null){String p=intent.getStringExtra("package"),k=intent.getStringExtra("key");if(p!=null)pkg=p;if(k!=null)key=k;}
        if(Build.VERSION.SDK_INT>=23&&!Settings.canDrawOverlays(this)){stopSelf();return START_NOT_STICKY;}
        if(bubble==null)createBubble();updateIcon();return START_STICKY;
    }
    void createBubble(){
        bubble=new ImageView(this);bubble.setPadding(10,10,10,10);
        android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();bg.setShape(android.graphics.drawable.GradientDrawable.OVAL);bg.setColor(0xff252a34);bg.setStroke(2,0xffe2e6ef);bubble.setBackground(bg);
        bubble.setImageResource(android.R.drawable.ic_dialog_info);
        int type=Build.VERSION.SDK_INT>=26?WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY:WindowManager.LayoutParams.TYPE_PHONE;
        lp=new WindowManager.LayoutParams(64,64,type,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);
        lp.gravity=Gravity.TOP|Gravity.END;lp.x=24;lp.y=220;
        bubble.setOnTouchListener(new View.OnTouchListener(){float sx,sy;int ox,oy;boolean moved;
            public boolean onTouch(View v,MotionEvent e){switch(e.getAction()){
            case MotionEvent.ACTION_DOWN:sx=e.getRawX();sy=e.getRawY();ox=lp.x;oy=lp.y;moved=false;return true;
            case MotionEvent.ACTION_MOVE:float dx=e.getRawX()-sx,dy=e.getRawY()-sy;if(Math.abs(dx)+Math.abs(dy)>8)moved=true;lp.x=Math.max(0,ox-(int)dx);lp.y=Math.max(0,oy+(int)dy);wm.updateViewLayout(bubble,lp);return true;
            case MotionEvent.ACTION_UP:if(!moved)openNotification();return true;}return true;}});
        wm.addView(bubble,lp);
    }
    void updateIcon(){if(bubble==null)return;try{Drawable d=getPackageManager().getApplicationIcon(pkg);bubble.setImageDrawable(d);}catch(Exception e){bubble.setImageResource(android.R.drawable.ic_dialog_info);}bubble.setContentDescription("Notification: "+pkg);}
    void openNotification(){if(NotificationRelayService.open(key))return;try{Intent app=getPackageManager().getLaunchIntentForPackage(pkg);if(app!=null){app.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(app);}}catch(Exception ignored){}}
    @Override public void onDestroy(){if(bubble!=null){try{wm.removeView(bubble);}catch(Exception ignored){}bubble=null;}super.onDestroy();}
    @Override public IBinder onBind(Intent i){return null;}
}
