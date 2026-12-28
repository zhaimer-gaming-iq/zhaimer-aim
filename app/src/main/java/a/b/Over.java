package a.b;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.util.*;
import android.view.*;
import android.widget.*;

public class Over extends Service {
    WindowManager wm;
    LinearLayout ctrl, row;
    TextView report;
    View red, green;
    WindowManager.LayoutParams rp, gp;
    int hand = 1;

    public IBinder onBind(Intent i) { return null; }
    int sw() { DisplayMetrics d = new DisplayMetrics(); wm.getDefaultDisplay().getRealMetrics(d); return d.widthPixels; }
    int sh() { DisplayMetrics d = new DisplayMetrics(); wm.getDefaultDisplay().getRealMetrics(d); return d.heightPixels; }
    int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density); }
    int type() { return Build.VERSION.SDK_INT >= 26 ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE; }
    int sizeFor() { return hand == 0 ? 65 : hand == 1 ? 75 : 85; }
    int pxFor() { return sizeFor() * 2; }
    float offX() { return hand == 0 ? 0.09f : hand == 1 ? 0.12f : 0.16f; }
    float offY() { return hand == 0 ? 0.83f : hand == 1 ? 0.80f : 0.77f; }

    View circle(int color) {
        View v = new View(this);
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(0x22000000);
        g.setStroke(dp(3), color);
        v.setBackground(g);
        return v;
    }
    Button btn(String s, int bg, int tc) {
        Button b = new Button(this);
        b.setText(s); b.setTextSize(19); b.setTextColor(tc);
        GradientDrawable g = new GradientDrawable();
        g.setColor(bg); g.setCornerRadius(dp(14));
        g.setStroke(dp(2), 0xFFFFC400);
        b.setBackground(g);
        b.setPadding(dp(26), dp(8), dp(26), dp(8));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        p.setMargins(dp(6), dp(4), dp(6), dp(4));
        b.setLayoutParams(p);
        return b;
    }
    void backBtn() {
        Button back = btn("رجوع", 0xE61A1A1A, 0xFFFFFFFF);
        back.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Intent i = new Intent(Over.this, Main.class);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
                stopSelf();
            }
        });
        row.addView(back);
    }
    void stageStart() {
        row.removeAllViews();
        green.setVisibility(View.GONE);
        rp.flags &= ~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
        int s = pxFor(); rp.width = s; rp.height = s;
        wm.updateViewLayout(red, rp);
        report.setText("اسحب الحمرة على مكان جوستكك القديم");
        Button b = btn("▶ ابدأ", 0xE6FFC400, 0xFF000000);
        b.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                rp.flags |= WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
                wm.updateViewLayout(red, rp);
                stageResult();
            }
        });
        row.addView(b); backBtn();
    }
    void stageResult() {
        row.removeAllViews();
        report.setText("دودج واضرب عادي، وبعدها دوس النتيجة");
        Button b = btn("النتيجة", 0xE61B7A1B, 0xFFFFFFFF);
        b.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { showResult(); }
        });
        row.addView(b); backBtn();
    }
    void showResult() {
        int s = pxFor();
        int gx = (int)(sw() * offX()), gy = (int)(sh() * offY());
        gp.width = s; gp.height = s;
        gp.x = gx - s / 2; gp.y = gy - s / 2;
        wm.updateViewLayout(green, gp);
        green.setVisibility(View.VISIBLE);
        int mx = gx - (rp.x + rp.width / 2);
        int my = gy - (rp.y + rp.height / 2);
        String dx = mx > 5 ? "يمين " + mx : mx < -5 ? "يسار " + (-mx) : "نفس الخط";
        String dy = my > 5 ? "جوه " + my : my < -5 ? "فوك " + (-my) : "نفس الارتفاع";
        report.setText("الخضرة هي المكان الرسمي | حرّك: " + dx + " ، " + dy + " | الحجم: " + sizeFor());
        row.removeAllViews();
        Button again = btn("إعادة", 0xE61A1A1A, 0xFFFFFFFF);
        again.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { stageStart(); }
        });
        row.addView(again); backBtn();
    }
    public int onStartCommand(Intent i, int f, int id) {
        if (i != null) hand = i.getIntExtra("hand", 1);
        if (ctrl != null) { stageStart(); return START_STICKY; }
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        int s = pxFor();
        red = circle(0xFFFF0000);
        rp = new WindowManager.LayoutParams(s, s, type(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        rp.gravity = Gravity.TOP | Gravity.LEFT;
        rp.x = (int)(sw() * 0.12f) - s / 2;
        rp.y = (int)(sh() * 0.80f) - s / 2;
        wm.addView(red, rp);
        green = circle(0xFF00FF00);
        gp = new WindowManager.LayoutParams(s, s, type(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT);
        gp.gravity = Gravity.TOP | Gravity.LEFT;
        green.setVisibility(View.GONE);
        wm.addView(green, gp);
        red.setOnTouchListener(new View.OnTouchListener() {
            float dx, dy; int sx, sy;
            public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    dx = e.getRawX(); dy = e.getRawY(); sx = rp.x; sy = rp.y;
                } else if (e.getAction() == MotionEvent.ACTION_MOVE) {
                    rp.x = sx + (int)(e.getRawX() - dx);
                    rp.y = sy + (int)(e.getRawY() - dy);
                    wm.updateViewLayout(red, rp);
                }
                return true;
            }
        });
        ctrl = new LinearLayout(this);
        ctrl.setOrientation(LinearLayout.VERTICAL);
        ctrl.setGravity(Gravity.CENTER_HORIZONTAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xCC000000); bg.setCornerRadius(dp(18));
        bg.setStroke(dp(2), 0xFFFFC400);
        ctrl.setBackground(bg);
        ctrl.setPadding(dp(12), dp(6), dp(12), dp(6));
        report = new TextView(this);
        report.setTextColor(0xFFFFFFFF); report.setTextSize(16);
        report.setGravity(Gravity.CENTER);
        row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        ctrl.addView(report); ctrl.addView(row);
        WindowManager.LayoutParams cp = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
            type(), WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        cp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        cp.y = dp(8);
        wm.addView(ctrl, cp);
        stageStart();
        return START_STICKY;
    }
    public void onDestroy() {
        if (ctrl != null) wm.removeView(ctrl);
        if (red != null) wm.removeView(red);
        if (green != null) wm.removeView(green);
        ctrl = null;
        super.onDestroy();
    }
}
