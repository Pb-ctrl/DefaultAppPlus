package local.defaultplus;
import java.util.*;
public class Rules {
 static final class PhoneTurns {
  static boolean safeSentence(String q){
   if(q==null||q.length()>120)return false;
   String s=clean(q);
   return !s.isEmpty()&&!s.matches(".*(不要|别|不想|取消|算了|不用|停止执行|撤销|还是不|先不|不用了|没说|不是|不要了).*");
  }
  static boolean earlyPreset(int i){return i==0||i==4;}
  private final LinkedHashMap<String,Long> taken=new LinkedHashMap<>();
  boolean owns(String id,long now){
   Long at=taken.get(id);
   return at!=null&&now>=at&&now-at<8000;
  }
  void accept(String id,long now){
   taken.entrySet().removeIf(e->now-e.getValue()>=8000);
   if(taken.size()>=16)taken.remove(taken.keySet().iterator().next());
   taken.put(id,now);
  }
  static boolean output(String name){
   return name!=null&&(name.startsWith("AudioPlayer.")||name.startsWith("PlaybackController.")||
    name.startsWith("Launcher.")||name.equals("SpeechSynthesizer.Speak")||
    (name.startsWith("Template.")&&!name.equals("Template.Query")));
  }
  static boolean eligible(String id,String request,String query,long age){
   return id!=null&&!id.isEmpty()&&id.equals(request)&&query!=null&&!query.trim().isEmpty()&&age>=0&&age<=8000;
  }
 }
 static boolean resumeClip(boolean allowed,boolean same,boolean paused){return allowed&&same&&paused;}
 static boolean stopClip(String q){return q!=null&&clean(q).matches(".*(暂停|停播|停止|别放|不想听|不要放|关掉音乐|关闭音乐|音乐停|停一下|别播|不要播).*");}
 static boolean clipReady(long elapsed,long stable,boolean bluetooth){
  return bluetooth&&elapsed>=950&&stable>=550;
 }
 static String[] names={"音乐","视频","浏览器","地图导航","文件管理","应用商店","相机","相册","小说阅读","下载工具","笔记","扫一扫"};
 static String[] icons={"🎵","🎬","🌐","🗺","📁","🛍","📷","🖼","📖","⬇","📝","▣"};
 static String[] labels={"普通听歌","指定歌曲","指定歌手","指定平台","播放控制"};
 static String clean(String s){return s.replaceAll("[\\s，。！？!?、]+","").toLowerCase(Locale.ROOT);}
 static boolean cold(String cmd,List<String> packages){
  return "play".equals(cmd)&&packages!=null&&!packages.isEmpty()&&"com.hoilai.mm.music.autotest".equals(packages.get(0));
 }
 // Only issue play once, including when a restored queue first reports buffering.
 static String playback(boolean sent,boolean playing,boolean buffering,boolean error){
  if(playing)return sent?"ok":"already";
  if(error&&sent)return "error";
  if(sent)return "wait";
  return buffering?"buffer":"send";
 }
 static boolean supportsRoute(boolean external,long build){return build>=(external?8:7);}
 static boolean canWake(boolean connected,boolean sent,boolean buffered){
  return !connected&&!sent&&!buffered;
 }
 static String response(String code){
  switch(code){
   case "ok":case "already":return "手机音乐正在播放";
   case "busy":return "通话中，已跳过";
   case "stale":return "已被新指令取代";
   case "timeout":case "lost":return "未确认播放，未重试";
   default:return "手机播放失败，请检查首选播放器和播放队列";
  }
 }
 static String band(String q){
  if(q==null||q.length()>120)return "";
  String s=clean(q).replaceAll("^[,.]+|[,.]+$","").replaceFirst("^(请)?(帮我)?(用手机|在手机上)?","")
   .replaceFirst("^(播放|继续播放|恢复播放|放)(手机(上的|的)?)?歌曲$","$1音乐")
   .replaceFirst("^放手机(上的|的)?音乐$","放音乐")
   .replaceFirst("^(播放|暂停|继续播放|恢复播放)手机(上的|的)?音乐$","$1音乐");
  if(s.equals("恢复播放音乐"))s="恢复播放";
  return command(s).isEmpty()?"":s;
 }
 static final String BAND="local.band.xiaoaitest.query7",RESUME=BAND+".resume";
 static String bandQuery(String action,String text){
  if(!BAND.equals(action)&&!RESUME.equals(action))return "";
  String q=band(text);
  return RESUME.equals(action)&&!"play".equals(command(q))?"":q;
 }
 static String choose(List<String> configured,Set<String> available,Set<String> sessions,
                      java.util.function.Predicate<String> canRestore){
  for(String pkg:configured)if(available.contains(pkg)&&(sessions.contains(pkg)||canRestore.test(pkg)))return pkg;
  return "";
 }
 static String command(String q){
 String s=clean(q);
 if(s.matches("播放音乐|我要听歌|我想听歌|随便放首歌|放首歌|听音乐|继续播放|恢复播放|继续播放音乐|继续音乐|播放|放音乐|播放歌曲|播放一下音乐"))return "play";
 if(s.matches("暂停|暂停音乐|暂停播放|暂停播放音乐|停止播放|停止音乐"))return "pause";
 if(s.matches("下一首|下一曲|切歌|播放下一首|换一首"))return "next";
 if(s.matches("上一首|上一曲|播放上一首"))return "prev";
 return "";
 }
 static int preset(String s){
 if(s.startsWith("不要")||s.startsWith("别")||s.contains("不想"))return -1;
 if(s.matches("打开音乐|播放音乐|我要听歌|我想听歌|随便放首歌|放首歌|听音乐|放音乐|播放歌曲|播放一下音乐"))return 0;
 if(!command(s).isEmpty())return 4;
 if(s.matches("(打开|用|使用)(网易云音乐|酷狗音乐|qq音乐|汽水音乐|ka音乐|洛雪音乐).*"))return 3;
 if(s.matches("(播放|我想听|我要听).+的歌(曲)?"))return 2;
 if(s.matches("(播放|我想听|我要听).+"))return 1;
 return -1;
 }
 static List<String> order(String first,List<String> backup){
 LinkedHashSet<String> all=new LinkedHashSet<>();all.add(first);all.addAll(backup);all.remove("");return new ArrayList<>(all);}
}


