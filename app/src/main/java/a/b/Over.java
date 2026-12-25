package a.b;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.widget.*;

public class Over extends Service {
    WindowManager wm;
    LinearLayout box;
    WindowManager.LayoutParams p;
    int size = 420;

    public IBinder onBind(Intent i) { return null; }

    public int onStartCommand(Intent i, int f, int s) {
        if (box != null) return START_STICKY;
        String mode = i != null ? i.getStringExtra("mode") : "فحص";
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);

        box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundColor(0x2200FF00);
        box.setPadding(8, 8, 8, 8);

        TextView t = new TextView(this);
        t.setText(mode == null ? "فحص" : mode);
        t.setTextColor(Color.GREEN);
        t.setTextSize(18);
        t.setGravity(Gravity.CENTER);
        box.addView(t);

        View frame = new View(this);
        frame.setBackgroundColor(0x1100FF00);
        box.addView(frame, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        Button plus = btn("+");
        Button minus = btn("-");
        Button close = btn("X");
        row.addView(plus, new LinearLayout.LayoutParams(0, 110, 1));
        row.addView(minus, new LinearLayout.LayoutParams(0, 110, 1));
        row.addView(close, new LinearLayout.LayoutParams(0, 110, 1));
        box.addView(row);

        int type = Build.VERSION.SDK_INT >= 26
            ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            : WindowManager.LayoutParams.TYPE_PHONE;
        p = new WindowManager.LayoutParams(size, size, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.CENTER;

        plus.setOnClickListener(v -> { size += 60; p.width = size; p.height = size; wm.updateViewLayout(box, p); });
        minus.setOnClickListener(v -> { if (size > 220) size -= 60; p.width = size; p.height = size; wm.updateViewLayout(box, p); });
        close.setOnClickListener(v -> stopSelf());

        box.setOnTouchListener(new View.OnTouchListener() {
            float
