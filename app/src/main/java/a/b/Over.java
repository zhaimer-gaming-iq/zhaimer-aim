package a.b;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.widget.*;

public class Over extends Service {
 WindowManager wm;
 FrameLayout box;
 LinearLayout ctrl;
 WindowManager.LayoutParams bp,cp;
 int size=420;

 public IBinder onBind(Intent i){return null;}

 Button small(String s){
  Button b=new Button(this);
  b.setText(s); b.setTextSize(20); b.setTextColor(Color.WHITE);
  b.setTypeface(Typeface.DEFAULT_BOLD);
  b.setBackgroundColor(0xCC0A7A2E);
  b.setLayoutParams(new LinearLayout.LayoutParams(130,130));
  return b;
 }
 public int onStartCommand(Intent i,int f,int id){
  if(box!=null)return START_STICKY;
  String mode=i.getStringExtra("mode");
  boolean gyro=i.getBooleanExtra("gyro",true);
  String info="joy".equals(mode)?"مربع جوستك: اللمس يمر للعبة":
   (gyro?"جيروسكوب":"بدون جيروسكوب")+" | "+
   i.getStringExtra("range")+" | "+i.getStringExtra("scope")+
   " | رقمك "+i.getStringExtra("num");
  wm=(WindowManager)getSystemService(WINDOW_SERVICE);
  box=new FrameLayout(this);
  box.setBackgroundColor(0x2200FF00);
  android.graphics.drawable.GradientDrawable g=
   new android.graphics.drawable.GradientDrawable();
  g.setColor(0x2200FF00); g.setStroke(8,Color.GREEN);
  box.setBackground(g);
  TextView t=new TextView(this);
  t.setText(info); t.setTextSize(15); t.setTextColor(Color.WHITE);
  t.setBackgroundColor(0xAA000000); t.setPadding(10,6,10,6);
  box.addView(t,new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.CENTER));
  View dot=new View(this);
  dot.setBackgroundColor(Color.RED);
  box.addView(dot,new FrameLayout.LayoutParams(14,14,Gravity.CENTER));
  bp=new WindowManager.LayoutParams(size,size,2038,8|16,-3);
  bp.gravity=Gravity.TOP|Gravity.START; bp.x=200; bp.y=300;
  wm.addView(box,bp);

  ctrl=new LinearLayout(this);
  ctrl.setOrientation(1);
  Button z=small("Z"),plus=small("+"),minus=small("-"),x=small("×");
  ctrl.addView(z); ctrl.addView(plus);
  ctrl.addView(minus); ctrl.addView(x);
  cp=new WindowManager.LayoutParams(-2,-2,2038,8,-3);
  cp.gravity=Gravity.TOP|Gravity.END; cp.x=10; cp.y=300;
  wm.addView(ctrl,cp);

  plus.setOnClickListener(v->{size+=60;bp.width=size;bp.height=size;
   wm.updateViewLayout(box,bp);});
  minus.setOnClickListener(v->{if(size>180)size-=60;
   bp.width=size;bp.height=size;wm.updateViewLayout(box,bp);});
  x.setOnClickListener(v->stopSelf());
  z.setOnTouchListener(new View.OnTouchListener(){
   float sx,sy; int ox,oy; long down;
   public boolean onTouch(View v,MotionEvent e){
    if(e.getAction()==0){sx=e.getRawX();sy=e.getRawY();
     ox=bp.x;oy=bp.y;down=System.currentTimeMillis();}
    if(e.getAction()==2){bp.x=ox+(int)(e.getRawX()-sx);
     bp.y=oy+(int)(e.getRawY()-sy);wm.updateViewLayout(box,bp);}
    if(e.getAction()==1&&System.currentTimeMillis()-down<200&&
     Math.abs(e.getRawX()-sx)<10)
     box.setVisibility(box.getVisibility()==0?4:0);
    return true;
   }
  });
  return START_STICKY;
 }
 public void onDestroy(){
  if(box!=null)wm.removeView(box);
  if(ctrl!=null)wm.removeView(ctrl);
  box=null;ctrl=null;
  super.onDestroy();
 }
}
