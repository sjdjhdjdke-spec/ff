package com.kuro.ffpanel;

import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.view.*;
import android.widget.*;

public class FloatingPanelService extends Service {
    private WindowManager wm;
    private View bubble, panel;
    private WindowManager.LayoutParams bubbleLp;
    private int type;
    private SharedPreferences prefs;

    @Override public void onCreate() {
        super.onCreate();
        wm = (WindowManager)getSystemService(WINDOW_SERVICE);
        prefs = getSharedPreferences("kuro_panel_settings", MODE_PRIVATE);
        type = Build.VERSION.SDK_INT >= 26
            ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            : WindowManager.LayoutParams.TYPE_PHONE;

        TextView logo = new TextView(this);
        logo.setText("K");
        logo.setTextColor(Color.WHITE);
        logo.setTextSize(22);
        logo.setGravity(Gravity.CENTER);
        logo.setBackground(round(0xFFE51D3E, 100));
        bubble = logo;

        bubbleLp = new WindowManager.LayoutParams(dp(54), dp(54), type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        bubbleLp.gravity = Gravity.RIGHT | Gravity.CENTER_VERTICAL;
        bubbleLp.x = dp(10);

        bubble.setOnTouchListener(new View.OnTouchListener() {
            float sx, sy; int ox, oy; boolean moved;
            public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    sx=e.getRawX(); sy=e.getRawY(); ox=bubbleLp.x; oy=bubbleLp.y; moved=false; return true;
                }
                if (e.getAction() == MotionEvent.ACTION_UP) {
                    if (!moved) togglePanel();
                    return true;
                }
                if (e.getAction() == MotionEvent.ACTION_MOVE) {
                    float dx=e.getRawX()-sx, dy=e.getRawY()-sy;
                    if (Math.abs(dx)+Math.abs(dy)>12) moved=true;
                    if (moved) {
                        bubbleLp.x=Math.max(0,ox-(int)dx);
                        bubbleLp.y=oy+(int)dy;
                        try { wm.updateViewLayout(bubble,bubbleLp); } catch (Exception ignored) {}
                    }
                    return true;
                }
                return true;
            }
        });
        wm.addView(bubble, bubbleLp);
    }

    private void togglePanel() {
        if (panel != null) {
            try { wm.removeView(panel); } catch (Exception ignored) {}
            panel=null;
            return;
        }
        LinearLayout box=new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(14),dp(12),dp(14),dp(12));
        box.setBackground(round(0xF019191F,18));

        TextView head=new TextView(this);
        head.setText("KURO QUICK PANEL   ×");
        head.setTextColor(0xFFFF4058);
        head.setTextSize(17);
        head.setPadding(0,0,0,dp(8));
        head.setOnClickListener(v -> togglePanel());
        box.addView(head);

        addSwitch(box,"AIM PRACTICE GUIDE","aim_guide");
        addSwitch(box,"HEADSHOT PRACTICE","headshot_practice");
        addSwitch(box,"SENSITIVITY NOTES","sensitivity_notes");
        addSwitch(box,"HUD LAYOUT TIPS","hud_tips");

        TextView note=new TextView(this);
        note.setText("Saved preferences stay ON/OFF when you close and reopen this panel. These are practice UI switches only; they do not control Free Fire or draw an in-game aim/targeting line.");
        note.setTextColor(0xFFBBBBBB);
        note.setTextSize(11);
        note.setPadding(0,dp(8),0,0);
        box.addView(note);
        panel=box;

        WindowManager.LayoutParams p=new WindowManager.LayoutParams(dp(260),-2,type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        p.gravity=Gravity.RIGHT | Gravity.CENTER_VERTICAL;
        p.x=dp(70);
        wm.addView(panel,p);
    }

    private void addSwitch(LinearLayout box, String label, String key) {
        Switch s=new Switch(this);
        s.setText(label);
        s.setTextColor(Color.WHITE);
        s.setTextSize(13);
        s.setPadding(0,dp(5),0,dp(5));
        s.setChecked(prefs.getBoolean(key,false));
        box.addView(s);
        s.setOnCheckedChangeListener((button,on) -> {
            prefs.edit().putBoolean(key,on).apply();
            Toast.makeText(this,label+(on?" saved ON":" saved OFF"),Toast.LENGTH_SHORT).show();
        });
    }

    private GradientDrawable round(int color,int radius) {
        GradientDrawable d=new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        d.setStroke(dp(1),0xFFFF4058);
        return d;
    }
    private int dp(int n) {
        return (int)(n*getResources().getDisplayMetrics().density+0.5f);
    }
    @Override public void onDestroy() {
        if (wm!=null) {
            if (panel!=null) try { wm.removeView(panel); } catch(Exception ignored) {}
            if (bubble!=null) try { wm.removeView(bubble); } catch(Exception ignored) {}
        }
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent i) { return null; }
}
