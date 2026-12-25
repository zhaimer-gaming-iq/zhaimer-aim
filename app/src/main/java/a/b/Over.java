package a.b;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.widget.*;
public class Over extends Service {
 WindowManager wm; LinearLayout box;
 WindowManager.LayoutParams p; int size=420;
 float sx,sy; int px,py;
 public IBinder onBind(Intent i){return null;}
 Button btn(String s){Button b=new Button(this);b.setText(s);
  b.setTextColor(Color.GREEN);b.setBackgroundColor(0xAA000000);return b;}
 public int onStartCommand(Intent i,int f,int s){
  if(box!=null)return START_STICKY;
  String mode=i!=null?i.getStringExtra("mode"):"فحص";
  wm=(WindowManager)getSystemService(WINDOW_SERVICE);
  box=new LinearLayout(this);box.setOrientation(1);
  box.setBackgroundColor(0x2200FF00);box.setPadding(8,8,8,8);
  TextView t=new TextView(this);t.setText(mode);
  t.setTextColor(Color.GREEN);t.setTextSize(18);t.setGravity(17);
  box.addView(t);
  View fr=new View(this);fr.setBackgroundColor(0x1100FF00);
  box.addView(fr,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout row=new LinearLayout(this);
  Button pl=btn("+"),mn=btn("-"),cl=btn("X");
  row.addView(pl,new LinearLayout.LayoutParams(0,110,1));
  row.addView(mn,new LinearLayout.LayoutParams(0,110,1));
  row.addView(cl,new LinearLayout.LayoutParams(0,110,1));
  box.addView(row);
  int ty=Build.VERSION.SDK_INT>=26?2038:2002;
  p=new WindowManager.LayoutParams(size,size,ty,8,-3);
  p.gravity=17;
  pl.setOnClickListener(v->{size+=60;p.width=size;p.height=size;wm.updateViewLayout(box,p);});
  mn.setOnClickListener(v->{if(size>220)size-=60;p.width=size;p.height=size;wm.updateViewLayout(box,p);});
  cl.setOnClickListener(v->stopSelf());
  box.setOnTouchListener((v,e)->{
   if(e.getAction()==0){sx=e.getRawX();sy=e.getRawY();px=p.x;py=p.y;}
   else if(e.getAction()==2){p.x=px+(int)(e.getRawX()-sx);
    p.y=py+(int)(e.getRawY()-sy);wm.updateViewLayout(box,p);}
   return true;});
  wm.addView(box,p);return START_STICKY;}
 public void onDestroy(){if(box!=null)wm.removeView(box);super.onDestroy();}
}
