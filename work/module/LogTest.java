package local.defaultplus;
import java.io.*;
import java.time.*;
class LogTest{
 public static void main(String[] args)throws Exception{
  if(!Events.safe("cold.12345678.phonespk.3").contains("扬声器")||
     !Events.safe("cold.12345678.nosession.4").contains("跳过"))throw new AssertionError();
  for(String action:new String[]{Rules.BAND,Rules.RESUME})
   for(String q:new String[]{"播放音乐","继续播放","请帮我播放手机上的音乐。","恢复播放手机歌曲","放手机音乐"})
    if(!"play".equals(Rules.command(Rules.bandQuery(action,q))))throw new AssertionError(q);
  if(!Rules.bandQuery(Rules.RESUME,"暂停").isEmpty()||!Rules.bandQuery("other","播放音乐").isEmpty()||
     !Rules.bandQuery(Rules.RESUME,"不要播放音乐").isEmpty()||!"暂停".equals(Rules.bandQuery(Rules.BAND,"暂停")))throw new AssertionError();
  java.util.List<String> order=java.util.Arrays.asList("first","second","third");
  java.util.Set<String> all=new java.util.HashSet<>(order),sessions=new java.util.HashSet<>(java.util.Arrays.asList("second","third","other"));
  if(!"first".equals(Rules.choose(order,all,sessions,p->true))||
     !"second".equals(Rules.choose(order,all,sessions,p->false))||
     !"third".equals(Rules.choose(order,java.util.Collections.singleton("third"),sessions,p->false))||
     !Rules.choose(order,all,java.util.Collections.singleton("other"),p->false).isEmpty())throw new AssertionError();
  if(!Events.safe("cold.12345678.protocolr.0").contains("恢复播放协议")||
     !Events.safe("cold.12345678.primarynew.0").contains("后台恢复")||
     !Events.safe("cold.12345678.backup.0").contains("备用"))throw new AssertionError();
  for(String s:new String[]{"不要播放音乐","播放音乐，算了","别打开音乐","取消","",null})
   if(Rules.PhoneTurns.safeSentence(s))throw new AssertionError();
  for(String s:new String[]{"打开音乐","继续播放","暂停播放","下一首","上一首"})
   if(!Rules.PhoneTurns.safeSentence(s)||!Rules.PhoneTurns.earlyPreset(Rules.preset(s)))throw new AssertionError();
  if(Rules.PhoneTurns.earlyPreset(Rules.preset("播放一首歌"))||
    !Events.safe("cold.12345678.fast.5").contains("已提交")||
    !Events.safe("cold.12345678.unsafe.2").contains("跳过")||
    !Events.safe("cold.12345678.asrfail.0").contains("失败"))throw new AssertionError();
  if(!Events.safe("cold.abcdef01.heard.0").contains("识别回调")||
     !Events.safe("cold.abcdef01.nlpafter.25").contains("已接管")||
     !Events.safe("cold.abcdef01.nlpfirst.8").contains("尚未接管"))throw new AssertionError();
  Rules.PhoneTurns turns=new Rules.PhoneTurns();
  if(!Rules.PhoneTurns.output("SpeechSynthesizer.Speak")||!Rules.PhoneTurns.output("Launcher.LaunchApp")||
    Rules.PhoneTurns.output("Template.Query")||Rules.PhoneTurns.output("Dialog.Finish")||
    Rules.PhoneTurns.output("SpeechRecognizer.RecognizeResult"))throw new AssertionError();
  if(!Rules.PhoneTurns.eligible("a","a","播放",200)||Rules.PhoneTurns.eligible("b","a","播放",200)||
    Rules.PhoneTurns.eligible("a","a","播放",8001)||Rules.PhoneTurns.eligible("a","a",null,0))throw new AssertionError();
  turns.accept("a",100);turns.accept("b",200);
  if(!turns.owns("a",250)||!turns.owns("b",250)||turns.owns("c",250)||turns.owns("a",8100))throw new AssertionError();
  if(!Events.safe("cold.abcdef01.taken.4").contains("已接管")||
    !Events.safe("cold.abcdef01.pass.5").contains("未提交")||
    !Events.safe("cold.abcdef01.flowerror.6").contains("解析失败"))throw new AssertionError();
  if(!Rules.stopClip("帮我暂停音乐")||!Rules.stopClip("停止播放")||Rules.stopClip("播放音乐")||Rules.stopClip(null))throw new AssertionError();
  for(int n=0;n<8;n++)if(Rules.resumeClip((n&1)>0,(n&2)>0,(n&4)>0)!=(n==7))throw new AssertionError();
  for(String code:new String[]{"holding","paused","idle","resuming","noresume"})if(Events.safe("cold.abc12345."+code+".100").contains("隐藏"))throw new AssertionError();
  if(Rules.clipReady(300,300,true)||Rules.clipReady(1300,100,true)||Rules.clipReady(5000,4000,false)||!Rules.clipReady(1200,600,true))throw new AssertionError();
  for(String code:new String[]{"route","btready","noroute"})if(Events.safe("cold.abc12345."+code+".100").contains("隐藏"))throw new AssertionError();
  if(Rules.supportsRoute(true,7)||!Rules.supportsRoute(true,8)||!Rules.supportsRoute(false,7)||!Events.safe("cold.12345678.headset.2").contains("耳机播放"))throw new AssertionError();
  if(!Events.safe("cold.12345678.explicit.0").contains("手环明确播放")||Rules.cold("pause",java.util.Arrays.asList("com.hoilai.mm.music.autotest"))||Rules.cold("play",java.util.Arrays.asList("other")))throw new AssertionError();
  if(!Rules.canWake(false,false,false)||Rules.canWake(true,false,false)||Rules.canWake(false,true,false)||Rules.canWake(false,false,true)||!Events.safe("cold.12345678.key.3200").contains("播放键"))throw new AssertionError();
  for(String s:new String[]{"播放手机音乐","播放音乐","用手机播放音乐","帮我播放手机上的音乐","继续播放"})
   if(!Rules.command(Rules.band(s)).equals("play"))throw new AssertionError();
  for(String s:new String[]{"不要播放音乐","天气","播放视频","播放周杰伦的歌","token=secret",null})
   if(!Rules.band(s).isEmpty())throw new AssertionError();
  if(!Rules.command(Rules.band("暂停手机音乐")).equals("pause")||!Rules.band("下一首").equals("下一首")||!Rules.band("上一首").equals("上一首"))throw new AssertionError();
  if(!Events.safe("cold.12345678.ready.7").contains("已加载")||!Events.safe("cold.12345678.locked.2").contains("锁屏限制")||!Events.safe("cold.12345678.exception.1").contains("异常")||Events.safe("cold.12345678.secret.1").contains("secret"))throw new AssertionError();
  if(!Rules.response("ok").contains("正在播放")||!Rules.response("timeout").contains("未重试")||!Rules.response("failed").contains("失败"))throw new AssertionError();
  if(!"buffer".equals(Rules.playback(false,false,true,false))||
     !"send".equals(Rules.playback(false,false,false,false))||
     !"wait".equals(Rules.playback(true,false,false,false))||
     !"already".equals(Rules.playback(false,true,false,false))||
     !"ok".equals(Rules.playback(true,true,false,false))||
     !"error".equals(Rules.playback(true,false,false,true)))throw new AssertionError();
  File d=new File(args[0]);Instant t=Instant.now();
  if(!Rules.cold(Rules.command("播放音乐"),java.util.Arrays.asList("com.hoilai.mm.music.autotest"))||
     Rules.cold("pause",java.util.Arrays.asList("com.hoilai.mm.music.autotest"))||
     Rules.cold("play",java.util.Arrays.asList("other")))throw new AssertionError();
  for(String pair:new String[]{"restore:INFO 等待播放器恢复队列","ok:INFO 播放器确认播放","busy:WARN 通话中跳过","timeout:ERROR 超时未确认播放","denied:ERROR 服务权限异常"}){
   String[] a=pair.split(":");
   Events.save(d,"cold.a1234567."+a[0]+".430",t,1024);
   if(!Events.read(d,t).contains(a[1]))throw new AssertionError();
  }
  if(Events.safe("cold.a1234567.secret.1").contains("secret"))throw new AssertionError();
  Events.clear(d);
  Events.save(d,"日志测试成功",t,500);
  Events.save(d,"跳过测试",t,500);
  Events.save(d,"日志测试失败",t,500);
  Events.save(d,"token=secret",t,500);
  String s=Events.read(d,t);
  if(!s.contains("INFO 日志测试成功")||!s.contains("WARN 跳过")||!s.contains("ERROR 日志测试失败")||s.contains("secret")||!s.contains("隐藏"))throw new AssertionError(s);
  if(!Events.read(d,t.plusSeconds(604801)).isEmpty())throw new AssertionError();
  Events.save(d,"启动请求",t,110);
  if(Events.file(d).length()>110||!Events.read(d,t).contains("启动请求"))throw new AssertionError();
  Events.save(Events.file(d),"停止请求",t,110);
  Events.clear(d);if(!Events.read(d,t).isEmpty())throw new AssertionError();
  System.out.println("Android log tests PASS");
 }
}




