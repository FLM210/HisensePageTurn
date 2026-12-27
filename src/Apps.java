package local.hisense.pageturn;

import android.app.Activity;
import android.content.*;
import android.content.pm.*;
import android.graphics.Color;
import android.os.Bundle;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.text.Collator;
import java.util.*;

public class Apps extends Activity {
    static final String WX="com.tencent.weread.eink", FQ="com.dragon.read";
    static final Set<String> defaults=new HashSet<>(Arrays.asList(WX,FQ));
    static Set<String> selected(Context c){
        return Turn.prefs(c).getStringSet("selected_v1",defaults);
    }
    static boolean blocked(Context c,String p){
        if(p.equals(c.getPackageName()) || p.equals("android") || p.equals("com.android.systemui")
            || p.equals("com.hmct.einklauncher"))return true;
        for(ResolveInfo r:c.getPackageManager().queryIntentActivities(
                new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),0))
            if(p.equals(r.activityInfo.packageName))return true;
        return false;
    }
    static class Item {
        final String pkg,label;
        Item(String p,String n){pkg=p;label=n;}
    }
    final ArrayList<Item> items=new ArrayList<>(),shown=new ArrayList<>();
    Set<String> checked;
    EditText search;
    TextView count;
    ListView list;
    int dp(int n){return Math.round(getResources().getDisplayMetrics().density*n);}
    final BaseAdapter rows=new BaseAdapter(){
        public int getCount(){return shown.size();}
        public Object getItem(int i){return shown.get(i);}
        public long getItemId(int i){return i;}
        public View getView(int i,View old,ViewGroup parent){
            CheckBox row=old==null?new CheckBox(Apps.this):(CheckBox)old;
            Item app=shown.get(i);
            row.setOnCheckedChangeListener(null);
            row.setText(app.label+"\n"+app.pkg);
            row.setTextSize(15);row.setTextColor(Color.BLACK);
            row.setMinHeight(dp(64));row.setPadding(dp(10),dp(6),dp(4),dp(6));
            row.setChecked(checked.contains(app.pkg));
            row.setTypeface(null,row.isChecked()?1:0);
            row.setOnCheckedChangeListener((v,on)->{
                if(on)checked.add(app.pkg);else checked.remove(app.pkg);
                v.setTypeface(null,on?1:0);
                save();
            });
            return row;
        }
    };
    void save(){
        Turn.prefs(this).edit().putStringSet("selected_v1",new HashSet<>(checked)).apply();
        updateCount();
    }
    void updateCount(){count.setText("生效应用  ·  已选 "+checked.size()+" 个");}
    void filter(){
        String q=search.getText().toString().trim().toLowerCase(Locale.ROOT);
        shown.clear();
        for(Item a:items)if(a.label.toLowerCase(Locale.ROOT).contains(q)||a.pkg.toLowerCase(Locale.ROOT).contains(q))shown.add(a);
        rows.notifyDataSetChanged();list.setSelection(0);
    }
    Button button(String label){
        Button b=new Button(this);b.setText(label);b.setTextColor(Color.BLACK);
        b.setLayoutParams(new LinearLayout.LayoutParams(0,dp(52),1));return b;
    }
    protected void onCreate(Bundle state){
        super.onCreate(state);
        Turn.reader=false;
        LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundColor(Color.WHITE);box.setPadding(dp(14),dp(8),dp(14),dp(6));setContentView(box);box.setFocusableInTouchMode(true);box.requestFocus();
        count=new TextView(this);count.setTextSize(21);count.setTextColor(Color.BLACK);count.setTypeface(null,1);
        box.addView(count);
        TextView hint=new TextView(this);hint.setText("勾选即保存。微信读书墨水屏版、番茄小说仅限正文，其他应用各页面均可能响应右侧轻触。");
        hint.setTextColor(Color.BLACK);hint.setTextSize(14);box.addView(hint);
        search=new EditText(this);search.setHint("搜索应用名称或包名");search.setSingleLine(true);
        search.setTextSize(17);search.setTextColor(Color.BLACK);search.setHintTextColor(Color.DKGRAY);
        box.addView(search,-1,dp(50));
        list=new ListView(this);list.setAdapter(rows);list.setDividerHeight(dp(1));
        box.addView(list,new LinearLayout.LayoutParams(-1,0,1));
        TextView empty=new TextView(this);empty.setText("没有匹配的应用");empty.setGravity(Gravity.CENTER);
        box.addView(empty,new LinearLayout.LayoutParams(-1,0,1));list.setEmptyView(empty);
        LinearLayout buttons=new LinearLayout(this);box.addView(buttons);
        Button none=button("全不选"),reset=button("恢复默认"),back=button("完成");
        buttons.addView(none);buttons.addView(reset);buttons.addView(back);
        none.setOnClickListener(v->{checked.clear();save();rows.notifyDataSetChanged();});
        reset.setOnClickListener(v->{checked.clear();for(Item a:items)if(defaults.contains(a.pkg))checked.add(a.pkg);
            save();search.setText("");});
        back.setOnClickListener(v->finish());
        search.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int a,int b,int c){}
            public void onTextChanged(CharSequence s,int a,int b,int c){filter();}
            public void afterTextChanged(Editable s){}
        });
    }
    protected void onResume(){
        super.onResume();Turn.reader=false;
        PackageManager pm=getPackageManager();
        items.clear();checked=new HashSet<>(selected(this));
        HashSet<String> seen=new HashSet<>();
        for(ResolveInfo r:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)){
            String p=r.activityInfo.packageName;
            if(blocked(this,p)||!seen.add(p))continue;
            items.add(new Item(p,r.loadLabel(pm).toString()));
        }
        checked.retainAll(seen);
        Collator coll=Collator.getInstance(Locale.CHINA);
        Collections.sort(items,(a,b)->checked.contains(a.pkg)==checked.contains(b.pkg)?
            coll.compare(a.label,b.label):(checked.contains(a.pkg)?-1:1));
        updateCount();filter();
    }
}
