package local.defaultplus;
import android.app.*;import android.os.*;import android.view.*;import android.widget.*;import android.content.*;import android.content.pm.*;import android.graphics.*;import android.graphics.drawable.*;import java.util.*;
public class Main extends Activity{
 Handler h=new Handler(Looper.getMainLooper()); public void onDestroy(){h.removeCallbacksAndMessages(null);super.onDestroy();} Store s;LinearLayout box;String id;Map<String,String> apps=new LinkedHashMap<>();
 int dp(int n){return (int)(getResources().getDisplayMetrics().density*n);}
 void toast(String t){Toast.makeText(this,t,0).show();}
 public void onCreate(Bundle b){super.onCreate(b);getWindow().getDecorView().setSystemUiVisibility(8192);s=new Store(this);s.init();if(!s.p.contains("migrated")){if(s.get("k0w").equals("打开音乐"))put("k0w","");put("migrated","1");}id=getIntent().getStringExtra("id");if(getIntent().getBooleanExtra("missing",false))toast("无可用应用，请重新选择");}
 protected void onResume(){super.onResume();apps.clear();PackageManager pm=getPackageManager();
 List<ResolveInfo> rr=pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0);
 rr.sort(new ResolveInfo.DisplayNameComparator(pm));for(ResolveInfo r:rr)if(!getPackageName().equals(r.activityInfo.packageName))apps.put(r.activityInfo.packageName,r.loadLabel(pm).toString());draw();}
 String name(String p){return p.isEmpty()?"未选择":apps.getOrDefault(p,p+"（不可用）");}
 void put(String k,String v){s.p.edit().putString(k,v).apply();}
 void label(String t,int size){TextView v=new TextView(this);v.setText(t);v.setTextSize(size);v.setTextColor(size>19?0xff122d32:0xff42636a);v.setPadding(6,dp(14),0,dp(8));box.addView(v);}
 void row(String text,Runnable cb){Button v=new Button(this);v.setText(text);v.setAllCaps(false);v.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);v.setTextSize(16);v.setTextColor(0xff135d56);v.setPadding(dp(17),dp(13),dp(12),dp(13));GradientDrawable bg=new GradientDrawable();bg.setColor(Color.WHITE);bg.setCornerRadius(dp(16));v.setBackground(bg);v.setOnClickListener(x->cb.run());LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(6);box.addView(v,lp);}
 void toggle(String k,String t,boolean def){Switch v=new Switch(this);v.setText(t);v.setTextSize(16);v.setMinHeight(dp(48));v.setChecked(s.p.getBoolean(k,def));v.setOnCheckedChangeListener((x,a)->{s.p.edit().putBoolean(k,a).apply();Events.add(getNoBackupFilesDir(),"设置已更新");if(k.endsWith("sys"))s.aliases();});box.addView(v);}
 void draw(){s.aliases();
 ScrollView sv=new ScrollView(this);sv.setBackgroundColor(0xffeef5f4);box=new LinearLayout(this);box.setOrientation(1);box.setPadding(dp(18),dp(42),dp(18),dp(48));sv.addView(box);setContentView(sv);
 List<String> ids=s.list("ids");if(!ids.contains(id)){id=null;label("默认应用增强",27);label("类别启动  /  0.5.15 测试版",14);toggle("voice","小爱语音联动 · 需启用模块",false);
Button logs=new Button(this);logs.setText("日志管理");box.addView(logs);logs.setOnClickListener(clicked->{
   LinearLayout pane=new LinearLayout(this);pane.setOrientation(1);
   EditText filter=new EditText(this);filter.setHint("关键词、日期或级别");pane.addView(filter);
   CheckBox dbg=new CheckBox(this);dbg.setText("详细事件编号（本次运行）");dbg.setChecked(Events.debug);dbg.setOnCheckedChangeListener((b1,on)->Events.debug=on);pane.addView(dbg);
   TextView body=new TextView(this);body.setTextIsSelectable(true);
   ScrollView scroll=new ScrollView(this);scroll.addView(body);pane.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
   AlertDialog dlg=new AlertDialog.Builder(this).setView(pane).setTitle("日志").setPositiveButton("关闭",null).setNegativeButton("清空",null).setNeutralButton("导出",null).show();
   dlg.getWindow().setLayout(-1,(int)(getResources().getDisplayMetrics().heightPixels*.8));
   dlg.getButton(-2).setOnClickListener(item->new AlertDialog.Builder(this).setMessage("清空本机事件？").setPositiveButton("确定",(dialog,which)->Events.queue.execute(()->Events.clear(getNoBackupFilesDir()))).setNegativeButton("取消",null).show());
   dlg.getButton(-3).setOnClickListener(item->startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,body.getText().toString()),"导出已筛选日志")));
   h.post(new Runnable(){public void run(){
    if(!dlg.isShowing())return;
    String q=filter.getText().toString();
    Events.queue.execute(()->{
     StringBuilder rows=new StringBuilder();
     for(String line:Events.read(getNoBackupFilesDir(),java.time.Instant.now()).split("\n"))if(line.contains(q))rows.append(line).append('\n');
     long size=Events.file(getNoBackupFilesDir()).length();
     runOnUiThread(()->{if(dlg.isShowing()){dlg.setTitle("日志 "+size+" B");if(!body.getText().toString().equals(rows.toString()))body.setText(rows.toString());}});
    });h.postDelayed(this,2000);
   }});
  }); row("＋  新建类别",()->edit(true));
 for(String k:ids)row(s.get(k+"i")+"   "+s.get(k+"n")+"     ·     "+name(s.get(k+"p")),()->{id=k;draw();});
 for(int i=0;i<12;i++){final int j=i;String k="k"+j;if(!ids.contains(k))row("恢复模板 · "+Rules.names[j],()->{s.reset(k,j);ids.add(k);s.set("ids",ids);draw();});}
 return;}
 row("‹  全部类别",()->{id=null;draw();});label(s.get(id+"i")+"  "+s.get(id+"n"),26);
 row("启动  ·  "+name(s.get(id+"p")),()->{if(!Store.open(this,s.intents(id)))toast("没有可用的首选或备用应用");});
 row("编辑名称、图标和触发词",()->edit(false));row("添加到桌面",this::pin);
 label("候选应用 · 点击设置首选或备用",15);List<String> backups=s.list(id+"b");
 for(String p:s.list(id+"a"))row((p.equals(s.get(id+"p"))?"首选    ":backups.contains(p)?"备用 "+(backups.indexOf(p)+1)+"    ":"候选    ")+name(p),()->manage(p));
Button logs=new Button(this);logs.setText("日志管理");box.addView(logs);logs.setOnClickListener(clicked->{
   LinearLayout pane=new LinearLayout(this);pane.setOrientation(1);
   EditText filter=new EditText(this);filter.setHint("关键词、日期或级别");pane.addView(filter);
   CheckBox dbg=new CheckBox(this);dbg.setText("详细事件编号（本次运行）");dbg.setChecked(Events.debug);dbg.setOnCheckedChangeListener((b1,on)->Events.debug=on);pane.addView(dbg);
   TextView body=new TextView(this);body.setTextIsSelectable(true);
   ScrollView scroll=new ScrollView(this);scroll.addView(body);pane.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
   AlertDialog dlg=new AlertDialog.Builder(this).setView(pane).setTitle("日志").setPositiveButton("关闭",null).setNegativeButton("清空",null).setNeutralButton("导出",null).show();
   dlg.getWindow().setLayout(-1,(int)(getResources().getDisplayMetrics().heightPixels*.8));
   dlg.getButton(-2).setOnClickListener(item->new AlertDialog.Builder(this).setMessage("清空本机事件？").setPositiveButton("确定",(dialog,which)->Events.queue.execute(()->Events.clear(getNoBackupFilesDir()))).setNegativeButton("取消",null).show());
   dlg.getButton(-3).setOnClickListener(item->startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,body.getText().toString()),"导出已筛选日志")));
   h.post(new Runnable(){public void run(){
    if(!dlg.isShowing())return;
    String q=filter.getText().toString();
    Events.queue.execute(()->{
     StringBuilder rows=new StringBuilder();
     for(String line:Events.read(getNoBackupFilesDir(),java.time.Instant.now()).split("\n"))if(line.contains(q))rows.append(line).append('\n');
     long size=Events.file(getNoBackupFilesDir()).length();
     runOnUiThread(()->{if(dlg.isShowing()){dlg.setTitle("日志 "+size+" B");if(!body.getText().toString().equals(rows.toString()))body.setText(rows.toString());}});
    });h.postDelayed(this,2000);
   }});
  }); row("＋  添加应用",this::pick);if(id.equals("k0")||id.equals("k3"))toggle(id+"sys","接收系统标准启动请求",true);toggle(id+"v","启用此类别语音规则",true);label("整句触发词  "+(s.get(id+"w").isEmpty()?"未设置":s.get(id+"w")),14);
 if(id.equals("k0")){toggle("lockMedia","锁屏时允许控制音乐会话",true);label("播放音乐、继续播放、暂停、上一首和下一首仅控制所选应用。锁屏时不打开界面。首选播放器支持时，可在无会话时后台恢复播放。",14);label("音乐预设 · 自定义词优先",16);label("普通听歌包含打开音乐、我要听歌、播放音乐等。",14);for(int i=0;i<5;i++)toggle("rule"+i,Rules.labels[i],i==0||i==4);}
 row("删除此类别",()->new AlertDialog.Builder(this).setMessage("删除类别与关联规则？已安装应用不受影响。").setPositiveButton("删除",(d,w)->{ids.remove(id);s.set("ids",ids);if(id.equals("k0"))for(int i=0;i<5;i++)s.p.edit().remove("rule"+i).apply();for(String k:new String[]{"n","i","a","b","p","w","v","sys"})s.p.edit().remove(id+k).apply();id=null;draw();}).setNegativeButton("取消",null).show());}
 void manage(String p){new AlertDialog.Builder(this).setTitle(name(p)).setItems(new String[]{"设为首选","加入备用末尾","备用上移","备用下移","仅保留为候选","从类别移除"},(d,i)->{
 List<String>b=s.list(id+"b"),a=s.list(id+"a");int pos=b.indexOf(p);
 if(i==2||i==3){int j=pos+(i==2?-1:1);if(pos>=0&&j>=0&&j<b.size())Collections.swap(b,pos,j);}
 else{b.remove(p);if(i==0)put(id+"p",p);else{if(p.equals(s.get(id+"p")))put(id+"p","");if(i==1)b.add(p);if(i==5)a.remove(p);}}
 s.set(id+"b",b);s.set(id+"a",a);draw();}).show();}
 void pick(){List<String>a=s.list(id+"a"),opts=new ArrayList<>(apps.keySet());opts.removeAll(a);String[] names=new String[opts.size()];boolean[]sel=new boolean[opts.size()];for(int i=0;i<names.length;i++)names[i]=name(opts.get(i))+"\n"+opts.get(i);
 new AlertDialog.Builder(this).setTitle("选择应用").setMultiChoiceItems(names,sel,(d,i,v)->sel[i]=v).setPositiveButton("添加",(d,w)->{for(int i=0;i<sel.length;i++)if(sel[i])a.add(opts.get(i));if(!a.isEmpty()&&s.get(id+"p").isEmpty())put(id+"p",a.get(0));s.set(id+"a",a);draw();}).setNegativeButton("取消",null).show();}
 void edit(boolean fresh){String k=fresh?UUID.randomUUID().toString():id;LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(dp(20),0,dp(20),0);
 EditText[] fields=new EditText[3];String[]keys={"n","i","w"},tips={"类别名称","图标（表情）","触发词，多个用逗号分隔"};
 for(int i=0;i<3;i++){EditText v=fields[i]=new EditText(this);v.setHint(tips[i]);v.setText(s.get(k+keys[i]));l.addView(v);}
 AlertDialog dialog=new AlertDialog.Builder(this).setTitle("编辑类别").setView(l).setPositiveButton("保存",null).setNegativeButton("取消",null).show();
 dialog.getButton(-1).setOnClickListener(x->{List<String> ids=s.list("ids");if(fields[0].getText().toString().trim().isEmpty()){toast("请填写名称");return;}
 Set<String>seen=new HashSet<>();for(String other:ids)if(!other.equals(k))for(String t:s.get(other+"w").split("[,，\\n]"))seen.add(Rules.clean(t));
 for(String t:fields[2].getText().toString().split("[,，\\n]"))if(!Rules.clean(t).isEmpty()&&!seen.add(Rules.clean(t))){toast("重复触发词 "+t);return;}
 for(int i=0;i<3;i++)put(k+keys[i],fields[i].getText().toString().trim());if(fresh){ids.add(k);s.set("ids",ids);}id=k;dialog.dismiss();draw();});}
 void pin(){ShortcutManager m=getSystemService(ShortcutManager.class);if(!m.isRequestPinShortcutSupported()){toast("桌面不支持固定快捷方式");return;}
 Bitmap b=Bitmap.createBitmap(144,144,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(b);c.drawColor(0xff135d56);Paint p=new Paint(1);p.setTextAlign(Paint.Align.CENTER);p.setColor(Color.WHITE);p.setTextSize(76);c.drawText(s.get(id+"i").isEmpty()?"D":s.get(id+"i"),72,97,p);
 m.requestPinShortcut(new ShortcutInfo.Builder(this,id).setShortLabel(s.get(id+"n")).setIcon(Icon.createWithBitmap(b)).setIntent(new Intent(this,Launch.class).setAction(Intent.ACTION_VIEW).putExtra("id",id)).build(),null);}
 public void onBackPressed(){if(id!=null){id=null;draw();}else super.onBackPressed();}
}










