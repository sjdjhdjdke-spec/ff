package com.kuro.ffpanel;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {
    private static final int OVERLAY_REQ=77;
    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(26,34,26,26);root.setBackgroundColor(0xFF101014);
        TextView title=new TextView(this);title.setText("KURO FF PANEL");title.setTextSize(27);title.setTextColor(0xFFFF334F);title.setGravity(Gravity.CENTER);root.addView(title,new LinearLayout.LayoutParams(-1,-2));
        TextView desc=new TextView(this);desc.setText("\nBLACK • RED • MANUAL AIM GUIDE\n\n1. Allow Display over other apps.\n2. Start the floating K logo.\n3. Launch Free Fire MAX.\n4. Tap K and switch Manual Aim Guide ON.\n5. Drag the guide box to reposition it; drag the white endpoint to rotate the red line.\n\nThis is a manually controlled overlay. It does not detect enemies, aim at heads, or fire automatically.");desc.setTextColor(0xFFE8E8EA);desc.setTextSize(15);root.addView(desc);
        Button permission=new Button(this);permission.setText("ALLOW FLOATING OVERLAY");root.addView(permission);permission.setOnClickListener(v->requestOverlay());
        Button start=new Button(this);start.setText("START KURO FLOATING PANEL");root.addView(start);start.setOnClickListener(v->startPanel());
        Button launch=new Button(this);launch.setText("LAUNCH FREE FIRE MAX");root.addView(launch);launch.setOnClickListener(v->launchGame());
        Button stop=new Button(this);stop.setText("STOP FLOATING PANEL");root.addView(stop);stop.setOnClickListener(v->stopService(new Intent(this,FloatingPanelService.class)));
        setContentView(root);
    }
    private void requestOverlay(){
        if(Build.VERSION.SDK_INT>=23&&!Settings.canDrawOverlays(this))startActivityForResult(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())),OVERLAY_REQ);
        else startPanel();
    }
    private void startPanel(){
        if(Build.VERSION.SDK_INT>=23&&!Settings.canDrawOverlays(this)){requestOverlay();return;}
        Intent i=new Intent(this,FloatingPanelService.class);
        if(Build.VERSION.SDK_INT>=26)startForegroundService(i);else startService(i);
        Toast.makeText(this,"KURO floating panel started",Toast.LENGTH_SHORT).show();
    }
    private void launchGame(){
        Intent i=getPackageManager().getLaunchIntentForPackage("com.dts.freefiremax");
        if(i==null)i=getPackageManager().getLaunchIntentForPackage("com.dts.freefireth");
        if(i!=null)startActivity(i);else Toast.makeText(this,"Free Fire MAX is not installed.",Toast.LENGTH_LONG).show();
    }
    @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==OVERLAY_REQ&&Build.VERSION.SDK_INT>=23&&Settings.canDrawOverlays(this))startPanel();}
}