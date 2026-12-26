package a.b;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.hardware.display.*;
import android.media.*;
import android.media.projection.*;
import android.os.*;
import android.util.*;
import android.view.*;
import android.widget.*;
import java.nio.*;

public class Over extends Service {
 WindowManager wm;
 FrameLayout aimBox,joyBox;
 LinearLayout ctrl;
 TextView report;
 WindowManager.LayoutParams ap,jp;
 int size=420,joySize=360,W,H,cw,ch;
 ImageReader reader;
 MediaProjection proj;
 Bitmap latest,base;
 String mode="aim",range="",scope="",num="";
 boolean gyro=true;
 public IBinder onBind(Intent i){return null;}
 FrameLayout frame(int color){
  FrameLayout f=new FrameLayout(this);
  android.graphics.drawable.GradientDrawable g=
   new android.graphics.drawable.GradientDrawable();
  g.setColor(0);g.setStroke(8,color);f.setBackground(g);return f;
 }
 Button small(String s){
  Button b=new Button(this);
  b.setText(s);b.setTextSize(17);b.setTextColor(Color.WHITE);
  b.setTypeface(Typeface.DEFAULT_BOLD);b.setBackgroundColor(0xCC0A7A2E);
  b.setLayoutParams(new LinearLayout.LayoutParams(150,120));return b;
 }
 void drag(Button b,WindowManager.LayoutParams p,View v){
  b.setOnTouchListener(new View.OnTouchListener(){
   float sx,sy;int ox,oy;
   public boolean onTouch(View vv,MotionEvent e){
    if(e.getAction()==0){sx=e.getRawX();sy=e.getRawY();ox=p.x;oy=p.y;}
    if(e.getAction()==2){p.x=ox+(int)(e.getRawX()-sx);
     p.y=oy+(int)(e.getRawY()-sy);wm.updateViewLayout(v,p);}
    return true;
   }});
 }
 Bitmap grab(){
  try{
   Image im=reader.acquireLatestImage();
   if(im==null)return latest;
   Image.Plane pl=im.getPlanes()[0];
   ByteBuffer buf=pl.getBuffer();
   int ps=pl.getPixelStride(),rs=pl.getRowStride();
   Bitmap bmp=Bitmap.createBitmap(cw+(rs-ps*cw)/ps,ch,Bitmap.Config.ARGB_8888);
   bmp.copyPixelsFromBuffer(buf);im.close();
   latest=Bitmap.createBitmap(bmp,0,0,cw,ch);return latest;
  }catch(Exception e){return latest;}
 }
 int gray(Bitmap b,int x,int y){
  if(x<0||y<0||x>=b.getWidth()||y>=b.getHeight())return 0;
  int c=b.getPixel(x,y);
  return (Color.red(c)+Color.green(c)+Color.blue(c))/3;
 }
 int[] shift(Bitmap a,Bitmap b,int rx,int ry,int rw,int rh){
  int best=999999,bx=0,by=0;
  for(int dy=-45;dy<=45;dy+=3)for(int dx=-24;dx<=24;dx+=3){
   long sum=0;int n=0;
   for(int y=ry+50;y<ry+rh-50;y+=6)for(int x=rx+50;x<rx+rw-50;x+=6){
    sum+=Math.abs(gray(a,x,y)-gray(b,x+dx,y+dy));n++;}
   int avg=n==0?999999:(int)(sum/n);
   if(avg<best){best=avg;bx=dx;by=dy;}
  }
  return new int[]{bx,by,best};
 }
 String result(){
  Bitmap now=grab();
  if(base==null||now==null)return "دوس بدء أول، بعدها اضرب وسوّي دوج";
  float sx=(float)cw/W,sy=(float)ch/H;
  int[] s=shift(base,now,(int)(ap.x*sx),(int)(ap.y*sy),
   (int)(size*sx),(int)(size*sy));
  int up=s[1]*2;String aimTxt;
  if(up>18)aimTxt="الأيم يصعد عندك "+up+" بكسل، الـADS عالي، عندك زيادة";
  else if(up<-18)aimTxt="الأيم ينزل عندك "+(-up)+" بكسل، الـADS ناقص";
  else aimTxt="الأيم ثابت تقريبا، الصعود "+up+" بكسل";
  String sug="";
  try{
   double n=Double.parseDouble(num);
   double nn=n*(1-up/400.0);if(nn<1)nn=1;
   sug="\nاخترت "+(gyro?"جيروسكوب":"بدون جيروسكوب")+" "+range+" "+scope+
    " رقمك "+num+" جرّب "+String.format("%.0f",nn);
  }catch(Exception e){}
  int yellow=0,red=0,upper=0,lower=0;
  int ax0=(int)(ap.x*sx),ay0=(int)(ap.y*sy);
  int aw=(int)(size*sx),ah=(int)(size*sy);
  for(int y=ay0;y<ay0+ah;y+=2)for(int x=ax0;x<ax0+aw;x+=2){
   if(x<0||y<0||x>=now.getWidth()||y>=now.getHeight())continue;
   int c=now.getPixel(x,y);
   int r=Color.red(c),g=Color.green(c),b=Color.blue(c);
   boolean isY=r>180&&g>140&&b<110;
   boolean isR=r>170&&g<90&&b<90;
   if(isY)yellow++;if(isR)red++;
   if(isY||isR){if(y<ay0+ah/2)upper++;else lower++;}
  }
  String hitTxt="الضربات صفراء "+yellow+" حمراء "+red+
   " | فوك "+upper+" جوة body "+lower;
  if(red>yellow&&red>20)hitTxt+="\nالحمر أكثر، ضرباتك قوية";
  else if(yellow>20)hitTxt+="\nالصفر أكثر، راجع الصعود والنزول";
  else hitTxt+="\nما بيّنت ضربات، دوس النتيجة والضربات ظاهرة";
  int jx=(int)(jp.x*sx),jy=(int)(jp.y*sy);
  int jw=(int)(joySize*sx),jh=(int)(joySize*sy);
  long cx=0,cy=0,cnt=0;
  for(int y=jy;y<jy+jh;y+=4)for(int x=jx;x<jx+jw;x+=4){
   if(Math.abs(gray(base,x,y)-gray(now,x,y))>45){
    cx+=x-(jx+jw/2);cy+=(jy+jh/2)-y;cnt++;}
  }
  String joyTxt;
  if(cnt<20)joyTxt="الجوستك ما بيّنت حركته، خلّي الأصفر حوله بالضبط";
  else{
   double ax=cx/(double)cnt,ay=cy/(double)cnt;
   double ang=Math.toDegrees(Math.atan2(ax,ay));if(ang<0)ang+=360;
   String dir=ay>12?"طالع قدام":ay<-12?"راجع ورا":"ثابت قدام ورا";
   if(ax>12)dir+=" ويمين";else if(ax<-12)dir+=" ويسار";
   joyTxt="الجوستك "+dir+"، الزاوية "+(int)ang+"°";
  }
  return aimTxt+sug+"\n"+hitTxt+"\n"+joyTxt;
 }
 public int onStartCommand(Intent i,int f,int id){
  if(aimBox!=null)return START_STICKY;
  mode=i.getStringExtra("mode");gyro=i.getBooleanExtra("gyro",true);
  range=i.getStringExtra("range");scope=i.getStringExtra("scope");
  num=i.getStringExtra("num");
  if(Build.VERSION.SDK_INT>=26){
   NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
   nm.createNotificationChannel(new NotificationChannel("z","z",2));
  }
  Notification.Builder nb=Build.VERSION.SDK_INT>=26?
   new Notification.Builder(this,"z"):new Notification.Builder(this);
    android.app.Notification notif=nb.setContentTitle("زهايمر كيمنك")
   .setSmallIcon(android.R.drawable.ic_dialog_info).build();
  if(Build.VERSION.SDK_INT>=29)
   startForeground(1,notif,android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION);
  else startForeground(1,notif);
  wm=(WindowManager)getSystemService(WINDOW_SERVICE);
  DisplayMetrics dm=new DisplayMetrics();
  wm.getDefaultDisplay().getRealMetrics(dm);
  W=dm.widthPixels;H=dm.heightPixels;cw=W/2;ch=H/2;
  MediaProjectionManager mpm=
   (MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE);
  proj=mpm.getMediaProjection(i.getIntExtra("code",0),
   (Intent)i.getParcelableExtra("data"));
  proj.registerCallback(new MediaProjection.Callback(){},null);
  reader=ImageReader.newInstance(cw,ch,1,3);
  proj.createVirtualDisplay("z",cw,ch,dm.densityDpi,
   DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
   reader.getSurface(),null,null);
  aimBox=frame(Color.GREEN);
  View dot=new View(this);dot.setBackgroundColor(Color.RED);
  aimBox.addView(dot,new FrameLayout.LayoutParams(14,14,Gravity.CENTER));
  ap=new WindowManager.LayoutParams(size,size,2038,8|16,-3);
  ap.gravity=Gravity.TOP|Gravity.START;ap.x=W/2-size/2;ap.y=H/3;
  wm.addView(aimBox,ap);
  joyBox=frame(Color.YELLOW);
  jp=new WindowManager.LayoutParams(joySize,joySize,2038,8|16,-3);
  jp.gravity=Gravity.TOP|Gravity.START;jp.x=40;jp.y=H-joySize-160;
  wm.addView(joyBox,jp);
  report=new TextView(this);
  report.setText("الأخضر على هدف التدريب والأصفر حول الجوستك، دوس بدء");
  report.setTextSize(18);report.setTextColor(Color.WHITE);
  report.setBackgroundColor(0xCC000000);report.setPadding(20,14,20,14);
  WindowManager.LayoutParams rp=   new WindowManager.LayoutParams(-2,-2,2038,8|16,-3);
  rp.gravity=Gravity.TOP|Gravity.CENTER;rp.y=150;
  wm.addView(report,rp);
  ctrl=new LinearLayout(this);ctrl.setOrientation(0);
  Button start=small("بدء"),res=small("النتيجة"),z=small("Z"),
   j=small("J"),plus=small("+"),x=small("×");
  ctrl.addView(start);ctrl.addView(res);ctrl.addView(z);
  ctrl.addView(j);ctrl.addView(plus);ctrl.addView(x);
  WindowManager.LayoutParams cp=
   new WindowManager.LayoutParams(-2,-2,2038,8,-3);
  cp.gravity=Gravity.TOP|Gravity.CENTER;cp.y=10;
  wm.addView(ctrl,cp);
  start.setOnClickListener(v->{base=grab();
   report.setText("بدا القياس، اضرب وسوّي دوج وبعدها دوس النتيجة");});
  res.setOnClickListener(v->report.setText(result()));
  plus.setOnClickListener(v->{size+=50;ap.width=size;ap.height=size;
   wm.updateViewLayout(aimBox,ap);});
  x.setOnClickListener(v->stopSelf());
  drag(z,ap,aimBox);drag(j,jp,joyBox);
  return START_STICKY;
 }
 public void onDestroy(){
  try{wm.removeView(aimBox);wm.removeView(joyBox);
   wm.removeView(ctrl);wm.removeView(report);}catch(Exception e){}
  aimBox=null;super.onDestroy();
 }
}
