package com.trae.tvclock;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

public class BootActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            startService(new Intent(this, ClockService.class));
        } catch (Throwable ignored) {
        }
        // 保持透明界面几秒，让系统校验时认为应用可见，悬浮钟加窗成功后再退出
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                finish();
            }
        }, 3500);
    }
}
