package com.trae.tvclock;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

/* JADX INFO: loaded from: classes.dex */
public class MainActivity extends Activity {
    private static final int COLOR_FOCUS = -13800225;
    private static final int COLOR_IDLE = -14013910;
    private TextView alphaLabel;
    private TextView bgLabel;
    private SharedPreferences prefs;
    private TextView shadowLabel;
    private TextView sizeLabel;
    private TextView xLabel;
    private TextView yLabel;

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        if (getIntent() != null && getIntent().getBooleanExtra("boot", false)) {
            startService(new Intent(this, (Class<?>) ClockService.class));
            finish();
            return;
        }
        this.prefs = getSharedPreferences("clock", 0);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(1);
        linearLayout.setBackgroundColor(-15724528);
        int iDp = dp(48);
        linearLayout.setPadding(iDp, dp(10), iDp, dp(10));
        TextView textView = new TextView(this);
        textView.setText("悬浮时间设置 v2.0（方向键可调整）");
        textView.setTextColor(-1);
        textView.setTextSize(20.0f);
        textView.setGravity(17);
        linearLayout.addView(textView, lp());
        TextView textViewLabel = label();
        this.sizeLabel = textViewLabel;
        linearLayout.addView(textViewLabel, lp());
        SeekBar seekBar = seekBar();
        seekBar.setMax(70);
        seekBar.setProgress(clamp(this.prefs.getInt("size_sp", 40), 20, 90) - 20);
        linearLayout.addView(seekBar, barLp());
        this.sizeLabel.setText("字号  " + (seekBar.getProgress() + 20) + " sp");
        seekBar.setOnSeekBarChangeListener(new SimpleListener() { // from class: com.trae.tvclock.MainActivity.1
            @Override // com.trae.tvclock.MainActivity.SimpleListener, android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar2, int i, boolean z) {
                int i2 = i + 20;
                MainActivity.this.sizeLabel.setText("字号  " + i2 + " sp");
                MainActivity.this.prefs.edit().putInt("size_sp", i2).apply();
                MainActivity.this.refreshClock();
            }
        });
        TextView textViewLabel2 = label();
        this.alphaLabel = textViewLabel2;
        linearLayout.addView(textViewLabel2, lp());
        SeekBar seekBar2 = seekBar();
        seekBar2.setMax(90);
        seekBar2.setProgress(clamp(this.prefs.getInt("alpha_pct", 100), 10, 100) - 10);
        linearLayout.addView(seekBar2, barLp());
        this.alphaLabel.setText("数字透明度  " + (seekBar2.getProgress() + 10) + "%");
        seekBar2.setOnSeekBarChangeListener(new SimpleListener() { // from class: com.trae.tvclock.MainActivity.2
            @Override // com.trae.tvclock.MainActivity.SimpleListener, android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar3, int i, boolean z) {
                int i2 = i + 10;
                MainActivity.this.alphaLabel.setText("数字透明度  " + i2 + "%");
                MainActivity.this.prefs.edit().putInt("alpha_pct", i2).apply();
                MainActivity.this.refreshClock();
            }
        });
        TextView textViewLabel3 = label();
        this.bgLabel = textViewLabel3;
        linearLayout.addView(textViewLabel3, lp());
        SeekBar seekBar3 = seekBar();
        seekBar3.setMax(100);
        seekBar3.setProgress(clamp(this.prefs.getInt("bg_alpha_pct", 80), 0, 100));
        linearLayout.addView(seekBar3, barLp());
        this.bgLabel.setText("背景不透明度  " + seekBar3.getProgress() + "%");
        seekBar3.setOnSeekBarChangeListener(new SimpleListener() { // from class: com.trae.tvclock.MainActivity.3
            @Override // com.trae.tvclock.MainActivity.SimpleListener, android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar4, int i, boolean z) {
                MainActivity.this.bgLabel.setText("背景不透明度  " + i + "%");
                MainActivity.this.prefs.edit().putInt("bg_alpha_pct", i).apply();
                MainActivity.this.refreshClock();
            }
        });
        TextView textViewLabel4 = label();
        this.shadowLabel = textViewLabel4;
        linearLayout.addView(textViewLabel4, lp());
        SeekBar seekBar4 = seekBar();
        seekBar4.setMax(30);
        seekBar4.setProgress(clamp(this.prefs.getInt("shadow_px", 4), 0, 30));
        linearLayout.addView(seekBar4, barLp());
        this.shadowLabel.setText("背景阴影  " + seekBar4.getProgress());
        seekBar4.setOnSeekBarChangeListener(new SimpleListener() { // from class: com.trae.tvclock.MainActivity.4
            @Override // com.trae.tvclock.MainActivity.SimpleListener, android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar5, int i, boolean z) {
                MainActivity.this.shadowLabel.setText("背景阴影  " + i);
                MainActivity.this.prefs.edit().putInt("shadow_px", i).apply();
                MainActivity.this.refreshClock();
            }
        });
        TextView textViewLabel5 = label();
        this.xLabel = textViewLabel5;
        linearLayout.addView(textViewLabel5, lp());
        SeekBar seekBar5 = seekBar();
        seekBar5.setMax(100);
        seekBar5.setProgress(clamp(this.prefs.getInt("pos_x_pct", 80), 0, 100));
        linearLayout.addView(seekBar5, barLp());
        this.xLabel.setText("水平位置  " + seekBar5.getProgress() + "%");
        seekBar5.setOnSeekBarChangeListener(new SimpleListener() { // from class: com.trae.tvclock.MainActivity.5
            @Override // com.trae.tvclock.MainActivity.SimpleListener, android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar6, int i, boolean z) {
                MainActivity.this.xLabel.setText("水平位置  " + i + "%");
                MainActivity.this.prefs.edit().putInt("pos_x_pct", i).apply();
                MainActivity.this.refreshClock();
            }
        });
        TextView textViewLabel6 = label();
        this.yLabel = textViewLabel6;
        linearLayout.addView(textViewLabel6, lp());
        SeekBar seekBar6 = seekBar();
        seekBar6.setMax(100);
        seekBar6.setProgress(clamp(this.prefs.getInt("pos_y_pct", 2), 0, 100));
        linearLayout.addView(seekBar6, barLp());
        this.yLabel.setText("垂直位置  " + seekBar6.getProgress() + "%");
        seekBar6.setOnSeekBarChangeListener(new SimpleListener() { // from class: com.trae.tvclock.MainActivity.6
            @Override // com.trae.tvclock.MainActivity.SimpleListener, android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar7, int i, boolean z) {
                MainActivity.this.yLabel.setText("垂直位置  " + i + "%");
                MainActivity.this.prefs.edit().putInt("pos_y_pct", i).apply();
                MainActivity.this.refreshClock();
            }
        });
        Button button = button("应用并显示");
        button.setOnClickListener(new View.OnClickListener() { // from class: com.trae.tvclock.MainActivity.7
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.ensurePermission();
                MainActivity.this.startService(new Intent(MainActivity.this, (Class<?>) ClockService.class));
                MainActivity.this.finish();
            }
        });
        linearLayout.addView(button, lp());
        Button button2 = button("恢复默认位置");
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.trae.tvclock.MainActivity.8
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, (Class<?>) ClockService.class);
                intent.putExtra("reset", true);
                MainActivity.this.startService(intent);
            }
        });
        linearLayout.addView(button2, lp());
        Button button3 = button("隐藏悬浮窗");
        button3.setOnClickListener(new View.OnClickListener() { // from class: com.trae.tvclock.MainActivity.9
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.stopService(new Intent(MainActivity.this, (Class<?>) ClockService.class));
                MainActivity.this.finish();
            }
        });
        linearLayout.addView(button3, lp());
        TextView bootLabel = label();
        bootLabel.setText("开机自启动（只显示悬浮钟，不打开设置界面）");
        linearLayout.addView(bootLabel, lp());
        Switch bootSwitch = new Switch(this);
        bootSwitch.setText("开机自启动");
        bootSwitch.setTextColor(-1);
        bootSwitch.setTextSize(18.0f);
        bootSwitch.setFocusable(true);
        bootSwitch.setFocusableInTouchMode(true);
        bootSwitch.setChecked(this.prefs.getBoolean("boot_autostart", true));
        bootSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                MainActivity.this.prefs.edit().putBoolean("boot_autostart", z).apply();
            }
        });
        bootSwitch.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override // android.view.View.OnFocusChangeListener
            public void onFocusChange(View view, boolean z) {
                view.setBackgroundColor(z ? 0x553F8AE0 : 0);
            }
        });
        linearLayout.addView(bootSwitch, lp());
        TextView textView2 = new TextView(this);
        textView2.setText("遥控：方向键左右调数值，上下切控件，OK 键确认；悬浮窗可用鼠标拖动");
        textView2.setTextColor(-7829368);
        textView2.setTextSize(12.0f);
        textView2.setGravity(17);
        linearLayout.addView(textView2, lp());
        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(-15724528);
        scrollView.setFillViewport(true);
        scrollView.addView(linearLayout);
        setContentView(scrollView);
        if (!Settings.canDrawOverlays(this)) {
            try {
                startActivity(new Intent("android.settings.action.MANAGE_OVERLAY_PERMISSION", Uri.parse("package:" + getPackageName())));
            } catch (Throwable th) {
            }
        }
        startService(new Intent(this, (Class<?>) ClockService.class));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshClock() {
        startService(new Intent(this, (Class<?>) ClockService.class));
    }

    private Button button(String str) {
        Button button = new Button(this);
        button.setText(str);
        button.setTextColor(-1);
        button.setTextSize(18.0f);
        button.setFocusable(true);
        button.setFocusableInTouchMode(true);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(COLOR_IDLE);
        gradientDrawable.setCornerRadius(dp(8));
        button.setBackground(gradientDrawable);
        button.setOnKeyListener(new View.OnKeyListener() { // from class: com.trae.tvclock.MainActivity.10
            @Override // android.view.View.OnKeyListener
            public boolean onKey(View view, int i, KeyEvent keyEvent) {
                if (i == 23 || i == 66 || i == 160) {
                    if (keyEvent.getAction() == 1) {
                        view.performClick();
                    }
                    return true;
                }
                return false;
            }
        });
        button.setOnFocusChangeListener(new View.OnFocusChangeListener() { // from class: com.trae.tvclock.MainActivity.11
            @Override // android.view.View.OnFocusChangeListener
            public void onFocusChange(View view, boolean z) {
                if (z) {
                    view.setBackgroundColor(MainActivity.COLOR_FOCUS);
                    view.setScaleX(1.05f);
                    view.setScaleY(1.05f);
                } else {
                    view.setBackgroundColor(MainActivity.COLOR_IDLE);
                    view.setScaleX(1.0f);
                    view.setScaleY(1.0f);
                }
            }
        });
        return button;
    }

    private SeekBar seekBar() {
        SeekBar seekBar = new SeekBar(this);
        seekBar.setFocusable(true);
        seekBar.setFocusableInTouchMode(true);
        seekBar.setProgressTintList(ColorStateList.valueOf(-12877066));
        seekBar.setThumbTintList(ColorStateList.valueOf(-16121));
        seekBar.setOnFocusChangeListener(new View.OnFocusChangeListener() { // from class: com.trae.tvclock.MainActivity.12
            @Override // android.view.View.OnFocusChangeListener
            public void onFocusChange(View view, boolean z) {
                view.setBackgroundColor(z ? 1429040351 : 0);
            }
        });
        seekBar.setOnKeyListener(new View.OnKeyListener() { // from class: com.trae.tvclock.MainActivity.13
            @Override // android.view.View.OnKeyListener
            public boolean onKey(View view, int i, KeyEvent keyEvent) {
                if (keyEvent.getAction() != 0) {
                    return i == 21 || i == 22;
                }
                SeekBar seekBar2 = (SeekBar) view;
                if (i == 22) {
                    if (seekBar2.getProgress() < seekBar2.getMax()) {
                        seekBar2.setProgress(seekBar2.getProgress() + 1);
                    }
                    return true;
                }
                if (i != 21) {
                    return false;
                }
                if (seekBar2.getProgress() > 0) {
                    seekBar2.setProgress(seekBar2.getProgress() - 1);
                }
                return true;
            }
        });
        return seekBar;
    }

    private TextView label() {
        TextView textView = new TextView(this);
        textView.setTextColor(-3355444);
        textView.setTextSize(15.0f);
        return textView;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void ensurePermission() {
        if (!Settings.canDrawOverlays(this)) {
            try {
                startActivity(new Intent("android.settings.action.MANAGE_OVERLAY_PERMISSION", Uri.parse("package:" + getPackageName())));
            } catch (Throwable th) {
            }
        }
    }

    private LinearLayout.LayoutParams lp() {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = dp(4);
        return layoutParams;
    }

    private LinearLayout.LayoutParams barLp() {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, dp(36));
        layoutParams.topMargin = dp(0);
        return layoutParams;
    }

    private int dp(int i) {
        return (int) (i * getResources().getDisplayMetrics().density);
    }

    private static int clamp(int i, int i2, int i3) {
        if (i < i2) {
            return i2;
        }
        return i > i3 ? i3 : i;
    }

    private static class SimpleListener implements SeekBar.OnSeekBarChangeListener {
        private SimpleListener() {
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onProgressChanged(SeekBar seekBar, int i, boolean z) {
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onStartTrackingTouch(SeekBar seekBar) {
        }

        @Override // android.widget.SeekBar.OnSeekBarChangeListener
        public void onStopTrackingTouch(SeekBar seekBar) {
        }
    }
}
