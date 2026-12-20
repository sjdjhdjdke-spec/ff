package com.kuro.ffpanel;

import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.view.*;
import android.widget.*;

public class FloatingPanelService extends Service {
    private WindowManager wm;
    private View bubble, panel;
    private ManualAimGuideView guide;
    private WindowManager.LayoutParams bubbleLp, guideLp;
    private int type;
    private SharedPreferences prefs;

    @Override public void onCreate() {
        super.onCreate();
        wm = (WindowManager)getSystemService(WINDOW_SERVICE);
        prefs = getSharedPreferences("kuro_panel_settings", MODE_PRIVATE);
        type = Build.VERSION.SDK_INT >= 26
            ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            : WindowManager.LayoutParams.TYPE_PHONE;
        createBubble();
        if (prefs.getBoolean("aim_guide", false)) showGuide();
    }

    private void createBubble() {
        TextView logo = new TextView(this);
        logo.setText("K"); logo.setTextColor(Color.WHITE); logo.setTextSize(22);
        logo.setGravity(Gravity.CENTER); logo.setBackground(round(0xFFE51D3E,100));
        bubble = logo;
        bubbleLp = new WindowManager.LayoutParams(dp(54),dp(54),type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        bubbleLp.gravity=Gravity.RIGHT|Gravity.CENTER_VERTICAL; bubbleLp.x=dp(10);
        bubble.setOnTouchListener(new View.OnTouchListener() {
            float sx,sy; int ox,oy; boolean moved;
            public boolean onTouch(View v,MotionEvent e) {
                if(e.getAction()==MotionEvent.ACTION_DOWN){sx=e.getRawX();sy=e.getRawY();ox=bubbleLp.x;oy=bubbleLp.y;moved=false;return true;}
                if(e.getAction()==MotionEvent.ACTION_UP){if(!moved)togglePanel();return true;}
                if(e.getAction()==MotionEvent.ACTION_MOVE){
                    float dx=e.getRawX()-sx,dy=e.getRawY()-sy;
                    if(Math.abs(dx)+Math.abs(dy)>12)moved=true;
                    if(moved){bubbleLp.x=Math.max(0,ox-(int)dx);bubbleLp.y=oy+(int)dy;try{wm.updateViewLayout(bubble,bubbleLp);}catch(Exception ignored){}}
                    return true;
                } return true;
            }
        });
        wm.addView(bubble,bubbleLp);
    }

    private void togglePanel() {
        if(panel!=null){try{wm.removeView(panel);}catch(Exception ignored){}panel=null;return;}
        LinearLayout box=new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(14),dp(12),dp(14),dp(12)); box.setBackground(round(0xF019191F,18));
        TextView head=new TextView(this); head.setText("KURO QUICK PANEL   ×");
        head.setTextColor(0xFFFF4058);head.setTextSize(17);head.setPadding(0,0,0,dp(8));
        head.setOnClickListener(v->togglePanel());box.addView(head);
        addSwitch(box,"MANUAL AIM GUIDE","aim_guide");
        addSwitch(box,"HEADSHOT PRACTICE","headshot_practice");
        addSwitch(box,"SENSITIVITY NOTES","sensitivity_notes");
        addSwitch(box,"HUD LAYOUT TIPS","hud_tips");
        TextView note=new TextView(this);
        note.setText("Manual Guide: drag the guide box to move it; drag the line tip to change its angle. It does not detect enemies or control game aim.");
        note.setTextColor(0xFFBBBBBB);note.setTextSize(11);note.setPadding(0,dp(8),0,0);box.addView(note);
        panel=box;
        WindowManager.LayoutParams p=new WindowManager.LayoutParams(dp(260),-2,type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        p.gravity=Gravity.RIGHT|Gravity.CENTER_VERTICAL;p.x=dp(70);wm.addView(panel,p);
    }

    private void addSwitch(LinearLayout box,String label,String key) {
        Switch s=new Switch(this);s.setText(label);s.setTextColor(Color.WHITE);s.setTextSize(13);
        s.setPadding(0,dp(5),0,dp(5));s.setChecked(prefs.getBoolean(key,false));box.addView(s);
        s.setOnCheckedChangeListener((button,on)->{
            prefs.edit().putBoolean(key,on).apply();
            if("aim_guide".equals(key)){if(on)showGuide();else hideGuide();}
            Toast.makeText(this,label+(on?" ON":" OFF"),Toast.LENGTH_SHORT).show();
        });
    }

    private void showGuide() {
        if(guide!=null)return;
        guide=new ManualAimGuideView();
        guideLp=new WindowManager.LayoutParams(dp(220),dp(130),type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        guideLp.gravity=Gravity.TOP|Gravity.LEFT;guideLp.x=dp(90);guideLp.y=dp(260);
        try{wm.addView(guide,guideLp);}catch(Exception e){guide=null;Toast.makeText(this,"Overlay permission required",Toast.LENGTH_LONG).show();}
    }
    private void hideGuide(){if(guide!=null){try{wm.removeView(guide);}catch(Exception ignored){}guide=null;}}

    private class ManualAimGuideView extends View {
        private final Paint line=new Paint(3), dot=new Paint(3), bg=new Paint(3);
        private float angle=-0.35f; private float downX,downY; private int startX,startY; private boolean rotate;
        ManualAimGuideView(){
            super(FloatingPanelService.this);
            line.setColor(0xFFFF263F);line.setStrokeWidth(dp(4));line.setStrokeCap(Paint.Cap.ROUND);
            dot.setColor(Color.WHITE);bg.setColor(0x5530000A);setLayerType(View.LAYER_TYPE_SOFTWARE,null);
        }
        @Override protected void onDraw(Canvas c){
            super.onDraw(c);float w=getWidth(),h=getHeight();
            c.drawRoundRect(dp(3),dp(3),w-dp(3),h-dp(3),dp(12),dp(12),bg);
            float sx=dp(24),sy=h/2f,len=Math.min(w-dp(52),dp(160));
            float ex=sx+(float)Math.cos(angle)*len,ey=sy+(float)Math.sin(angle)*len;
            c.drawLine(sx,sy,ex,ey,line);c.drawCircle(sx,sy,dp(5),dot);c.drawCircle(ex,ey,dp(7),line);
        }
        @Override public boolean onTouchEvent(MotionEvent e){
            switch(e.getAction()){
                case MotionEvent.ACTION_DOWN:
                    downX=e.getRawX();downY=e.getRawY();startX=guideLp.x;startY=guideLp.y;
                    float sx=dp(24),sy=getHeight()/2f,len=Math.min(getWidth()-dp(52),dp(160));
                    float ex=sx+(float)Math.cos(angle)*len,ey=sy+(float)Math.sin(angle)*len;
                    rotate=Math.hypot(e.getX()-ex,e.getY()-ey)<dp(28);return true;
                case MotionEvent.ACTION_MOVE:
                    if(rotate){angle=(float)Math.atan2(e.getY()-getHeight()/2f,e.getX()-dp(24));invalidate();}
                    else{guideLp.x=startX+(int)(e.getRawX()-downX);guideLp.y=startY+(int)(e.getRawY()-downY);try{wm.updateViewLayout(this,guideLp);}catch(Exception ignored){}}
                    return true;
                case MotionEvent.ACTION_UP:return true;
            }return true;
        }
    }

    private GradientDrawable round(int color,int radius){
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));d.setStroke(dp(1),0xFFFF4058);return d;
    }
    private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}
    @Override public void onDestroy(){
        hideGuide();
        if(wm!=null){if(panel!=null)try{wm.removeView(panel);}catch(Exception ignored){}if(bubble!=null)try{wm.removeView(bubble);}catch(Exception ignored){}}
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent i){return null;}
}
