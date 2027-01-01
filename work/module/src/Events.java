package local.defaultplus;
import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
final class Events {
 static final List<String> allowed=Arrays.asList("首选应用已修改","设置已更新","启动应用成功","启动应用失败","语音操作失败","跳过受限请求","语音路由成功","播放","暂停","切歌","语音事件","通话中跳过","跳过未匹配请求","日志测试成功","跳过测试","日志测试失败","启动请求","已停止","服务异常","暂停","提示失败","结束输入失败","小爱错误码","回答类型","小爱状态变化","唤醒状态变化");
 static final ExecutorService queue=new ThreadPoolExecutor(0,1,5,TimeUnit.SECONDS,new ArrayBlockingQueue<Runnable>(128),new ThreadPoolExecutor.DiscardPolicy());
 static final String session=UUID.randomUUID().toString().substring(0,8);
 static volatile boolean debug;
 static volatile String preview="";
 static String last="";
 static long time;
 static File file(File d){return new File(d,"events.log");}
 static void add(File d,String msg){queue.execute(()->save(d,msg,Instant.now(),262144));}
 static String safe(String msg){
  if(allowed.contains(msg))return msg;
  if(msg==null||!msg.matches("cold[.][0-9a-f]{8}[.][a-z]{2,10}[.][0-9]{1,5}"))return "未知事件，内容已隐藏";
  String[] a=msg.split("[.]");
  String desc;
  switch(a[2]){
   case "phonebt":desc="手机小爱请求耳机播放，等待确认";break;
   case "phonespk":desc="手机小爱明确请求扬声器播放，等待确认";break;
   case "nosession":desc="所选播放器不可控，跳过原生重复请求";break;
   case "protocol":desc="已接收手环标准协议";break;
   case "protocolr":desc="已接收手环恢复播放协议";break;
   case "primary":desc="命中首选播放器已有会话";break;
   case "primarynew":desc="首选无可用会话，使用后台恢复入口";break;
   case "backup":desc="首选无法处理，按顺序选择备用播放器";break;
   case "asrready":desc="手机整句识别入口已加载";break;
   case "asrfail":desc="整句入口加载失败，保留语义路径";break;
   case "sentence":desc="整句识别完成，检查精确规则";break;
   case "fast":desc="整句阶段已提交，接管后续原生响应";break;
   case "defer":desc="未提交精确动作，跳过提前接管";break;
   case "unsafe":desc="超时、空句或取消表达，跳过接管";break;
   case "heard":desc="手机识别回调到达";break;
   case "nlpafter":desc="完整语义回调到达，跳过已接管请求";break;
   case "nlpfirst":desc="完整语义回调到达，尚未接管";break;
   case "flow":desc="手机小爱收到首条原生输出，检查默认应用";break;
   case "taken":desc="默认应用已接管手机原生输出";break;
   case "pass":desc="未提交动作，跳过提前接管";break;
   case "flowerror":desc="手机流式指令解析失败，保留原生响应";break;
   case "holding":desc="唤醒时已发送临时暂停";break;
   case "paused":desc="播放器确认暂停";break;
   case "idle":desc="无正在播放的目标，跳过暂停";break;
   case "resuming":desc="对话结束，准备恢复原会话";break;
   case "noresume":desc="播放条件已变化，跳过恢复";break;
   case "route":desc="耳机点歌，等待蓝牙媒体输出";break;
   case "btready":desc="蓝牙媒体输出已稳定";break;
   case "noroute":desc="蓝牙输出未就绪，跳过播放";break;
   case "band":desc="手环音乐请求";break;
   case "locked":desc="锁屏限制，跳过手环请求";break;
   case "headset":desc="手环请求耳机播放，等待播放器确认";break;
   case "explicit":desc="手环明确播放，已提交手机扬声器请求";break;
   case "found":desc="连接等待中发现活跃会话";break;
   case "key":desc="连接未返回，已向首选播放器发送播放键";break;
   case "ready":desc="手环音乐入口已加载";break;
   case "notready":desc="手环音乐入口加载失败";break;
   case "missing":desc="无可用媒体会话，跳过手环请求";break;
   case "start":desc="无媒体会话，连接首选播放器";break;
   case "buffer":desc="播放器缓冲中，跳过重复播放";break;
   case "restore":desc="等待播放器恢复队列";break;
   case "sent":desc="已发送播放请求";break;
   case "ok":desc="播放器确认播放";break;
   case "already":desc="已播放，跳过重复指令";break;
   case "busy":desc="通话中跳过";break;
   case "stale":desc="新指令已到，跳过旧请求";break;
   case "timeout":desc="超时未确认播放";break;
   case "failed":desc="媒体服务连接失败";break;
   case "wrong":desc="目标不符，跳过播放";break;
   case "denied":desc="服务权限异常 SecurityException ColdPlay";break;
   case "exception":desc="播放异常 RuntimeException ColdPlay";break;
   case "lost":desc="媒体连接中断，播放未确认";break;
   case "error":desc="播放器返回错误";break;
   case "cleanup":desc="媒体连接释放失败";break;
   default:return "未知事件，内容已隐藏";
  }
  return desc+" cold."+a[2]+" id="+a[1]+" "+a[3]+"ms";
 }
 static synchronized void save(File d,String msg,Instant now,int limit){
  try{
   String s=safe(msg);
   if(!debug&&last.equals(s)&&now.toEpochMilli()-time>=0&&now.toEpochMilli()-time<60000)return;
   String level=s.matches(".*(异常|错误|失败|未知|未确认|无法|隐藏).*")?"ERROR":s.contains("跳过")?"WARN":"INFO";
   String row=now+" 0.5.15 default "+session+" "+level+" "+s+(debug?" event="+allowed.indexOf(s):"");
   String data=read(d,now);
   String next=row+"\n"+data;
   while(next.getBytes("UTF-8").length>limit && next.length()>1)next=next.substring(0,next.lastIndexOf('\n',next.length()-2)+1);
   File tmp=new File(d,"events.tmp");
   Files.write(tmp.toPath(),next.getBytes("UTF-8"));
   Files.move(tmp.toPath(),file(d).toPath(),StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
   last=s;time=now.toEpochMilli();preview=next.substring(0,Math.min(850,next.length()));
  }catch(Exception ignored){}
 }
 static synchronized String read(File d,Instant now){
  StringBuilder b=new StringBuilder();
  try(BufferedReader r=Files.newBufferedReader(file(d).toPath())){
   String line;while((line=r.readLine())!=null){
    if(Instant.parse(line.split(" ")[0]).isBefore(now.minusSeconds(604800)))break;
    b.append(line).append('\n');
   }
  }catch(Exception ignored){}
  return b.toString();
 }
 static synchronized void clear(File d){try{Files.write(file(d).toPath(),new byte[0]);preview=last="";}catch(Exception ignored){}}
}












