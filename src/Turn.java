package local.hisense.pageturn;
import android.accessibilityservice.*;
import android.content.*;
import android.view.accessibility.AccessibilityEvent;
import android.os.*;
import android.app.KeyguardManager;
import android.graphics.*;
import android.view.WindowManager;
import android.util.Log;

public class Turn extends AccessibilityService {
    static final String ACTION="hmct.intent.action.aikey.shortpress";
    static Turn live;
    static boolean reader;
    static long entered;
    static int hits, done;
    static long last;
    static String status="等待单按";
    static SharedPreferences prefs(Context c){return c.getSharedPreferences("settings",0);}
    static void report(String s){
        status=s;
        Log.i("InkTurn","received="+hits+" completed="+done+" "+s);
        if(Main.visible!=null) Main.visible.refresh();
    }
    static final BroadcastReceiver receiver=new BroadcastReceiver(){
        public void onReceive(Context c, Intent i){
            if(!ACTION.equals(i.getAction()))return;
            hits++;
            if(live==null || !reader || Main.visible!=null || !Apps.selected(c).contains(live.previous) || Apps.blocked(c,live.previous)){report("已收到 · 未选中此窗口或服务未连接");return;}
            if(!prefs(c).getBoolean("on",true)){report("已忽略 · 开关关闭");return;}
            if(!c.getSystemService(PowerManager.class).isInteractive() ||
                c.getSystemService(KeyguardManager.class).isKeyguardLocked()){report("已忽略 · 锁屏");return;}
            long now=SystemClock.elapsedRealtime();
            if(now-entered<320){report("已忽略 · 正在切换窗口");return;}
            if(now-last<450){report("已忽略 · 重复信号");return;}
            last=now;
            live.tap();
        }
    };
    static boolean listening;
    static void listen(Context c){
        boolean need=live!=null || Main.visible!=null;
        if(need==listening)return;
        Context app=c.getApplicationContext();
        if(need)app.registerReceiver(receiver,new IntentFilter(ACTION));
        else app.unregisterReceiver(receiver);
        listening=need;
    }
    protected void onServiceConnected(){live=this;reader=false;listen(this);report("服务已连接");}
    public void onAccessibilityEvent(AccessibilityEvent e){
        if(e.getEventType()!=AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED)return;
        String pkg=String.valueOf(e.getPackageName());
        String cls=String.valueOf(e.getClassName());
        boolean next=matches(pkg,cls);
        if(next && (!reader || !pkg.equals(previous))) entered=SystemClock.elapsedRealtime();
        previous=pkg;
        reader=next;
    }
    private String previous="";
    boolean matches(String pkg,String cls){
        if(!Apps.selected(this).contains(pkg) || Apps.blocked(this,pkg))return false;
        if(Apps.WX.equals(pkg))return "com.tencent.weread.ReaderFragmentActivity".equals(cls);
        if(Apps.FQ.equals(pkg))return "com.dragon.read.reader.ReaderActivity".equals(cls);
        try {
            return getPackageManager().getActivityInfo(new ComponentName(pkg,cls),0).enabled;
        }catch(android.content.pm.PackageManager.NameNotFoundException | SecurityException e){return false;}
    }
    public void onInterrupt(){reader=false;}
    public boolean onUnbind(Intent i){if(live==this){live=null;reader=false;listen(this);report("服务已断开");}return super.onUnbind(i);}
    void tap(){
        Point p=new Point();
        getSystemService(WindowManager.class).getDefaultDisplay().getRealSize(p);
        Path path=new Path();
        path.moveTo(p.x*.88f,p.y*.5f);
        GestureDescription g=new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(path,0,55)).build();
        if(!dispatchGesture(g,new GestureResultCallback(){
            public void onCompleted(GestureDescription d){done++;report("右侧轻触已完成");}
            public void onCancelled(GestureDescription d){report("轻触被取消");}
        },null))report("系统拒绝轻触");
    }
}
