package com.kuro.ffpanel;
import android.app.Activity; import android.content.Intent; import android.net.Uri; import android.os.Build; import android.os.Bundle; import android.provider.Settings; import android.view.Gravity; import android.widget.*;
public class MainActivity extends Activity {
 private static final int OVERLAY_REQ=77;
 public void onCreate(Bundle b){super.onCreate(b); LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(26,34,26,26);root.setBackgroundColor(0xFF101014);
 TextView title=new TextView(this);title.setText("KURO FF PANEL");title.setTextSize(27);title.setTextColor(0xFFFF334F);title.setGravity(Gravity.CENTER);root.addView(title,new LinearLayout.LayoutParams(-1,-2));
 TextView desc=new TextView(this);desc.setText("\nBLACK • RED • FLOATING PANEL\n\nLaunch installed Free Fire MAX and open the draggable KURO logo for practice shortcuts. This app does not modify the game.");desc.setTextColor(0xFFE8E8EA);desc.setTextSize(15);root.addView(desc);
 Button launch=new Button(this);launch.setText("LAUNCH FREE FIRE MAX");root.addView(launch);launch.setOnClickListener(v->launchGame());
 Button enable=new Button(this);enable.setText("ENABLE FLOATING KURO LOGO");root.addView(enable);enable.setOnClickListener(v->enablePanel());
 Button stop=new Button(this);stop.setText("STOP FLOATING PANEL");root.addView(stop);stop.setOnClickListener(v->stopService(new Intent(this,FloatingPanelService.class)));setContentView(root);}
 private void launchGame(){Intent i=getPackageManager().getLaunchIntentForPackage("com.dts.freefiremax");if(i==null)i=getPackageManager().getLaunchIntentForPackage("com.dts.freefireth");if(i!=null)startActivity(i);else Toast.makeText(this,"Free Fire MAX is not installed.",Toast.LENGTH_LONG).show();}
 private void enablePanel(){if(Build.VERSION.SDK_INT>=23&&!Settings.canDrawOverlays(this))startActivityForResult(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())),OVERLAY_REQ);else startService(new Intent(this,FloatingPanelService.class));}
 protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==OVERLAY_REQ&&(Build.VERSION.SDK_INT<23||Settings.canDrawOverlays(this)))startService(new Intent(this,FloatingPanelService.class));}
}