
package a.b;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.media.projection.*;
import android.net.*;
import android.os.*;
import android.provider.*;
import android.view.*;
import android.widget.*;

public class Main extends Activity {
 boolean gyro=true;
 String range="كلوز مواجهة",scope="عدسة",mode="aim";
 EditText num; TextView joyInfo; long joyStart=0;
 MediaProjectionManager mpm;
 FrameLayout screen(int bg,String title){
  FrameLayout f=new FrameLayout(this);
  ImageView im=new ImageView(this);
  im.setImageResource(bg);
  im.setScaleType(ImageView.ScaleType.CENTER_CROP);
  f.addView(im,new FrameLayout.LayoutParams(-1,-1));
  LinearLayout l=new LinearLayout(this);
  l.setOrientation(1);l.setGravity(Gravity.BOTTOM);
  l.setPadding(30,30,30,50);
  TextView t=new TextView(this);
  t.setText(title);t.setTextSize(30);t.setTextColor(Color.WHITE);
  t.setTypeface(Typeface.DEFAULT_BOLD);t.setGravity(Gravity.CENTER);
  t.setShadowLayer(8,0,0,Color.BLACK);l.addView(t);
  f.addView(l,new FrameLayout.LayoutParams(-1,-1));
  f.setTag(l);return f;
 }
 LinearLayout box(FrameLayout f){return (LinearLayout)f.getTag();}
 Button btn(String s,int c){
  Button b=new Button(this);
  b.setText(s);b.setTextSize(23);b.setTextColor(Color.WHITE);
  b.setTypeface(Typeface.DEFAULT_BOLD);b.setBackgroundColor(c);
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,160);
  p.setMargins(20,14,20,14);b.setLayoutParams(p);return b;
 }
 void startOver(String m){
  mode=m;
  if(!Settings.canDrawOverlays(this)){
   startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
    Uri.parse("package:"+getPackageName())));
   Toast.makeText(this,"فعّل الظهور فوق التطبيقات وارجع",1).show();return;
  }
  mpm=(MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE);
  startActivityForResult(mpm.createScreenCaptureIntent(),7);
 }
 protected void onActivityResult(int q,int r,Intent d){
  if(q==7&&r==RESULT_OK&&d!=null){
   Intent i=new Intent(this,Over.class);
   i.putExtra("mode",mode);i.putExtra("gyro",gyro);
   i.putExtra("range",range);i.putExtra("scope",scope);
   i.putExtra("num",num==null?"":num.getText().toString());
   i.putExtra("code",r);i.putExtra("data",d);
   if(Build.VERSION.SDK_INT>=26)startForegroundService(i);
   else startService(i);
   Toast.makeText(this,"اشتغل المربع، افتح اللعبة",1).show();
  }else Toast.makeText(this,"لازم توافق على تصوير الشاشة حتى يقيس",1).show();
 }
 void entry(){
  FrameLayout f=screen(R.drawable.entry_bg,"زهايمر كيمنك");
  Button a=btn("تعديل حساسية",0xCCB8860B);
  Button b=btn("فحص جوستك ودوج",0xCC0A7A2E);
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
  a.setOnClickListener(v->{range="كلوز مواجهة";scope="عدسة";numScreen();});
  b.setOnClickListener(v->{range="مسافة بعيدة";scopeScreen();});
  r.setOnClickListener(v->gyroScreen());
  box(f).addView(a);box(f).addView(b);box(f).addView(r);setContentView(f);
 }
 void scopeScreen(){
  FrameLayout f=screen(R.drawable.nogryo_bg,"اختر السكوب");
  String[] s={"سكوب 2","سكوب 3","سكوب 4","سكوب 6"};
  for(String x:s){Button b=btn(x,0xCCB8860B);
   b.setOnClickListener(v->{scope=x;numScreen();});box(f).addView(b);}
  Button r=btn("رجوع",0xCC222222);
  r.setOnClickListener(v->rangeScreen());box(f).addView(r);setContentView(f);
 }
 void numScreen(){
  FrameLayout f=screen(R.drawable.entry_bg,
   (gyro?"جيروسكوب":"بدون جيروسكوب")+" - "+range+" - "+scope);
  num=new EditText(this);
  num.setHint("اكتب رقم حساسيتك الحالي");
  num.setTextSize(22);num.setTextColor(Color.WHITE);
  num.setHintTextColor(Color.LTGRAY);num.setInputType(2);
  num.setGravity(Gravity.CENTER);num.setBackgroundColor(0xAA000000);
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,150);
  p.setMargins(20,14,20,14);num.setLayoutParams(p);
  Button a=btn("تشغيل المربع والقياس",0xCC0A7A2E);
  Button r=btn("رجوع",0xCC222222);
  a.setOnClickListener(v->startOver("aim"));
  r.setOnClickListener(v->rangeScreen());
  box(f).addView(num);box(f).addView(a);box(f).addView(r);setContentView(f);
 }
 void joyScreen(){
  FrameLayout f=screen(R.drawable.joy_screen,"فحص جوستك ودوج");
  joyInfo=new TextView(this);
  joyInfo.setText("حرّك إصبعك هنا: فوك يعني قدام  joyInfo.setTextSize(20);joyInfo.setTextColor(Color.WHITE);
  joyInfo.setGravity(Gravity.CENTER);joyInfo.setBackgroundColor(0xAA000000);
  joyInfo.setPadding(20,50,20,50);
  joyInfo.setOnTouchListener((v,e)->{
   float cx=v.getWidth()/2f,cy=v.getHeight()/2f;
   float dx=e.getX()-cx,dy=cy-e.getY();
   double ang=Math.toDegrees(Math.atan2(dx,dy));if(ang<0)ang+=360;
   double str=Math.min(100,Math.hypot(dx,dy)/cx*100);
   if(e.getAction()==0)joyStart=System.currentTimeMillis();
   long ms=System.currentTimeMillis()-joyStart;
   joyInfo.setText("الزاوية "+(int)ang+"°  القوة "+(int)str+"%\nX "+
    String.format("%.2f",dx/cx)+"  Y "+String.format("%.2f",dy/cy)+
    "  الوقت "+ms+"ms");
   return true;
  });
  Button a=btn("تشغيل مربع الجوستك فوق اللعبة",0xCC0A7A2E);
  Button r=btn("رجوع",0xCC222222);
  a.setOnClickListener(v->startOver("joy"));
  r.setOnClickListener(v->entry());
  box(f).addView(joyInfo);box(f).addView(a);box(f).addView(r);setContentView(f);
 }
 protected void onCreate(Bundle b){super.onCreate(b);
  if(Build.VERSION.SDK_INT>=33)
   requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},3);
  entry();}
}
