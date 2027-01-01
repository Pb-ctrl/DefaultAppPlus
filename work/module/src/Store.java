package local.defaultplus;
import android.content.*;
import android.os.*;
import android.content.pm.*;
import java.util.*;
class Store {
 Context c;SharedPreferences p;
 Store(Context c){this.c=c;p=c.getSharedPreferences("rules",0);}
 String get(String k){return p.getString(k,"");}
 List<String> list(String k){String v=get(k);return v.isEmpty()?new ArrayList<>():new ArrayList<>(Arrays.asList(v.split(",")));}
 void set(String k,List<String> a){p.edit().putString(k,String.join(",",a)).apply();}
 void reset(String id,int i){p.edit().putString(id+"n",Rules.names[i]).putString(id+"i",Rules.icons[i]).putString(id+"w",i==0?"":"打开"+Rules.names[i]).apply();}
 void init(){if(p.contains("ids"))return;List<String> ids=new ArrayList<>();for(int i=0;i<12;i++){String id="k"+i;ids.add(id);reset(id,i);}set("ids",ids);}
 void aliases(){
 for(String id:new String[]{"k0","k3"}){
 boolean active=p.getBoolean(id+"sys",true)&&list("ids").contains(id)&&(!get(id+"p").isEmpty()||!list(id+"b").isEmpty());
 ComponentName cn=new ComponentName(c,c.getPackageName()+(id.equals("k0")?".Music":".Maps"));
 PackageManager pm=c.getPackageManager();int want=active?1:2;
 if(pm.getComponentEnabledSetting(cn)!=want)pm.setComponentEnabledSetting(cn,want,PackageManager.DONT_KILL_APP);
 }}
 String match(String q){
 return match(q,false);}
 String match(String q,boolean exact){
 if(!p.getBoolean("voice",false))return "";
 String s=Rules.clean(q);if(s.isEmpty())return "";
 for(String id:list("ids"))if(p.getBoolean(id+"v",true))for(String w:get(id+"w").split("[,，\\n]"))if(s.equals(Rules.clean(w)))return id;
 int i=Rules.preset(s);
 if(exact&&!Rules.PhoneTurns.earlyPreset(i))return "";
 return i>=0&&p.getBoolean("k0v",true)&&p.getBoolean("rule"+i,i==0||i==4)?"k0":"";
 }
 ArrayList<Intent> intents(String id){
 ArrayList<Intent> a=new ArrayList<>();if(!list("ids").contains(id))return a;
 for(String pkg:Rules.order(get(id+"p"),list(id+"b")))try{
 PackageManager pm=c.getPackageManager();Intent t=pm.getLaunchIntentForPackage(pkg);
 if(t!=null&&!pm.isPackageSuspended(pkg)&&pm.resolveActivity(t,0)!=null)a.add(t.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
 }catch(Exception ignored){}return a;}
 static boolean open(Context c,ArrayList<Intent> a){
 if(a!=null)for(Intent i:a)try{c.startActivity(i);Events.add(c.getNoBackupFilesDir(),"启动应用成功");return true;}catch(ActivityNotFoundException e){}catch(SecurityException e){break;}Events.add(c.getNoBackupFilesDir(),"启动应用失败");return false;}
}

