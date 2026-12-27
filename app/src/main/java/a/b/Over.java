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
WindowManager wm;
String mode="aim",scope="",range="",num="",num2=""; boolean gyro=true,running=false;
View frame; LinearLayout ctrl; TextView report;
WindowManager.LayoutParams fp,cp,rp;
int fx=300,fy=300,fs=420;
MediaProjection mp; ImageReader ir; VirtualDisplay vd; HandlerThread ht; Handler bh;
ArrayList<float[]> pts=new ArrayList<>();
int bestY=0,bestR=0; float spreadY=0,spreadX=0,centY=-1,centX=-1;

public IBinder onBind(Intent i){return null;}
int sw(){DisplayMetrics d=new DisplayMetrics();wm.getDefaultDisplay().getRealMetrics(d);return d.widthPixels;}
int sh(){DisplayMetrics d=new DisplayMetrics();wm.getDefaultDisplay().getRealMetrics(d);return d.heightPixels;}
int type(){return Build.VERSION.SDK_INT>=26?WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY:WindowManager.LayoutParams.TYPE_PHONE;}
Button btn(String s){Button b=new Button(this);b.setText(s);b.setTextSize(17);b.setTextColor(Color.WHITE);
b.setBackgroundColor(0xCC222222);b.setPadding(18,8,18,8);return b;}
void moveFrame(int dx,int dy){fx=Math.max(0,Math.min(sw()-fs,fx+dx));fy=Math.max(0,Math.min(sh()-fs,fy+dy));
fp.x=fx;fp.y=fy;fp.width=fs;fp.height=fs;try{wm.updateViewLayout(frame,fp);}catch(Exception e){}}
void resize(int d){fs=Math.max(120,Math.min(900,fs+d));moveFrame(0,0);frame.invalidate();}

public int onStartCommand(Intent i,int f,int id){
if(i!=null){mode=i.getStringExtra("mode");if(mode==null)mode="aim";
gyro=i.getBooleanExtra("gyro",true);scope=i.getStringExtra("scope");
range=i.getStringExtra("range");num=i.getStringExtra("num");num2=i.getStringExtra("num2");}
NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
if(Build.VERSION.SDK_INT>=26)nm.createNotificationChannel(new NotificationChannel("z","z",NotificationManager.IMPORTANCE_LOW));
Notification n=new Notification.Builder(this,Build.VERSION.SDK_INT>=26?"z":null)
.setContentTitle("زهايمر كيمنك").setContentText("الفحص شغال").setSmallIcon(android.R.drawable.ic_dialog_info).build();
if(Build.VERSION.SDK_INT>=29)startForeground(1,n,ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION);
else startForeground(1,n);
wm=(WindowManager)getSystemService(WINDOW_SERVICE);
if(frame!=null)return START_STICKY;
boolean joy=mode.equals("joy");
fs=420;fx=sw()/2-210;fy=sh()/2-210;

frame=new View(this){protected void onDraw(Canvas c){Paint p=new Paint();p.setStyle(Paint.Style.STROKE);
p.setStrokeWidth(7);p.setColor(joy?Color.YELLOW:Color.GREEN);
if(joy)c.drawCircle(getWidth()/2f,getHeight()/2f,getWidth()/2f-6,p);
else c.drawRect(6,6,getWidth()-6,getHeight()-6,p);}};
int flags=WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
if(joy)flags|=WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
fp=new WindowManager.LayoutParams(fs,fs,type(),flags,PixelFormat.TRANSLUCENT);
fp.gravity=Gravity.TOP|Gravity.LEFT;fp.x=fx;fp.y=fy;wm.addView(frame,fp);
if(joy)frame.setVisibility(View.GONE);
else{final float[] t=new float[4];
frame.setOnTouchListener((v,e)->{if(e.getAction()==0){t[0]=e.getRawX();t[1]=e.getRawY();t[2]=fx;t[3]=fy;}
else if(e.getAction()==2){fx=(int)(t[2]+e.getRawX()-t[0]);fy=(int)(t[3]+e.getRawY()-t[1]);moveFrame(0,0);}return true;});}

ctrl=new LinearLayout(this);ctrl.setOrientation(LinearLayout.HORIZONTAL);ctrl.setBackgroundColor(0xAA000000);
Button minus=btn("-"),plus=btn("+"),start=btn("ابدأ"),res=btn("النتيجة"),close=btn("×");
minus.setOnClickListener(v->resize(-30));plus.setOnClickListener(v->resize(30));
start.setOnClickListener(v->{running=true;bestY=0;bestR=0;spreadY=0;spreadX=0;centY=-1;centX=-1;pts.clear();
if(joy)frame.setVisibility(View.GONE);
report.setText(joy?"حرّك الجوستك يمين ويسار وانت ترمي":"ارمي على الهدف وبعدها دوس النتيجة");});
res.setOnClickListener(v->{running=false;showResult(joy);});
close.setOnClickListener(v->stopSelf());
if(!joy){ctrl.addView(minus);ctrl.addView(plus);}
ctrl.addView(start);ctrl.addView(res);ctrl.addView(close);
cp=new WindowManager.LayoutParams(-2,-2,type(),WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
cp.gravity=Gravity.TOP|Gravity.CENTER_HORIZONTAL;cp.y=10;wm.addView(ctrl,cp);

report=new TextView(this);report.setTextColor(Color.WHITE);report.setTextSize(19);
report.setBackgroundColor(0xAA000000);report.setPadding(24,14,24,14);report.setGravity(Gravity.CENTER);
report.setText(joy?"دوس ابدأ وبعدها حرّك الجوستك":"خلّي الصندوق على مجسم النتيجة يمين الشاشة، وبعدها ابدأ");
rp=new WindowManager.LayoutParams(-2,-2,type(),
WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,PixelFormat.TRANSLUCENT);
rp.gravity=Gravity.TOP|Gravity.CENTER_HORIZONTAL;rp.y=110;wm.addView(report,rp);

if(i!=null&&i.getParcelableExtra("data")!=null){
MediaProjectionManager mpm=(MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE);
mp=mpm.getMediaProjection(i.getIntExtra("code",-1),(Intent)i.getParcelableExtra("data"));
ht=new HandlerThread("cap");ht.start();bh=new Handler(ht.getLooper());
int w=Math.min(sw(),1280),hh=sh()*w/Math.max(1,sw());
ir=ImageReader.newInstance(w,hh,PixelFormat.RGBA_8888,2);
vd=mp.createVirtualDisplay("z",w,hh,200,DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,ir.getSurface(),null,bh);
ir.setOnImageAvailableListener(x->readFrame(),bh);
}
return START_STICKY;
}

void readFrame(){
Image im=null;try{im=ir.acquireLatestImage();if(im==null||!running)return;
Image.Plane pl=im.getPlanes()[0];ByteBuffer buf=pl.getBuffer();
int iw=im.getWidth(),ih=im.getHeight(),stride=pl.getRowStride();
if(mode.equals("joy")){
long sx=0,sy=0,cnt=0;
for(int y=ih*55/100;y<ih;y+=3)for(int x=0;x<iw*40/100;x+=3){
int o=y*stride+x*4;if(o+2>=buf.capacity())continue;
int R=buf.get(o)&255,G=buf.get(o+1)&255,B=buf.get(o+2)&255;
if(R>185&&G>185&&B>185&&Math.abs(R-G)<30){sx+=x;sy+=y;cnt++;}
}
if(cnt>20)pts.add(new float[]{sx/(float)cnt/iw,sy/(float)cnt/ih});
return;
}
float kx=(float)iw/sw(),ky=(float)ih/sh();
int x0=(int)(fx*kx),y0=(int)(fy*ky),x1=(int)((fx+fs)*kx),y1=(int)((fy+fs)*ky);
x0=Math.max(0,x0);y0=Math.max(0,y0);x1=Math.min(iw-1,x1);y1=Math.min(ih-1,y1);
int step=3,gw=Math.max(1,(x1-x0)/step),gh=Math.max(1,(y1-y0)/step);
byte[] g=new byte[gw*gh];
for(int gy=0;gy<gh;gy++)for(int gx=0;gx<gw;gx++){
int x=x0+gx*step,y=y0+gy*step,o=y*stride+x*4;
if(o+2>=buf.capacity())continue;
int R=buf.get(o)&255,G=buf.get(o+1)&255,B=buf.get(o+2)&255;
if(R>180&&G>145&&B<110)g[gy*gw+gx]=1;
else if(R>155&&G<95&&B<95)g[gy*gw+gx]=2;
}
boolean[] seen=new boolean[gw*gh];int cy=0,cr=0;
float mnx=1,mxx=0,mny=1,mxy=0,sumx=0,sumy=0;int tot=0;
int[] q=new int[gw*gh];
for(int s=0;s<g.length;s++){
if(g[s]==0||seen[s])continue;
byte col=g[s];int head=0,tail=0,size=0;long ax=0,ay=0;
q[tail++]=s;seen[s]=true;
while(head<tail){int cur=q[head++];size++;ax+=cur%gw;ay+=cur/gw;
int cx2=cur%gw,cy2=cur/gw;
int[][] nb={{1,0},{-1,0},{0,1},{0,-1}};
for(int[] d:nb){int nx=cx2+d[0],ny=cy2+d[1];
if(nx<0||ny<0||nx>=gw||ny>=gh)continue;
int ni=ny*gw+nx;
if(!seen[ni]&&g[ni]==col){seen[ni]=true;q[tail++]=ni;}}}
if(size>=2){
if(col==1)cy++;else cr++;
float px=(ax/(float)size)/gw,py=(ay/(float)size)/gh;
mnx=Math.min(mnx,px);mxx=Math.max(mxx,px);
mny=Math.min(mny,py);mxy=Math.max(mxy,py);
sumx+=px;sumy+=py;tot++;
}
}
if(tot>0&&(cy+cr)>=(bestY+bestR)){
bestY=cy;bestR=cr;spreadX=mxx-mnx;spreadY=mxy-mny;
centX=sumx/tot;centY=sumy/tot;
}
}catch(Exception e){}finally{if(im!=null)im.close();}
}

void showResult(boolean joy){
if(joy){
if(pts.size()<5){report.setText("ما انقاس الجوستك، ما لكيت المقبض جوة يسار");return;}
float mnx=1,mxx=0,mny=1,mxy=0;
for(float[] p:pts){mnx=Math.min(mnx,p[0]);mxx=Math.max(mxx,p[0]);
mny=Math.min(mny,p[1]);mxy=Math.max(mxy,p[1]);}
float cx=(mnx+mxx)/2,cy=(mny+mxy)/2;
fs=300;fx=(int)(cx*sw())-150;fy=(int)(cy*sh())-150;
frame.setVisibility(View.VISIBLE);moveFrame(0,0);frame.invalidate();
String dir=(mxx-mnx)>(mxy-mny)*1.5?"يمين ويسار":
(mxy-mny)>(mxx-mnx)*1.5?"طالع ونازل":"دائري";
report.setText("انقاس الجوستك: الحركة "+dir+
"\nالعرض "+Math.round((mxx-mnx)*100)+"٪ والارتفاع "+Math.round((mxy-mny)*100)+"٪ من الشاشة");
return;
}
if(bestY+bestR==0){report.setText("ما انقاس شي، الصندوق مو على علامات المجسم");return;}
String diag;
if(spreadY>spreadX*1.5)diag="الانتشار عمودي، السكوب يصعد أو ينزل. غيّر درجة وحدة بس وارجع ارمي";
else if(spreadX>spreadY*1.5)diag="الانتشار يمين ويسار. غيّر درجة وحدة بس وارجع ارمي";
else diag="الانتشار متقارب، مو عمودي ولا أفقي واضح";
report.setText("أصفر جسم: "+bestY+"   أحمر راس: "+bestR+"\n"+diag);
}

public void onDestroy(){
try{if(frame!=null)wm.removeView(frame);}catch(Exception e){}
try{if(ctrl!=null)wm.removeView(ctrl);}catch(Exception e){}
try{if(report!=null)wm.removeView(report);}catch(Exception e){}
try{if(vd!=null)vd.release();}catch(Exception e){}
try{if(ir!=null)ir.close();}catch(Exception e){}
try{if(mp!=null)mp.stop();}catch(Exception e){}
super.onDestroy();
}
}
