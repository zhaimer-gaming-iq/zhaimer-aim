package a.b;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.media.projection.*;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

public class Main extends Activity {
 boolean gyro=true; String range="",scope="",mode="aim";
 EditText num,num2,joySize;
 MediaProjectionManager mpm;

 LinearLayout box(FrameLayout f){return (LinearLayout)f.getTag();}
 Button btn(String s,int c){Button b=new Button(this);b.setText(s);b.setTextSize(21);
  b.setTextColor(Color.WHITE);b.setBackgroundColor(c);
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,150);
  p.setMargins(20,14,20,14);b.setLayoutParams(p);return b;}
 EditText field(String hint){EditText e=new EditText(this);e.setHint(hint);
  e.setTextSize(22);e.setTextColor(Color.WHITE);e.setHintTextColor(Color.LTGRAY);
  e.setInputType(2);e.setGravity(Gravity.CENTER);e.setBackgroundColor(0xAA000000);
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,150);
  p.setMargins(20,14,20,14);e.setLayoutParams(p);return e;}

 FrameLayout screen(int bg,String title){
  FrameLayout f=new FrameLayout(this);
  ImageView iv=new ImageView(this);iv.setImageResource(bg);
  iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
  f.addView(iv,new FrameLayout.LayoutParams(-1,-1));
  LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);
  l.setGravity(Gravity.CENTER);l.setPadding(40,40,40,40);
  TextView t=new TextView(this);t.setText(title);t.setTextSize(30);
  t.setTextColor(Color.WHITE);t.setGravity(Gravity.CENTER);
  t.setBackgroundColor(0xAA000000);t.setPadding(20,16,20,16);
  LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(-1,-2);
  tp.setMargins(20,14,20,30);t.setLayoutParams(tp);l.addView(t);
  f.addView(l,new FrameLayout.LayoutParams(-1,-1));
  f.setTag(l);return f;
 }

 void entry(){
  FrameLayout f=screen(R.drawable.entry_bg,"زهايمر كيمنك");
  Button a=btn("فحص الحساسية",0xCCB8860B);
  Button b=btn("فحص الجوستك",0xCC0A7A2E);
  a.setOnClickListener(v->gyroScreen());
  b.setOnClickListener(v->joyScreen());
  box(f).addView(a);box(f).addView(b);setContentView(f);
 }
 void gyroScreen(){
  FrameLayout f=screen(R.drawable.gyro_bg,"اختر نوع الحساسية");
  Button a=btn("جيروسكوب",0xCCB8860B);
  Button b=btn("بدون جيروسكوب",0xCC0A7A2E);
  Button r=btn("رجوع",0xCC222222);
  a.setOnClickListener(v->{gyro=true;rangeScreen();});
  b.setOnClickListener(v->{gyro=false;rangeScreen();});
  r.setOnClickListener(v->entry());
  box(f).addView(a);box(f).addView(b);box(f).addView(r);setContentView(f);
 }
 void rangeScreen(){
  FrameLayout f=screen(gyro?R.drawable.gyro_bg:R.drawable.nogryo_bg,
   gyro?"جيروسكوب":"بدون جيروسكوب");
  Button a=btn("كلوز مواجهة",0xCCB8860B);
  Button b=btn("مسافة بعيدة",0xCC0A7A2E);
  Button r=btn("رجوع",0xCC222222);
  a.setOnClickListener(v->{range="كلوز مواجهة";scopeScreen();});
  b.setOnClickListener(v->{range="مسافة بعيدة";scopeScreen();});
  r.setOnClickListener(v->gyroScreen());
  box(f).addView(a);box(f).addView(b);box(f).addView(r);setContentView(f);
 }
 void scopeScreen(){
  FrameLayout f=screen(R.drawable.nogryo_bg,"اختر السكوب");
  String[] ss={"سكوب 2","سكوب 3","سكوب 4","سكوب 6"};
  for(String x:ss){Button b=btn(x,0xCCB8860B);
      b.setOnClickListener(v->{scope=x;numScreen();});box(f).addView(b);}
  Button r=btn("رجوع",0xCC222222);
  r.setOnClickListener(v->rangeScreen());box(f).addView(r);setContentView(f);
 }
 void numScreen(){
  FrameLayout f=screen(R.drawable.entry_bg,
   (gyro?"جيروسكوب":"بدون جيروسكوب")+" - "+range+" - "+scope);
  String first=gyro?"حساسية الجيروسكوب":"حساسية العدسة";
  num=field(first+" "+scope);
  num2=field("حساسية الـADS "+scope);
  SharedPreferences sp=getSharedPreferences("z",MODE_PRIVATE);
  String k=(gyro?"g":"c")+scope;
  num.setText(sp.getString(k+"1",""));
  num2.setText(sp.getString(k+"2",""));
  Button a=btn("تشغيل الفحص فوق اللعبة",0xCC0A7A2E);
  Button r=btn("رجوع",0xCC222222);
  a.setOnClickListener(v->{
   sp.edit().putString(k+"1",num.getText().toString())
    .putString(k+"2",num2.getText().toString()).apply();
   startOver("aim");});
  r.setOnClickListener(v->scopeScreen());
  box(f).addView(num);box(f).addView(num2);
  box(f).addView(a);box(f).addView(r);setContentView(f);
 }
 void joyScreen(){
  FrameLayout f=screen(R.drawable.joy_screen,"فحص الجوستك");
  joySize=field("حجم جوستكك الحالي اشقد؟");
  SharedPreferences sp=getSharedPreferences("z",MODE_PRIVATE);
  joySize.setText(sp.getString("joysize",""));
  Button a=btn("تشغيل فحص الجوستك فوق اللعبة",0xCC0A7A2E);
  Button r=btn("رجوع",0xCC222222);
  a.setOnClickListener(v->{
   sp.edit().putString("joysize",joySize.getText().toString()).apply();
   startOver("joy");});
  r.setOnClickListener(v->entry());
  box(f).addView(joySize);box(f).addView(a);box(f).addView(r);setContentView(f);
 }
 void startOver(String m){
  mode=m;
  if(!Settings.canDrawOverlays(this)){
   startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
    Uri.parse("package:"+getPackageName())));
   Toast.makeText(this,"فعّل الظهور فوق التطبيقات وارجع",Toast.LENGTH_LONG).show();
   return;
  }
  mpm=(MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE);
  startActivityForResult(mpm.createScreenCaptureIntent(),7);
 }
 protected void onActivityResult(int q,int res,Intent data){
  super.onActivityResult(q,res,data);
  if(q!=7||res!=RESULT_OK||data==null)return;
  Intent i=new Intent(this,Over.class);
  i.putExtra("mode",mode);i.putExtra("gyro",gyro);
  i.putExtra("scope",scope);i.putExtra("range",range);
  i.putExtra("num",num==null?"":num.getText().toString());
  i.putExtra("num2",num2==null?"":num2.getText().toString());
  i.putExtra("joysize",joySize==null?"":joySize.getText().toString());
  i.putExtra("code",res);i.putExtra("data",data);
  if(Build.VERSION.SDK_INT>=26)startForegroundService(i);else startService(i);
  moveTaskToBack(true);
 }
 protected void onCreate(Bundle b){super.onCreate(b);
  if(Build.VERSION.SDK_INT>=33)
   requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},3);
  entry();
 }
}
