package a.b;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.util.DisplayMetrics;
import android.view.*;
import android.widget.*;

public class Over extends Service {
WindowManager wm;
String hand="medium";
View red,green; LinearLayout ctrl; TextView report;
WindowManager.LayoutParams rp,gp,cp,tp;
int fx=200,fy=400,fs=300;

public IBinder onBind(Intent i){return null;}
int sw(){DisplayMetrics d=new DisplayMetrics();wm.getDefaultDisplay().getRealMetrics(d);return d.widthPixels;}
int sh(){DisplayMetrics d=new DisplayMetrics();wm.getDefaultDisplay().getRealMetrics(d);return d.heightPixels;}
int type(){return Build.VERSION.SDK_INT>=26?WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY:WindowManager.LayoutParams.TYPE_PHONE;}
Button btn(String s){Button b=new Button(this);b.setText(s);b.setTextSize(16);b.setTextColor(Color.WHITE);
b.setBackgroundColor(0xCC222222);b.setPadding(16,8,16,8);return b;}
int sizeNum(){return hand.equals("small")?65:hand.equals("large")?85:75;}
String sizeText(){return hand.equals("small")?"60 / 65 / 70":hand.equals("large")?"80 / 85 / 90":"60 / 75 / 80";}
float idealX(){return hand.equals("small")?9f:hand.equals("large")?16f:12f;}
float idealY(){return hand.equals("small")?83f:hand.equals("large")?77f:80f;}
void placeRed(){rp.x=fx;rp.y=fy;rp.width=fs;rp.height=fs;
try{wm.updateViewLayout(red,rp);}catch(Exception e){}red.invalidate();}
void setHand(String h){hand=h;fs=sizeNum()*4;placeRed();
report.setText("حط الدائرة الحمرة على مكان جوستكك القديم، وبعدها ابدأ");}

public int onStartCommand(Intent i,int f,int id){
NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
if(Build.VERSION.SDK_INT>=26)nm.createNotificationChannel(new NotificationChannel("z","z",NotificationManager.IMPORTANCE_LOW));
Notification n=new Notification.Builder(this,Build.VERSION.SDK_INT>=26?"z":null)
.setContentTitle("زهايمر كيمنك").setContentText("تعديل جوستك").setSmallIcon(android.R.drawable.ic_dialog_info).build();
startForeground(1,n);
wm=(WindowManager)getSystemService(WINDOW_SERVICE);
if(red!=null)return START_STICKY;
fs=sizeNum()*4;fx=sw()*12/100-fs/2;fy=sh()*80/100-fs/2;

red=new View(this){protected void onDraw(Canvas c){Paint p=new Paint();
p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(8);p.setColor(Color.RED);
c.drawCircle(getWidth()/2f,getHeight()/2f,getWidth()/2f-6,p);
p.setStyle(Paint.Style.FILL);c.drawCircle(getWidth()/2f,getHeight()/2f,10,p);}};
rp=new WindowManager.LayoutParams(fs,fs,type(),
WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
rp.gravity=Gravity.TOP|Gravity.LEFT;rp.x=fx;rp.y=fy;wm.addView(red,rp);
final float[] t=new float[4];
red.setOnTouchListener((v,e)->{if(e.getAction()==0){t[0]=e.getRawX();t[1]=e.getRawY();t[2]=fx;t[3]=fy;}
else if(e.getAction()==2){fx=(int)(t[2]+e.getRawX()-t[0]);fy=(int)(t[3]+e.getRawY()-t[1]);
fx=Math.max(0,Math.min(sw()-fs,fx));fy=Math.max(0,Math.min(sh()-fs,fy));placeRed();}return true;});

green=new View(this){protected void onDraw(Canvas c){Paint p=new Paint();
p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(8);p.setColor(Color.GREEN);
c.drawCircle(getWidth()/2f,getHeight()/2f,getWidth()/2f-6,p);
p.setStyle(Paint.Style.FILL);c.drawCircle(getWidth()/2f,getHeight()/2f,10,p);}};
gp=new WindowManager.LayoutParams(fs,fs,type(),
WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
PixelFormat.TRANSLUCENT);
gp.gravity=Gravity.TOP|Gravity.LEFT;wm.addView(green,gp);
green.setVisibility(View.GONE);

ctrl=new LinearLayout(this);ctrl.setOrientation(LinearLayout.HORIZONTAL);
ctrl.setBackgroundColor(0xAA000000);
Button bs=btn("صغيرة"),bm=btn("وسط"),bl=btn("كبيرة");
Button start=btn("ابدأ"),res=btn("النتيجة"),close=btn("×");
bs.setOnClickListener(v->setHand("small"));
bm.setOnClickListener(v->setHand("medium"));
bl.setOnClickListener(v->setHand("large"));
start.setOnClickListener(v->{red.setVisibility(View.GONE);green.setVisibility(View.GONE);
report.setText("دودج واضرب عادي، وبعدها دوس النتيجة");});
res.setOnClickListener(v->showResult());
close.setOnClickListener(v->stopSelf());
ctrl.addView(bs);ctrl.addView(bm);ctrl.addView(bl);
ctrl.addView(start);ctrl.addView(res);ctrl.addView(close);
cp=new WindowManager.LayoutParams(-2,-2,type(),
WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
cp.gravity=Gravity.TOP|Gravity.CENTER_HORIZONTAL;cp.y=10;wm.addView(ctrl,cp);

report=new TextView(this);report.setTextColor(Color.WHITE);report.setTextSize(18);
report.setBackgroundColor(0xAA000000);report.setPadding(24,14,24,14);
report.setGravity(Gravity.CENTER);
report.setText("اختار حجم إيدك، وحط الدائرة الحمرة على مكان جوستكك القديم، وبعدها ابدأ");
tp=new WindowManager.LayoutParams(-2,-2,type(),
WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
PixelFormat.TRANSLUCENT);
tp.gravity=Gravity.TOP|Gravity.CENTER_HORIZONTAL;tp.y=110;wm.addView(report,tp);
return START_STICKY;
}

void showResult(){
float markX=(fx+fs/2f)/sw()*100f;
float markY=(fy+fs/2f)/sh()*100f;
float ix=idealX(),iy=idealY();
gp.width=fs;gp.height=fs;
gp.x=(int)(ix/100f*sw())-fs/2;
gp.y=(int)(iy/100f*sh())-fs/2;
try{wm.updateViewLayout(green,gp);}catch(Exception e){}
red.setVisibility(View.VISIBLE);green.setVisibility(View.VISIBLE);
green.invalidate();
int px=Math.round(Math.abs(markX-ix)/0.5f);
int py=Math.round(Math.abs(markY-iy)/0.5f);
int m=Math.max(px,py);
String dirX=px==0?"":(ix>markX?"يمين "+px+" ضغطة":"يسار "+px+" ضغطة");
String dirY=py==0?"":(iy>markY?"جوة "+py+" ضغطة":"فوك "+py+" ضغطة");
String move=(dirX+" "+dirY).trim();
if(m==0)report.setText("مضبوط! هذا مكانك الصحيح 🔥\nحجم جوستكك: "+sizeText());
else report.setText("الحمرة مكانك القديم، والخضرة المكان الرسمي\nحرّك جوستكك "+move+"\nحجم جوستكك: "+sizeText());
}

public void onDestroy(){
try{if(red!=null)wm.removeView(red);}catch(Exception e){}
try{if(green!=null)wm.removeView(green);}catch(Exception e){}
try{if(ctrl!=null)wm.removeView(ctrl);}catch(Exception e){}
try{if(report!=null)wm.removeView(report);}catch(Exception e){}
super.onDestroy();
}
}
