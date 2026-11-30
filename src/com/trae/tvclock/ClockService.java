package com.trae.tvclock;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public class ClockService extends Service {
    static final int DEFAULT_ALPHA = 100;
    static final int DEFAULT_BG_ALPHA = 80;
    static final int DEFAULT_SHADOW = 0;
    static final int DEFAULT_SIZE = 40;
    static final String K_ALPHA = "alpha_pct";
    static final String K_BG_ALPHA = "bg_alpha_pct";
    static final String K_SHADOW = "shadow_px";
    static final String K_SIZE = "size_sp";
    static final String K_X = "pos_x";
    static final String K_XPCT = "pos_x_pct";
    static final String K_Y = "pos_y";
    static final String K_YPCT = "pos_y_pct";
    static final String PREF = "clock";
    private ShadowBg bg;
    private WindowManager.LayoutParams params;
    private SharedPreferences prefs;
    private TightClock view;
    private WindowManager wm;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final SimpleDateFormat fmt = new SimpleDateFormat("HH:mm", Locale.getDefault());
    private final Runnable ticker = new Runnable() { // from class: com.trae.tvclock.ClockService.1
        @Override // java.lang.Runnable
        public void run() {
            if (ClockService.this.view != null) {
                ClockService.this.view.setClockText(ClockService.this.fmt.format(new Date()));
            }
            ClockService.this.handler.postDelayed(this, 1000L);
        }
    };
    private final SharedPreferences.OnSharedPreferenceChangeListener prefListener = new SharedPreferences.OnSharedPreferenceChangeListener() { // from class: com.trae.tvclock.ClockService.2
        @Override // android.content.SharedPreferences.OnSharedPreferenceChangeListener
        public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String str) {
            if (ClockService.K_XPCT.equals(str) || ClockService.K_YPCT.equals(str)) {
                ClockService.this.applyPosition();
            } else if (ClockService.K_SIZE.equals(str) || ClockService.K_ALPHA.equals(str) || ClockService.K_BG_ALPHA.equals(str) || ClockService.K_SHADOW.equals(str)) {
                ClockService.this.applyStyle();
            }
        }
    };

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        this.wm = (WindowManager) getSystemService("window");
        SharedPreferences sharedPreferences = getSharedPreferences(PREF, DEFAULT_SHADOW);
        this.prefs = sharedPreferences;
        sharedPreferences.registerOnSharedPreferenceChangeListener(this.prefListener);
        buildView();
    }

    private void buildView() {
        TightClock tightClock = new TightClock(this);
        this.view = tightClock;
        tightClock.setClockText("--:--");
        ShadowBg shadowBg = new ShadowBg();
        this.bg = shadowBg;
        this.view.setBackground(shadowBg);
        WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams(-2, -2, Build.VERSION.SDK_INT >= 26 ? 2038 : 2002, 8, -3);
        this.params = layoutParams;
        layoutParams.gravity = 8388659;
        this.params.x = Math.max(DEFAULT_SHADOW, this.prefs.getInt(K_X, -1));
        this.params.y = this.prefs.getInt(K_Y, dp(18));
        this.view.setOnTouchListener(new View.OnTouchListener() { // from class: com.trae.tvclock.ClockService.3
            private float downRawX;
            private float downRawY;
            private boolean moved;
            private int startX;
            private int startY;

            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view, MotionEvent motionEvent) {
                switch (motionEvent.getActionMasked()) {
                    case ClockService.DEFAULT_SHADOW /* 0 */:
                        this.downRawX = motionEvent.getRawX();
                        this.downRawY = motionEvent.getRawY();
                        this.startX = ClockService.this.params.x;
                        this.startY = ClockService.this.params.y;
                        this.moved = false;
                        return true;
                    case 1:
                    case 3:
                        if (this.moved) {
                            ClockService.this.prefs.edit().putInt(ClockService.K_XPCT, Math.min(ClockService.DEFAULT_ALPHA, (int) ((ClockService.this.params.x * 100.0f) / Math.max(1, ClockService.this.getResources().getDisplayMetrics().widthPixels - ClockService.this.view.getWidth())))).putInt(ClockService.K_YPCT, Math.min(ClockService.DEFAULT_ALPHA, (int) ((ClockService.this.params.y * 100.0f) / Math.max(1, ClockService.this.getResources().getDisplayMetrics().heightPixels - ClockService.this.view.getHeight())))).apply();
                        }
                        return true;
                    case 2:
                        int rawX = this.startX + ((int) (motionEvent.getRawX() - this.downRawX));
                        int rawY = this.startY + ((int) (motionEvent.getRawY() - this.downRawY));
                        int iMax = Math.max(ClockService.DEFAULT_SHADOW, rawX);
                        int iMax2 = Math.max(ClockService.DEFAULT_SHADOW, rawY);
                        if (Math.abs(iMax - ClockService.this.params.x) > 2 || Math.abs(iMax2 - ClockService.this.params.y) > 2) {
                            ClockService.this.params.x = iMax;
                            ClockService.this.params.y = iMax2;
                            this.moved = true;
                            try {
                                ClockService.this.wm.updateViewLayout(ClockService.this.view, ClockService.this.params);
                            } catch (Throwable th) {
                            }
                            return true;
                        }
                        return true;
                    default:
                        return false;
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void applyStyle() {
        if (this.view == null) {
            return;
        }
        int i = this.prefs.getInt(K_SIZE, DEFAULT_SIZE);
        int i2 = this.prefs.getInt(K_ALPHA, DEFAULT_ALPHA);
        int i3 = this.prefs.getInt(K_BG_ALPHA, DEFAULT_BG_ALPHA);
        int iDp = (int) (dp(this.prefs.getInt(K_SHADOW, DEFAULT_SHADOW)) * 1.2f);
        int iDp2 = dp(3) + iDp;
        int iDp3 = dp(1) + iDp;
        this.view.setTextSizePx((int) (i * getResources().getDisplayMetrics().scaledDensity));
        this.view.setPadding(iDp2, iDp3, iDp2, iDp3);
        this.view.setTextColor(Color.argb((int) ((i2 * 255) / 100.0f), 255, 255, 255));
        this.bg.setShadow(iDp, dp(8), i3);
        this.view.invalidate();
        try {
            this.wm.updateViewLayout(this.view, this.params);
        } catch (Throwable th) {
        }
        this.view.postDelayed(new Runnable() { // from class: com.trae.tvclock.ClockService.4
            @Override // java.lang.Runnable
            public void run() {
                ClockService.this.applyPosition();
            }
        }, 80L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void applyPosition() {
        if (this.view == null) {
            return;
        }
        int i = getResources().getDisplayMetrics().widthPixels;
        int i2 = getResources().getDisplayMetrics().heightPixels;
        int width = this.view.getWidth() > 0 ? this.view.getWidth() : dp(220);
        int height = this.view.getHeight() > 0 ? this.view.getHeight() : dp(DEFAULT_ALPHA);
        int i3 = this.prefs.getInt(K_XPCT, DEFAULT_BG_ALPHA);
        int i4 = this.prefs.getInt(K_YPCT, 2);
        int iMax = Math.max(DEFAULT_SHADOW, Math.min(DEFAULT_ALPHA, i3));
        int iMax2 = Math.max(DEFAULT_SHADOW, Math.min(DEFAULT_ALPHA, i4));
        int iMax3 = Math.max(DEFAULT_SHADOW, i - width);
        int iMax4 = Math.max(DEFAULT_SHADOW, i2 - height);
        this.params.x = (int) ((iMax3 * iMax) / 100.0f);
        this.params.y = (int) ((iMax4 * iMax2) / 100.0f);
        this.prefs.edit().putInt(K_X, this.params.x).putInt(K_Y, this.params.y).apply();
        try {
            this.wm.updateViewLayout(this.view, this.params);
        } catch (Throwable th) {
        }
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int i, int i2) {
        if (this.view == null) {
            buildView();
        }
        if (intent != null && intent.getBooleanExtra("reset", false)) {
            this.prefs.edit().putInt(K_XPCT, DEFAULT_BG_ALPHA).putInt(K_YPCT, 2).apply();
        }
        if (this.view.getParent() == null) {
            addViewNow();
            Runnable retry = new Runnable() { // 等界面可见后再重试，绕过系统悬浮窗校验
                @Override // java.lang.Runnable
                public void run() {
                    ClockService.this.addViewNow();
                }
            };
            this.handler.postDelayed(retry, 1200);
            this.handler.postDelayed(retry, 3000);
            return 1;
        }
        applyStyle();
        applyPosition();
        return 1;
    }

    private void addViewNow() {
        if (this.view == null || this.view.getParent() != null) {
            return;
        }
        try {
            if (this.prefs.getInt(K_X, -1) < 0) {
                int i3 = getResources().getDisplayMetrics().widthPixels;
                this.params.x = Math.max(DEFAULT_SHADOW, (i3 - dp(180)) / 2);
            }
            this.wm.addView(this.view, this.params);
            applyStyle();
            this.view.post(new Runnable() { // from class: com.trae.tvclock.ClockService.5
                @Override // java.lang.Runnable
                public void run() {
                    ClockService.this.applyPosition();
                }
            });
            this.handler.removeCallbacks(this.ticker);
            this.handler.post(this.ticker);
        } catch (Throwable th) {
        }
    }

    @Override // android.app.Service
    public void onDestroy() {
        this.handler.removeCallbacksAndMessages(null);
        this.prefs.unregisterOnSharedPreferenceChangeListener(this.prefListener);
        TightClock tightClock = this.view;
        if (tightClock != null && tightClock.getParent() != null) {
            try {
                this.wm.removeView(this.view);
            } catch (Throwable th) {
            }
        }
        super.onDestroy();
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    private int dp(int i) {
        return (int) (i * getResources().getDisplayMetrics().density);
    }

    static class TightClock extends View {
        private final Rect tb;
        private String text;
        private final Paint tp;

        TightClock(Context context) {
            super(context);
            Paint paint = new Paint(1);
            this.tp = paint;
            this.tb = new Rect();
            this.text = "--:--";
            paint.setColor(-1);
            paint.setTypeface(Typeface.DEFAULT_BOLD);
            paint.setTextAlign(Paint.Align.LEFT);
        }

        void setClockText(String str) {
            this.text = str;
            requestLayout();
            invalidate();
        }

        void setTextSizePx(float f) {
            this.tp.setTextSize(f);
            requestLayout();
            invalidate();
        }

        void setTextColor(int i) {
            this.tp.setColor(i);
            invalidate();
        }

        @Override // android.view.View
        protected void onMeasure(int i, int i2) {
            Paint paint = this.tp;
            String str = this.text;
            paint.getTextBounds(str, ClockService.DEFAULT_SHADOW, str.length(), this.tb);
            int iWidth = this.tb.width() + getPaddingLeft() + getPaddingRight();
            int iHeight = this.tb.height() + getPaddingTop() + getPaddingBottom();
            if (View.MeasureSpec.getMode(i) == 1073741824) {
                iWidth = View.MeasureSpec.getSize(i);
            }
            setMeasuredDimension(iWidth, iHeight);
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            canvas.drawText(this.text, getPaddingLeft() - this.tb.left, getPaddingTop() - this.tb.top, this.tp);
        }
    }

    static class ShadowBg extends Drawable {
        private int glowPx;
        private final Paint paint = new Paint(1);
        private final RectF rect = new RectF();
        private int cornerPx = 30;
        private int bgPct = ClockService.DEFAULT_BG_ALPHA;

        ShadowBg() {
        }

        void setShadow(int i, int i2, int i3) {
            this.glowPx = Math.max(ClockService.DEFAULT_SHADOW, i);
            this.cornerPx = Math.max(2, i2);
            this.bgPct = Math.max(ClockService.DEFAULT_SHADOW, Math.min(ClockService.DEFAULT_ALPHA, i3));
        }

        @Override // android.graphics.drawable.Drawable
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            int i = this.glowPx;
            int i2 = (int) ((this.bgPct * 230) / 100.0f);
            if (i > 0) {
                int iMin = Math.min(36, Math.max(6, i / 2));
                int i3 = ClockService.DEFAULT_SHADOW;
                while (i3 < iMin) {
                    i3++;
                    float f = i3 / iMin;
                    int i4 = (int) (i * (1.0f - f));
                    this.paint.setColor((((int) ((((10.0f * f) * f) * this.bgPct) / 100.0f)) << 24) | 11061488);
                    this.rect.set(bounds.left + i4, bounds.top + i4, bounds.right - i4, bounds.bottom - i4);
                    RectF rectF = this.rect;
                    int i5 = this.cornerPx;
                    canvas.drawRoundRect(rectF, i5 + i4, i5 + i4, this.paint);
                }
            }
            this.paint.setColor(i2 << 24);
            this.rect.set(bounds.left + i, bounds.top + i, bounds.right - i, bounds.bottom - i);
            RectF rectF2 = this.rect;
            int i6 = this.cornerPx;
            canvas.drawRoundRect(rectF2, i6, i6, this.paint);
        }

        @Override // android.graphics.drawable.Drawable
        public void setAlpha(int i) {
        }

        @Override // android.graphics.drawable.Drawable
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @Override // android.graphics.drawable.Drawable
        public int getOpacity() {
            return -3;
        }
    }
}
