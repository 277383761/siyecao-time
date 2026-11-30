package com.trae.tvclock;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            return;
        }
        SharedPreferences prefs = context.getSharedPreferences("clock", Context.MODE_PRIVATE);
        if (!prefs.getBoolean("boot_autostart", true)) {
            return;
        }
        try {
            context.startService(new Intent(context, ClockService.class));
        } catch (Throwable ignored) {
        }
        try {
            Intent boot = new Intent(context, BootActivity.class);
            boot.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                    | Intent.FLAG_ACTIVITY_NO_ANIMATION
                    | Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);
            context.startActivity(boot);
        } catch (Throwable ignored) {
        }
    }
}
