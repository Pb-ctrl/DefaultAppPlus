package local.defaultplus;
import android.os.*;import android.content.*;import android.net.*;import android.database.*;
public class Bridge extends ContentProvider{
 public boolean onCreate(){return true;}
 public Bundle call(String method,String q,Bundle extras){
 String caller=getCallingPackage();
 boolean va="com.miui.voiceassist".equals(caller);
 if(!va&&!"com.android.settings".equals(caller)&&!"com.android.permissioncontroller".equals(caller))return null;
 if(va&&"event".equals(method)&&q!=null&&q.startsWith("cold.")){
  Events.add(getContext().getNoBackupFilesDir(),q);return null;
 }
 if(va&&"event".equals(method)&&q!=null&&q.matches("routed|play|pause|next|prev|missing|failed|blocked|unmatched|noid|mismatch|asr|nlp|hold|released|callbusy|uifailed|resetfailed")){Events.add(getContext().getNoBackupFilesDir(),q.endsWith("failed")||q.equals("missing")?"语音操作失败":q.equals("callbusy")?"通话中跳过":q.equals("blocked")?"跳过受限请求":q.equals("routed")?"语音路由成功":q.equals("play")?"播放":q.equals("pause")?"暂停":q.matches("next|prev")?"切歌":q.matches("mismatch|unmatched")?"跳过未匹配请求":"语音事件");Store z=new Store(getContext());z.p.edit().putLong("last_"+q,System.currentTimeMillis()).apply();return null;}if("categories".equals(method)||"choices".equals(method)||"choose".equals(method)){
 Store store=new Store(getContext());Bundle out=new Bundle();
 boolean cats="categories".equals(method);
 if(!cats&&(!store.list("ids").contains(q)||(va&&!"k0".equals(q))))return null;
 java.util.List<String> keys=cats?store.list("ids"):store.list(q+"a");
 if(va&&cats)return null;
 if("choose".equals(method)){
 String target=extras.getString("pkg","");if(!keys.contains(target))return null;
 java.util.List<String> bs=store.list(q+"b");bs.remove(target);
 store.p.edit().putString(q+"p",target).putString(q+"b",String.join(",",bs)).apply();store.aliases();Events.add(getContext().getNoBackupFilesDir(),"首选应用已修改");return out;}
 java.util.ArrayList<String> labels=new java.util.ArrayList<>();
 for(String key:keys){if(cats){labels.add(store.get(key+"i")+"  "+store.get(key+"n"));continue;}
 String name=key;try{android.content.pm.PackageManager pm=getContext().getPackageManager();name=pm.getApplicationLabel(pm.getApplicationInfo(key,0)).toString();}catch(Exception ignored){}
 labels.add((key.equals(store.get(q+"p"))?"✓  ":"")+name);}
 out.putStringArrayList("labels",labels);out.putStringArrayList("keys",new java.util.ArrayList<>(keys));return out;
 }
 boolean exact="sentence".equals(method);
 if(!va||(!exact&&!"resolve".equals(method))||q==null||q.length()>120)return null;
 Store s=new Store(getContext());String id=s.match(q,true);
 if(id.isEmpty()){
  String normalized=Rules.band(q);
  if(!normalized.isEmpty()&&s.match(normalized,true).equals("k0")){id="k0";q=normalized;}
  else if(!exact)id=s.match(q,false);
 }
 if(id.isEmpty())return null;
 Bundle b=new Bundle();
 if(id.equals("k0")){
 b.putString("media",Rules.command(Rules.band(q)));b.putBoolean("lock",s.p.getBoolean("lockMedia",true));
 b.putStringArrayList("packages",new java.util.ArrayList<>(Rules.order(s.get("k0p"),s.list("k0b"))));}
 b.putParcelableArrayList("targets",s.intents(id));return b;}
 public Cursor query(Uri u,String[]p,String s,String[]a,String o){return null;}
 public Uri insert(Uri u,ContentValues v){return null;}
 public int delete(Uri u,String s,String[]a){return 0;}
 public int update(Uri u,ContentValues v,String s,String[]a){return 0;}
 public String getType(Uri u){return null;}
}

