package com.binge.sonyspeedoverlay;

import android.app.*; import android.os.*; import android.content.*; import android.graphics.Color; import android.net.Uri; import android.provider.Settings; import android.view.*; import android.widget.*;

public class SettingsActivity extends Activity {
    static final String PREFS="overlay"; static final String FONT="font_dp"; static final String ALPHA="alpha_percent"; static final String ACTION_CHANGED="com.binge.sonyspeedoverlay.SETTINGS_CHANGED";
    LinearLayout root; TextView state, fontLabel, alphaLabel;
    @Override public void onCreate(Bundle b) { super.onCreate(b); buildUi(); }
    TextView label(String s) { TextView v=new TextView(this); v.setText(s); v.setTextColor(Color.WHITE); v.setTextSize(22); v.setPadding(20,18,20,18); return v; }
    Button button(String text, View.OnClickListener l) { Button b=new Button(this); b.setText(text); b.setTextSize(20); b.setOnClickListener(l); b.setFocusable(true); return b; }
    void buildUi() {
        root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(45,28,45,28); root.setBackgroundColor(Color.rgb(28,28,28));
        root.addView(label("实时网速悬浮窗")); state=label(""); root.addView(state);
        root.addView(button("显示悬浮窗", v -> startOverlay())); root.addView(button("隐藏悬浮窗", v -> stopOverlay()));
        android.content.SharedPreferences sp=getSharedPreferences(PREFS,MODE_PRIVATE);
        fontLabel=label(""); root.addView(fontLabel); SeekBar font=new SeekBar(this); font.setMax(16); font.setProgress(sp.getInt(FONT,12)-8); root.addView(font); font.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int p,boolean f){int v=p+8;sp.edit().putInt(FONT,v).apply();fontLabel.setText("字体大小："+v+"dp");sendBroadcast(new Intent(ACTION_CHANGED));}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}});
        alphaLabel=label(""); root.addView(alphaLabel); SeekBar alpha=new SeekBar(this); alpha.setMax(80); alpha.setProgress(sp.getInt(ALPHA,60)-20); root.addView(alpha); alpha.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int p,boolean f){int v=p+20;sp.edit().putInt(ALPHA,v).apply();alphaLabel.setText("文字透明度："+v+"%");sendBroadcast(new Intent(ACTION_CHANGED));}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}});
        fontLabel.setText("字体大小："+sp.getInt(FONT,12)+"dp"); alphaLabel.setText("文字透明度："+sp.getInt(ALPHA,60)+"%");
        root.addView(button("授予悬浮窗权限", v -> { try { startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:"+getPackageName()))); } catch(Exception e) { startActivity(new Intent(Settings.ACTION_SETTINGS)); } }));
        root.addView(label("使用电视遥控器方向键选择按钮，OK 确认。悬浮窗显示后，重新打开本应用即可隐藏或显示。")); setContentView(root); refresh();
    }
    boolean allowed() { return Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(this); }
    void startOverlay() { if (!allowed()) { Toast.makeText(this,"请先授予悬浮窗权限",Toast.LENGTH_LONG).show(); return; } Intent i=new Intent(this,SpeedOverlayService.class); if(Build.VERSION.SDK_INT>=26) startForegroundService(i); else startService(i); refresh(); }
    void stopOverlay() { stopService(new Intent(this,SpeedOverlayService.class)); refresh(); }
    void refresh() { if(state!=null) state.setText(allowed()?"悬浮窗权限：已授予":"悬浮窗权限：未授予"); }
    @Override protected void onResume(){super.onResume(); if(root!=null) refresh();}
}
