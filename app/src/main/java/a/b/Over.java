package a.b;
import android.app.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.graphics.*;
import android.hardware.display.*;
import android.media.*;
import android.media.projection.*;
import android.os.*;
import android.util.DisplayMetrics;
import android.view.*;
import android.widget.*;
import java.nio.ByteBuffer;
import java.util.*;

public class Over extends Service {
 WindowManager wm; Handler h=new Handler(Looper.getMainLooper());
 String mode="aim",scope="",range="",num=""; boolean gyro=true,running=false;
 View frame; LinearLayout ctrl; TextView report;
 WindowManager.LayoutParams fp,cp,rp;
 int fx=300,fy=300,fs=420;
 MediaProjection mp; ImageReader ir; VirtualDisplay vd; HandlerThread ht; Handler bh;
 int maxY=0,maxR=0; float firstCy=-1,lastCy=-1;
 ArrayList<float[]> pts=new ArrayList<>();

 public IBinder onBind(Intent i){return null;}

 int sw(){DisplayMetrics d=new DisplayMetrics();wm.getDefaultDisplay().getRealMetrics(d);return d.widthPixels;}
 int sh(){DisplayMetrics d=new DisplayMetrics();wm.getDefaultDisplay().getRealMetrics(d);return d.heightPixels;}
 int type(){return Build.VERSION.SDK_INT>=26?WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY:WindowManager.LayoutParams.TYPE_PHONE;}

 Button btn(String s){Button b=new Button(this);b.setText(s);b.setTextSize(17);b.setTextColor(Color.WHITE);
  b.setBackgroundColor(0xCC222222);b.setPadding(18,8,18,8);return b;}

 void moveFrame(int dx,int dy){fx=Math.max(0,Math.min(sw()-fs,fx+dx));fy=Math.max(0,Math.min(sh()-fs,fy+dy));
  fp.x=fx;fp.y=fy;fp.width=fs;fp.height=fs;try{wm.updateViewLayout(frame,fp);}catch(Exception e){}}
 void resize(int d){fs=Math.max(140,Math.min(900,fs+d));moveFrame(0,0);frame.invalidate();}

 public int onStartCommand(Intent i,int f,int id){
  if(i!=null){mode=i.getStringExtra("mode");if(mode==null)mode="aim";
   gyro=i.getBooleanExtra("gyro",true);scope=i.getStringExtra("scope");
   range=i.getStringExtra("range");num=i.getStringExtra("num");}
  NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
  if(Build.VERSION.SDK_INT>=26)nm.createNotificationChannel(new NotificationChannel("z","z",NotificationManager.IMPORTANCE_LOW));
  Notification n=new Notification.Builder(this,Build.VERSION.SDK_INT>=26?"z":null)
   .setContentTitle("زهايمر كيمنك").setContentText("الفحص شغال").setSmallIcon(android.R.drawable.ic_dialog_info).build();
  if(Build.VERSION.SDK_INT>=29)startForeground(1,n,ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION);
  else startForeground(1,n);
  wm=(WindowManager)getSystemService(WINDOW_SERVICE);
  if(frame!=null)return START_STICKY;
  boolean joy=mode.equals("joy");
  if(joy){fs=460;fx=80;fy=Math.max(200,sh()-560);}else{fs=420;fx=sw()/2-210;fy=sh()/2-210;}

  frame=new View(this){protected void onDraw(Canvas c){Paint p=new Paint();p.setStyle(Paint.Style.STROKE);
   p.setStrokeWidth(7);p.setColor(joy?Color.YELLOW:Color.GREEN);
   if(joy)c.drawCircle(getWidth()/2f,getHeight()/2f,getWidth()/2f-6,p);
   else c.drawRect(6,6,getWidth()-6,getHeight()-6,p);}};
  int flags=WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
  if(joy)flags|=WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
  fp=new WindowManager.LayoutParams(fs,fs,type(),flags,PixelFormat.TRANSLUCENT);
  fp.gravity=Gravity.TOP|Gravity.LEFT;fp.x=fx;fp.y=fy;wm.addView(frame,fp);
  if(!joy){final float[] t=new float[4];
   frame.setOnTouchListener((v,e)->{if(e.getAction()==0){t[0]=e.getRawX();t[1]=e.getRawY();t[2]=fx;t[3]=fy;}
    else if(e.getAction()==2){fx=(int)(t[2]+e.getRawX()-t[0]);fy=(int)(t[3]+e.getRawY()-t[1]);moveFrame(0,0);}return true;});}

  ctrl=new LinearLayout(this);ctrl.setOrientation(LinearLayout.HORIZONTAL);ctrl.setBackgroundColor(0xAA000000);
  Button minus=btn("−"),plus=btn("+"),start=btn("بدء"),res=btn("النتيجة"),close=btn("×");
  minus.setOnClickListener(v->resize(-40));plus.setOnClickListener(v->resize(40));
  start.setOnClickListener(v->{running=true;maxY=0;maxR=0;firstCy=-1;lastCy=-1;pts.clear();
   report.setText(joy?"سوّي دوج يسار يمين وانت تضرب":"ارمي على الهدف");});
  res.setOnClickListener(v->{running=false;showResult();});
  close.setOnClickListener(v->stopSelf());
  ctrl.addView(minus);ctrl.addView(plus);
  if(joy){String[] ar={"◀","▶","▲","▼"};int[][] dd={{-30,0},{30,0},{0,-30},{0,30}};
   for(int k=0;k<4;k++){Button a=btn(ar[k]);final int q=k;a.setOnClickListener(v->moveFrame(dd[q][0],dd[q][1]));ctrl.addView(a);}}
  ctrl.addView(start);ctrl.addView(res);ctrl.addView(close);
  cp=new WindowManager.LayoutParams(-2,-2,type(),WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
  cp.gravity=Gravity.TOP|Gravity.CENTER_HORIZONTAL;cp.y=10;wm.addView(ctrl,cp);

  report=new TextView(this);report.setTextColor(Color.WHITE);report.setTextSize(19);
  report.setBackgroundColor(0xAA000000);report.setPadding(24,14,24,14);report.setGravity(Gravity.CENTER);
  report.setText(joy?"حط الدائرة الصفراء حول الجوستك بالأسهم، وبعدها بدء"
   :(gyro?"جيرو":"بدون جيرو")+" | "+scope+" | "+range+" | رقمك "+num+"\nحط الصندوق على الهدف وبعدها بدء");
  rp=new WindowManager.LayoutParams(-2,-2,type(),
   WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,PixelFormat.TRANSLUCENT);
  rp.gravity=Gravity.TOP|Gravity.CENTER_HORIZONTAL;rp.y=110;wm.addView(report,rp);

  if(i!=null&&i.getParcelableExtra("data")!=null){
   MediaProjectionManager mpm=(MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE);
   mp=mpm.getMediaProjection(i.getIntExtra("code",-1),(Intent)i.getParcelableExtra("data"));
   ht=new HandlerThread("cap");ht.start();bh=new Handler(ht.getLooper());
   int w=Math.min(sw(),1280),hh=w*sh()/Math.max(1,sw());
   ir=ImageReader.newInstance(w,hh,PixelFormat.RGBA_8888,2);
   vd=mp.createVirtualDisplay("z",w,hh,200,DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,ir.getSurface(),null,bh);
   ir.setOnImageAvailableListener(r->readFrame(),bh);
  }
  return START_STICKY;
 }

 void readFrame(){
  Image im=null;try{im=ir.acquireLatestImage();if(im==null||!running)return;
   Image.Plane pl=im.getPlanes()[0];ByteBuffer buf=pl.getBuffer();
   int iw=im.getWidth(),ih=im.getHeight(),stride=pl.getRowStride();
   float kx=(float)iw/sw(),ky=(float)ih/sh();
   int x0=(int)(fx*kx),y0=(int)(fy*ky),x1=(int)((fx+fs)*kx),y1=(int)((fy+fs)*ky);
   int yc=0,rc=0;long sx=0,sy=0,cnt=0;
   for(int y=Math.max(0,y0);y<Math.min(ih,y1);y+=4)for(int x=Math.max(0,x0);x<Math.min(iw,x1);x+=4){
    int o=y*stride+x*4;if(o+2>=buf.capacity())continue;
    int R=buf.get(o)&255,G=buf.get(o+1)&255,B=buf.get(o+2)&255;
    if(mode.equals("joy")){
     float cx=(x0+x1)/2f,cy=(y0+y1)/2f,rad=(x1-x0)/2f;
     if(Math.hypot(x-cx,y-cy)<rad&&R>175&&G>175&&B>175&&Math.abs(R-G)<35){sx+=x;sy+=y;cnt++;}
    }else{
     if(R>180&&G>145&&B<110){yc++;sx+=x;sy+=y;cnt++;}
     else if(R>155&&G<95&&B<95){rc++;sx+=x;sy+=y;cnt++;}
    }
   }
   if(mode.equals("joy")){
    if(cnt>25){float cx=(x0+x1)/2f,cy=(y0+y1)/2f,rad=Math.max(1,(x1-x0)/2f);
     pts.add(new float[]{(sx/(float)cnt-cx)/rad,(sy/(float)cnt-cy)/rad});}
   }else{
    if(yc>maxY)maxY=yc;if(rc>maxR)maxR=rc;
    if(cnt>8){float cy=sy/(float)cnt;if(firstCy<0)firstCy=cy;lastCy=cy;}
   }
  }catch(Exception e){}finally{if(im!=null)im.close();}
 }

 void showResult(){
  if(mode.equals("joy")){
   if(pts.size()<10){report.setText("ما قريت حركة كافية، كبّر الدائرة حول الجوستك وارجع بدء");return;}
   float ldx=0,ldy=0,rdx=0,rdy=0;int ln=0,rn=0;
   for(float[] p:pts){if(p[0]<-0.25){ldx+=p[0];ldy+=p[1];ln++;}else if(p[0]>0.25){rdx+=p[0];rdy+=p[1];rn++;}}
   if(ln==0||rn==0){report.setText("سوّي دوج للجهتين يسار ويمين وارجع النتيجة");return;}
   ldx/=ln;ldy/=ln;rdx/=rn;rdy/=rn;
   double la=Math.toDegrees(Math.atan2(Math.abs(ldy),Math.abs(ldx)));
   double ra=Math.toDegrees(Math.atan2(Math.abs(rdy),Math.abs(rdx)));
   int shiftX=(int)((Math.abs(rdx)-Math.abs(ldx))*fs/4);
   int shiftY=(int)(-(ldy+rdy)/2*fs/3);
   String s="دوج يسار: ميلان "+(int)la+"° "+(ldy>0.12?"نازل جوة":ldy<-0.12?"صاعد فوك":"عدل")
    +"\nدوج يمين: ميلان "+(int)ra+"° "+(rdy>0.12?"نازل جوة":rdy<-0.12?"صاعد فوك":"عدل");
   if(Math.abs(shiftX)<18&&Math.abs(shiftY)<18)s+="\nموقع الجوستك زين، خليه بمكانه";
   else{moveFrame(shiftX,shiftY);s+="\nحرّكت الدائرة الصفراء للمكان الصح، طابق جوستك اللعبة عليها";}
   report.setText(s);return;
  }
  float base=0;try{base=Float.parseFloat(num);}catch(Exception e){}
  float rise=(firstCy>=0&&lastCy>=0)?(firstCy-lastCy):0;
  String dir;float sug=base;
  if(rise>18){dir="الطلقات تصعد، نقصان";sug=base*0.9f;}
  else if(rise<-18){dir="الطلقات تنزل، زيادة";sug=base*1.1f;}
  else dir="الصعود والنزول زين، خلي الرقم";
  report.setText((gyro?"جيرو":"بدون جيرو")+" "+scope+" | ضربات صفر: "+maxY+" | حمر: "+maxR
   +"\n"+dir+(base>0&&sug!=base?(" | رقمك "+(int)base+" يصير "+(int)sug):""));
 }

 public void onDestroy(){
  try{if(frame!=null)wm.removeView(frame);}catch(Exception e){}
  try{if(ctrl!=null)wm.removeView(ctrl);}catch(Exception e){}
  try{if(report!=null)wm.removeView(report);}catch(Exception e){}
  try{if(vd!=null)vd.release();}catch(Exception e){}
  try{if(mp!=null)mp.stop();}catch(Exception e){}
  super.onDestroy();
 }
}
