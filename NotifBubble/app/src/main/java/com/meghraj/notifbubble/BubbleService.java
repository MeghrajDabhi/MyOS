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
    final Handler handler=new Handler(Looper.getMainLooper());
    Runnable longPress;
    boolean dragging=false,moved=false,longPressed=false;
    float downX,downY; int originX,originY,bubbleSize=72;
    @Override public void onCreate(){super.onCreate();wm=(WindowManager)getSystemService(WINDOW_SERVICE);}
    @Override public int onStartCommand(Intent intent,int flags,int id){
        if(intent!=null){String p=intent.getStringExtra("package"),k=intent.getStringExtra("key");if(p!=null)pkg=p;if(k!=null)key=k;}
        if(Build.VERSION.SDK_INT>=23&&!Settings.canDrawOverlays(this)){stopSelf();return START_NOT_STICKY;}
        bubbleSize=getSharedPreferences(MainActivity.PREF,0).getInt(MainActivity.SIZE,72);
        if(bubble==null)createBubble();else{lp.width=bubbleSize;lp.height=bubbleSize;setIconPadding();wm.updateViewLayout(bubble,lp);}
        updateIcon();return START_STICKY;
    }
    void setIconPadding(){int pad=Math.max(4,bubbleSize/7);bubble.setPadding(pad,pad,pad,pad);bubble.setScaleType(ImageView.ScaleType.FIT_CENTER);}
    void createBubble(){
        bubble=new ImageView(this);setIconPadding();
        android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();bg.setShape(android.graphics.drawable.GradientDrawable.OVAL);bg.setColor(0xff252a34);bg.setStroke(2,0xffe2e6ef);bubble.setBackground(bg);
        bubble.setImageResource(android.R.drawable.ic_dialog_info);
        int type=Build.VERSION.SDK_INT>=26?WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY:WindowManager.LayoutParams.TYPE_PHONE;
        lp=new WindowManager.LayoutParams(bubbleSize,bubbleSize,type,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);
        android.content.SharedPreferences prefs=getSharedPreferences(MainActivity.PREF,0);
        lp.gravity=Gravity.TOP|Gravity.END;lp.x=prefs.getInt("bubble_x",24);lp.y=prefs.getInt("bubble_y",220);
        bubble.setOnTouchListener((v,e)->{
            switch(e.getAction()){
                case MotionEvent.ACTION_DOWN:
                    downX=e.getRawX();downY=e.getRawY();originX=lp.x;originY=lp.y;moved=false;longPressed=false;dragging=false;
                    longPress=()->{longPressed=true;dragging=true;v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);Toast.makeText(this,"Move mode: drag to reposition",Toast.LENGTH_SHORT).show();};
                    handler.postDelayed(longPress,ViewConfiguration.getLongPressTimeout());
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if(!dragging){
                        int slop=ViewConfiguration.get(this).getScaledTouchSlop();
                        if(Math.abs(e.getRawX()-downX)>slop||Math.abs(e.getRawY()-downY)>slop)handler.removeCallbacks(longPress);
                        return true;
                    }
                    moved=true;lp.x=Math.max(0,originX-(int)(e.getRawX()-downX));lp.y=Math.max(0,originY+(int)(e.getRawY()-downY));wm.updateViewLayout(bubble,lp);return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    handler.removeCallbacks(longPress);
                    if(longPressed){getSharedPreferences(MainActivity.PREF,0).edit().putInt("bubble_x",lp.x).putInt("bubble_y",lp.y).apply();}
                    else if(!moved)openNotification();
                    dragging=false;return true;
            }return true;
        });
        wm.addView(bubble,lp);
    }
    void updateIcon(){if(bubble==null)return;try{Drawable d=getPackageManager().getApplicationIcon(pkg);bubble.setImageDrawable(d);}catch(Exception e){bubble.setImageResource(android.R.drawable.ic_dialog_info);}bubble.setContentDescription("Notification: "+pkg);}
    void openNotification(){if(NotificationRelayService.open(key))return;try{Intent app=getPackageManager().getLaunchIntentForPackage(pkg);if(app!=null){app.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(app);}}catch(Exception ignored){}}
    @Override public void onDestroy(){handler.removeCallbacksAndMessages(null);if(bubble!=null){try{wm.removeView(bubble);}catch(Exception ignored){}bubble=null;}super.onDestroy();}
    @Override public IBinder onBind(Intent i){return null;}
}
