package a.b;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.*;
import android.os.*;
import android.provider.*;
import android.view.*;
import android.widget.*;

public class Main extends Activity {
    int hand = 1;
    Button[] hb = new Button[3];

    int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(c); g.setCornerRadius(dp(r));
        g.setStroke(dp(2), 0xFFFFC400);
        return g;
    }
    void paint() {
        for (int i = 0; i < 3; i++)
            hb[i].setBackground(bg(i == hand ? 0xFFB8860B : 0xFF1A1A1A, 14));
    }
    public void onCreate(Bundle s) {
        super.onCreate(s);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(0xFF000000);
        root.setPadding(dp(20), dp(24), dp(20), dp(20));

        ImageView tiger = new ImageView(this);
        try { tiger.setImageDrawable(getPackageManager().getApplicationIcon(getPackageName())); } catch (Exception e) {}
        root.addView(tiger, new LinearLayout.LayoutParams(dp(150), dp(150)));

        TextView title = new TextView(this);
        title.setText("زهايمر كيمنك\nتعديل جوستك");
        title.setTextColor(0xFFFFC400); title.setTextSize(30);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView pick = new TextView(this);
        pick.setText("اختار حجم إيدك");
        pick.setTextColor(0xFFFFFFFF); pick.setTextSize(20);
        pick.setGravity(Gravity.CENTER);
        pick.setPadding(0, dp(22), 0, dp(8));
        root.addView(pick);

        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        String[] names = {"✋ صغيرة", "✋ متوسطة", "✋ كبيرة"};
        for (int i = 0; i < 3; i++) {
            final int h = i;
            hb[i] = new Button(this);
            hb[i].setText(names[i]);
            hb[i].setTextSize(i == 0 ? 15 : i == 1 ? 17 : 19);
            hb[i].setTextColor(0xFFFFFFFF);
            hb[i].setPadding(dp(14), dp(12), dp(14), dp(12));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            p.setMargins(dp(5), 0, dp(5), 0);
            hb[i].setLayoutParams(p);
            hb[i].setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { hand = h; paint(); }
            });
            row.addView(hb[i]);
        }
        root.addView(row);
        paint();

        Button start = new Button(this);
        start.setText("▶  ابدأ");
        start.setTextSize(24); start.set
