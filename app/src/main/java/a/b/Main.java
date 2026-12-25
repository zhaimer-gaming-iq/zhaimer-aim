package a.b;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.net.*;
import android.os.*;
import android.provider.*;
import android.view.*;
import android.widget.*;

public class Main extends Activity {
    boolean gyro = true;
    String range = "كلوز مواجهة";
    String scope = "العدسة";
    EditText num;
    TextView chosen;

    TextView tv(String t, int s, int c) {
        TextView v = new TextView(this);
        v.setText(t); v.setTextSize(s); v.setTextColor(c);
        v.setTypeface(Typeface.DEFAULT_BOLD);
        v.setGravity(Gravity.CENTER);
        v.setPadding(20, 14, 20, 14);
        return v;
    }

    Button btn(String t, int color) {
        Button b = new Button(this);
        b.setText(t); b.setTextSize(24);
        b.setTextColor(Color.WHITE);
        b.setBackgroundColor(color);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, 170);
        p.setMargins(40, 16, 40, 16);
        b.setLayoutParams(p);
        return b;
    }

    void update() {
        chosen.setText((gyro ? "جيرو" : "بدون جيرو") + " | " + range + " | " + scope);
    }

    protected void onCreate(Bundle s) {
        super.onCreate(s);
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);
        scroll.addView(root);

        ImageView img = new ImageView(this);
        int id = getResources().getIdentifier("tiger_icon", "drawable", getPackageName());
        if (id != 0) img.setImageResource(id);
        img.setScaleType(ImageView.ScaleType.CENTER_CROP);
        root.addView(img, new LinearLayout.LayoutParams(-1, 520));

        root.addView(tv("زهايمر كيمنك", 34, Color.YELLOW));
        root.addView(tv("تعديل حساسية", 30, Color.GREEN));
        chosen = tv("", 22, Color.CYAN);
        root.addView(chosen);

        Button g = btn("جيرو", 0xFF006400);
        Button ng = btn("بدون جيرو", 0xFF8B0000);
        g.setOnClickListener(v -> { gyro = true; update(); });
        ng.setOnClickListener(v -> { gyro = false; update(); });
        root.addView(g); root.addView(ng);

        Button close = btn("كلوز مواجهة", 0xFF004488);
        Button far = btn("مسافة بعيدة", 0xFF552200);
        close.setOnClickListener(v -> { range = "كلوز مواجهة"; scope = "العدسة"; update(); });
        far.setOnClickListener(v -> { range = "مسافة بعيدة"; scope = "سكوب 3"; update(); });
        root.addView(close); root.addView(far);

        String[] scopes = {"العدسة", "ADS العدسة", "سكوب 2", "سكوب 3", "سكوب 4", "سكوب 6"};
        for (String sc : scopes) {
            Button b = btn(sc, 0xFF333333);
            b.setOnClickListener(v -> { scope = sc; update(); });
            root.addView(b);
        }

        root.addView(tv("اكتب رقم حساسيتك الحالي", 22, Color.WHITE));
        num = new EditText(this);
        num.setInputType(2);
        num.setTextColor(Color.WHITE);
        num.setHint("مثال 180");
        num.setHintTextColor(Color.GRAY);
        num.setGravity(Gravity.CENTER);
        num.setTextSize(26);
        root.addView(num, new LinearLayout.LayoutParams(-1, 150));

        Button start = btn("تشغيل مربع الفحص", 0xFF008800);
        start.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())));
                Toast.makeText(this, "فعّل الظهور فوق التطبيقات وارجع", Toast.LENGTH_LONG).show();
                return;
            }
            Intent i = new Intent(this, Over.class);
            i.putExtra("mode", (gyro ? "جيرو " : "بدون جيرو ") + range + " " + scope
                + " رقمك " + num.getText().toString());
            startService(i);
            Toast.makeText(this, "طلع المربع، حطه على الهدف", Toast.LENGTH_LONG).show();
        });
        root.addView(start);

        update();
        setContentView(scroll);
    }
}
