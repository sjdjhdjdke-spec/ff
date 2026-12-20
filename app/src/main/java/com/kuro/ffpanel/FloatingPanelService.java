package com.kuro.ffpanel;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.view.*;
import android.widget.*;

public class FloatingPanelService extends Service {
    private static final String CHANNEL="kuro_overlay";
    private WindowManager wm;
    private View bubble,panel,guide;
    private WindowManager.LayoutParams bubbleLp,guideLp;
    private SharedPreferences prefs;
    private int type;
    private float angle=-0.35f;
    private int guideColor=0xFFFF263F;

    @Override public void onCreate(){
        super.onCreate();
        createNotification();
        wm=(WindowManager)getSystemService(WINDOW_SERVICE);
        prefs=getSharedPreferences("kuro_panel_settings",MODE_PRIVATE);
        angle=prefs.getFloat("guide_angle",-0.35f);
        type=Build.VERSION.SDK_INT>=26?WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY:WindowManager.LayoutParams.TYPE_PHONE;
        createBubble();
        if(prefs.getBoolean("aim_guide",false))showGuide();
    }
    private void createNotification(){
        NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
        if(Build.VERSION.SDK_INT>=26)nm.createNotificationChannel(new NotificationChannel(CHANNEL,"KURO floating panel",NotificationManager.IMPORTANCE_LOW));
        Notification n;
        if(Build.VERSION.SDK_INT>=26)n=new Notification.Builder(this,CHANNEL).setSmallIcon(android.R.drawable.ic_menu_view).setContentTitle("KURO FF PANEL running").setContentText("Floating manual guide is available").setOngoing(true).build();
        else n=new Notification.Builder(this).setSmallIcon(android.R.drawable.ic_menu_view).setContentTitle("KURO FF PANEL running").setContentText("Floating manual guide is available").setOngoing(true).build();
        startForeground(41,n);
    }
    private void createBubble(){
        TextView logo=new TextView(this);logo.setText("K");logo.setTextColor(Color.WHITE);logo.setTextSize(22);logo.setGravity(Gravity.CENTER);logo.setBackground(round(0xFFE51D3E,100));bubble=logo;
        bubbleLp=new WindowManager.LayoutParams(dp(54),dp(54),type,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);
        bubbleLp.gravity=Gravity.RIGHT|Gravity.CENTER_VERTICAL;bubbleLp.x=dp(10);
        bubble.setOnTouchListener(new View.OnTouchListener(){float x,y;int ox,oy;boolean drag;
            public boolean onTouch(View v,MotionEvent e){
                if(e.getAction()==0){x=e.getRawX();y=e.getRawY();ox=bubbleLp.x;oy=bubbleLp.y;drag=false;return true;}
                if(e.getAction()==1){if(!drag)togglePanel();return true;}
                if(e.getAction()==2){float dx=e.getRawX()-x,dy=e.getRawY()-y;if(Math.abs(dx)+Math.abs(dy)>12)drag=true;if(drag){bubbleLp.x=Math.max(0,ox-(int)dx);bubbleLp.y=oy+(int)dy;try{wm.updateViewLayout(bubble,bubbleLp);}catch(Exception ignored){}}return true;}return true;
            }});
        wm.addView(bubble,bubbleLp);
    }
    private void togglePanel(){
        if(panel!=null){try{wm.removeView(panel);}catch(Exception ignored){}panel=null;return;}
        LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(dp(14),dp(12),dp(14),dp(12));box.setBackground(round(0xF019191F,18));
        TextView title=new TextView(this);title.setText("KURO QUICK PANEL   ×");title.setTextColor(0xFFFF4058);title.setTextSize(17);title.setOnClickListener(v->togglePanel());box.addView(title);
        addSwitch(box,"MANUAL AIM GUIDE","aim_guide");
        addSwitch(box,"HEADSHOT PRACTICE","headshot_practice");
        addSwitch(box,"SENSITIVITY NOTES","sensitivity_notes");
        addSwitch(box,"HUD LAYOUT TIPS","hud_tips");
        TextView tip=new TextView(this);tip.setText("Manual overlay only: drag the guide body to move it; drag the white endpoint to rotate the line. It does not detect players or move the game's crosshair.");tip.setTextColor(0xFFCCCCCC);tip.setTextSize(11);tip.setPadding(0,dp(8),0,0);box.addView(tip);
        panel=box;WindowManager.LayoutParams p=new WindowManager.LayoutParams(dp(265),-2,type,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);
        p.gravity=Gravity.RIGHT|Gravity.CENTER_VERTICAL;p.x=dp(68);wm.addView(panel,p);
    }
    private void addSwitch(LinearLayout box,String label,String key){
        Switch s=new Switch(this);s.setText(label);s.setTextColor(Color.WHITE);s.setTextSize(13);s.setChecked(prefs.getBoolean(key,false));box.addView(s);
        s.setOnCheckedChangeListener((b,on)->{prefs.edit().putBoolean(key,on).apply();if("aim_guide".equals(key)){if(on)showGuide();else hideGuide();}});
    }
    private void showGuide(){
        if(guide!=null)return;
        guide=new GuideView();
        guideLp=new WindowManager.LayoutParams(dp(230),dp(150),type,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);
        guideLp.gravity=Gravity.TOP|Gravity.LEFT;guideLp.x=dp(70);guideLp.y=dp(250);
        try{wm.addView(guide,guideLp);}catch(Exception e){guide=null;Toast.makeText(this,"Allow Display over other apps permission",Toast.LENGTH_LONG).show();}
    }
    private void hideGuide(){if(guide!=null){try{wm.removeView(guide);}catch(Exception ignored){}guide=null;}}
    private class GuideView extends View{
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);float downX,downY;int oldX,oldY;boolean rotate;
        GuideView(){super(FloatingPanelService.this);setBackgroundColor(Color.TRANSPARENT);}
        protected void onDraw(Canvas c){
            float cx=getWidth()/2f, cy=getHeight()/2f;
            p.setColor(0x55300008); c.drawRoundRect(2,2,getWidth()-2,getHeight()-2,dp(13),dp(13),p);
            // Head-height practice reticle: a clear center marker, not a player detector.
            p.setColor(guideColor); p.setStrokeWidth(dp(3)); p.setStrokeCap(Paint.Cap.ROUND);
            c.drawLine(cx-dp(72),cy,cx-dp(15),cy,p);
            c.drawLine(cx+dp(15),cy,cx+dp(72),cy,p);
            c.drawLine(cx,cy-dp(24),cx,cy-dp(13),p);
            c.drawLine(cx,cy+dp(13),cx,cy+dp(24),p);
            c.drawCircle(cx,cy,dp(13),p);
            p.setStyle(Paint.Style.STROKE); c.drawCircle(cx,cy,dp(21),p); p.setStyle(Paint.Style.FILL);
            p.setColor(Color.WHITE); c.drawCircle(cx,cy,dp(3),p);
            p.setColor(guideColor); c.drawCircle(cx+dp(72),cy,dp(5),p);
        }
        public boolean onTouchEvent(MotionEvent e){
            if(e.getAction()==0){downX=e.getRawX();downY=e.getRawY();oldX=guideLp.x;oldY=guideLp.y;float cx=getWidth()/2f,cy=getHeight()/2f;rotate=Math.hypot(e.getX()-(cx+dp(72)),e.getY()-cy)<dp(28);return true;}
            if(e.getAction()==2){if(rotate){angle=(float)Math.atan2(e.getY()-getHeight()/2f,e.getX()-getWidth()/2f);prefs.edit().putFloat("guide_angle",angle).apply();invalidate();}else{guideLp.x=oldX+(int)(e.getRawX()-downX);guideLp.y=oldY+(int)(e.getRawY()-downY);try{wm.updateViewLayout(this,guideLp);}catch(Exception ignored){}}return true;}
            return e.getAction()==1;
        }
    }
    private GradientDrawable round(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));d.setStroke(dp(1),0xFFFF4058);return d;}
    private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}
    @Override public void onDestroy(){hideGuide();if(wm!=null){if(panel!=null)try{wm.removeView(panel);}catch(Exception ignored){}if(bubble!=null)try{wm.removeView(bubble);}catch(Exception ignored){}}super.onDestroy();}
    @Override public IBinder onBind(Intent i){return null;}
}