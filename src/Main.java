package local.hisense.pageturn;
import android.app.Activity;
import android.os.Bundle;
import android.widget.*;
import android.graphics.Color;
import android.content.Intent;
import android.provider.Settings;
public class Main extends Activity{
    static Main visible;
    LinearLayout box;
    TextView diag;
    Button apps;
    TextView line(String s,int size){
        TextView t=new TextView(this);
        t.setText(s); t.setTextSize(size);t.setTextColor(Color.BLACK);t.setPadding(0,16,0,16);
        box.addView(t);return t;
    }
    protected void onCreate(Bundle b){
        super.onCreate(b);
        ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(Color.WHITE);
        box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);
        int gap=(int)(24*getResources().getDisplayMetrics().density);
        box.setPadding(gap,gap,gap,gap);scroll.addView(box);setContentView(scroll);
        line("墨屏翻页",30).setTypeface(null,1);
        apps=new Button(this);
        apps.setOnClickListener(v->startActivity(new Intent(this,Apps.class)));box.addView(apps);
        Switch sw=new Switch(this);sw.setText("AI 键单按翻页");sw.setTextSize(20);sw.setTextColor(Color.BLACK);
        sw.setChecked(Turn.prefs(this).getBoolean("on",true));
        sw.setOnCheckedChangeListener((v,x)->Turn.prefs(this).edit().putBoolean("on",x).apply());
        box.addView(sw);
        line("开启无障碍中的「墨屏翻页」，再进入正文。单按等同于轻触屏幕右侧。双击和长按仍由系统处理。",16);
        Button settings=new Button(this);settings.setText("打开无障碍设置");
        settings.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));box.addView(settings);
        line("本次运行诊断",19).setTypeface(null,1);
        diag=line("",16);
        line("可在此单按测试接收。轻触次数仅表示手势完成。若无响应，请退出正文再进入。",15);
        line("1.2 · 离线使用 · 不读取页面内容",14);
    }
    void refresh(){apps.setText("选择生效应用　·　已选 "+Apps.selected(this).size()+" 个");diag.setText("无障碍服务"+(Turn.live==null?"未连接":"已连接")+"\n收到单按 "+Turn.hits+" 次　轻触 "+Turn.done+" 次\n"+Turn.status);}
    protected void onResume(){super.onResume();visible=this;Turn.reader=false;Turn.listen(this);refresh();}
    protected void onPause(){visible=null;Turn.listen(this);super.onPause();}
}
