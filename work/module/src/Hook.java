package local.defaultplus;
import android.media.session.MediaController;import android.media.session.MediaSessionManager;import android.media.AudioManager;import android.app.*;import android.os.*;import android.content.*;import android.net.*;import android.view.*;import android.widget.*;import java.util.*;
import de.robv.android.xposed.*;import de.robv.android.xposed.callbacks.XC_LoadPackage;
public class Hook implements IXposedHookLoadPackage{
 static final String VA="com.miui.voiceassist",MUSIC="com.xiaomi.voiceassistant.settings.MusicSettingActivity";
 static volatile Application app;
 static volatile boolean bandReady;
 static volatile boolean sentenceReady;
 static void event(String e){try{if(app!=null)call(app,"event",e,null);}catch(Exception ignored){}}
 static void log(String t){android.util.Log.i("DefaultPlus",t);}
 static void manage(Activity a,String id){try{a.startActivity(new Intent().setClassName("local.defaultplus","local.defaultplus.Main").putExtra("id",id));}catch(Exception e){log("entry failed");}}
 static Bundle call(Context c,String method,String id,Bundle x){return c.getContentResolver().call(Uri.parse("content://local.defaultplus.rules"),method,id,x);}
 static void picker(Activity a,String id){
 try{
 Bundle b=call(a,id==null?"categories":"choices",id,null);if(b==null){manage(a,id);return;}
 ArrayList<String>labels=b.getStringArrayList("labels"),keys=b.getStringArrayList("keys");
 labels.add("＋  管理应用和类别");
 new AlertDialog.Builder(a).setTitle(id==null?"默认应用增强":"选择启动应用").setItems(labels.toArray(new String[0]),(d,i)->{
 if(i==keys.size()){manage(a,id);return;}
 if(id==null){picker(a,keys.get(i));return;}
 try{Bundle x=new Bundle();x.putString("pkg",keys.get(i));if(call(a,"choose",id,x)!=null)Toast.makeText(a,"已更新模块首选应用",0).show();else manage(a,id);}catch(Exception e){manage(a,id);}
 }).setNegativeButton("关闭",null).show();
 }catch(Exception e){log("picker "+e.getClass().getSimpleName());manage(a,id);}}
 static void show(Activity a,boolean music){
 if(a==null||a.isFinishing())return;ViewGroup root=a.findViewById(android.R.id.content);if(root==null||root.findViewWithTag("dp.entry")!=null)return;
 Button v=new Button(a);v.setTag("dp.entry");v.setTextColor(0xffffffff);android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();bg.setColor(0xff135d56);bg.setCornerRadius(72);v.setBackground(bg);v.setPadding(40,12,40,12);v.setText(music?"自定义音乐源":"默认应用增强");v.setTextSize(13);v.setOnClickListener(x->picker(a,music?"k0":null));
 FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-2,-2,Gravity.BOTTOM|Gravity.END);lp.rightMargin=32;lp.bottomMargin=(int)(56*a.getResources().getDisplayMetrics().density);root.addView(v,lp);v.setOnLongClickListener(x->{root.removeView(v);return true;});}
 public void handleLoadPackage(XC_LoadPackage.LoadPackageParam l){
 String pkg=l.packageName;boolean voice=VA.equals(pkg);
 if(!voice&&!pkg.equals("com.android.settings")&&!pkg.equals("com.android.permissioncontroller"))return;
 try{
 XposedHelpers.findAndHookMethod(Activity.class,"onPostResume",new XC_MethodHook(){protected void afterHookedMethod(MethodHookParam p){
 Activity a=(Activity)p.thisObject;String n=a.getClass().getName();
 if(n.equals(MUSIC)||n.endsWith(".DefaultAppListActivity")||n.contains("DefaultAppSettings"))show(a,n.equals(MUSIC));}});
 if(pkg.equals("com.android.settings")){
 Class<?> f=XposedHelpers.findClass("com.android.settings.applications.defaultapps.MiuiDefaultAppSettings",l.classLoader);
 java.lang.reflect.Method m=f.getMethod("onResume");XposedBridge.hookMethod(m,new XC_MethodHook(){protected void afterHookedMethod(MethodHookParam p){if(f.isInstance(p.thisObject))show((Activity)XposedHelpers.callMethod(p.thisObject,"getActivity"),false);}});}
 if(!voice)return;
 XposedHelpers.findAndHookMethod(Application.class,"attach",Context.class,new XC_MethodHook(){protected void afterHookedMethod(MethodHookParam p){
 app=(Application)p.thisObject;
 if(VA.equals(l.processName))try{ClipMusic.install(app);}catch(RuntimeException e){event("failed");}
 if(VA.equals(l.processName))new Handler(Looper.getMainLooper()).post(()->{
 String trace=UUID.randomUUID().toString().substring(0,8);
 event("cold."+trace+(bandReady?".ready.0":".notready.0"));
 PhoneFlow.record(trace,sentenceReady?"asrready":"asrfail",SystemClock.elapsedRealtime());
 });
 }});
 Class<?> service=XposedHelpers.findClassIfExists("com.xiaomi.voiceassistant.VoiceService",l.classLoader);
 if(service!=null)XposedBridge.hookAllMethods(service,"onStartCommand",new XC_MethodHook(20000){
  protected void beforeHookedMethod(MethodHookParam p){
   if(p.args.length==0||!(p.args[0] instanceof Intent))return;
   Intent i=(Intent)p.args[0];
   if(i.getBooleanExtra("local.freeclip.input",false)&&i.getBooleanExtra("bluetooth_param",false))
    {clipKey=i.getStringExtra("clip.music");clipUntil=SystemClock.elapsedRealtime()+22000;}
   else if(!i.getBooleanExtra("clip.stop",false)&&!"com.xiaoai.ACTION_BLUETOOTH_START_VOICEASSIST".equals(i.getAction()))clipUntil=0;
  }
 });
 Class<?> g=XposedHelpers.findClass("p31.g",l.classLoader);
 try{PhoneFlow.installFinal(l.classLoader);sentenceReady=true;}
 catch(Throwable e){log("final hook unavailable "+e.getClass().getSimpleName());}
 XposedBridge.hookAllMethods(g,"onAsrResult",new XC_MethodHook(){protected void beforeHookedMethod(MethodHookParam p){
 if(p.args.length!=1||p.args[0]==null)return;Object o=p.args[0];String id=(String)XposedHelpers.callMethod(o,"getRequestId");String q=(String)XposedHelpers.callMethod(o,"getQuery");remember(id,q);}});
 XposedBridge.hookAllMethods(g,"onNlpResult",new XC_MethodHook(10000){protected void beforeHookedMethod(MethodHookParam p){
 if(p.args.length!=3||app==null)return;Object[] arr=(Object[])p.args[1];if(arr==null||arr.length==0)return;
 String id=null;for(Object o:arr){Object opt=XposedHelpers.callMethod(o,"getDialogId");if(!Boolean.TRUE.equals(XposedHelpers.callMethod(opt,"isPresent")))return;String d=(String)XposedHelpers.callMethod(opt,"get");if(id!=null&&!id.equals(d))return;id=d;}
 if(finalRoute(id)){event("routed");log("routed");p.setResult(null);}}});
 log("voice hooks loaded");
 try{PhoneFlow.install(g);}catch(Throwable e){log("phone flow unavailable "+e.getClass().getSimpleName());}
 try{installBand(l.classLoader);}catch(Throwable e){log("band hook unavailable "+e.getClass().getSimpleName());}
 }catch(Throwable e){log("unsupported "+e.getClass().getSimpleName());}}
 static volatile String clipKey;static volatile long clipUntil;static boolean clipRequest;
 static final Rules.PhoneTurns turns=new Rules.PhoneTurns();
 static String request,query,phoneTrace;static long time;
 static synchronized void sentence(String id,String q,boolean timeout){
  if(id==null||id.isEmpty()||id.equals(request)||turns.owns(id,SystemClock.elapsedRealtime()))return;
  remember(id,timeout?null:q);
  if(query==null){PhoneFlow.record(phoneTrace,"unsafe",time);return;}
  PhoneFlow.record(phoneTrace,"sentence",time);
  boolean sent=route(id,true);
  PhoneFlow.record(phoneTrace,sent?"fast":"defer",time);
 }
 static synchronized boolean finalRoute(String id){
  if(id!=null&&id.equals(request)&&phoneTrace!=null)
   PhoneFlow.record(phoneTrace,turns.owns(id,SystemClock.elapsedRealtime())?"nlpafter":"nlpfirst",time);
  return route(id);
 }
 static synchronized void remember(String id,String q){
 if(id!=null&&(turns.owns(id,SystemClock.elapsedRealtime())||
    (id.equals(request)&&SystemClock.elapsedRealtime()-time<8000)))return;
 if(!Rules.PhoneTurns.safeSentence(q))q=null;
 if(id!=null&&!id.equals(request)){clipRequest=SystemClock.elapsedRealtime()<clipUntil;clipUntil=0;}
 ClipMusic a=ClipMusic.current;
 if(clipRequest&&a!=null&&a.key.equals(clipKey)&&Rules.stopClip(q))a.claimed=true;
 request=id;query=q;time=SystemClock.elapsedRealtime();long stamp=time;
 phoneTrace=UUID.randomUUID().toString().substring(0,8);
 PhoneFlow.record(phoneTrace,"heard",time);
 new Handler(Looper.getMainLooper()).postDelayed(()->{synchronized(Hook.class){if(time==stamp){query=null;request=null;}}},8200);}
 static final java.util.concurrent.atomic.AtomicLong serial=new java.util.concurrent.atomic.AtomicLong();
 static void releaseVoice(){
 try{
 ClassLoader cl=app.getClassLoader();
 Object ui=XposedHelpers.callStaticMethod(XposedHelpers.findClass("com.xiaomi.voiceassistant.UiManager",cl),"getInstance",app);
 Object exit=XposedHelpers.getStaticObjectField(XposedHelpers.findClass("rl1.n$c",cl),"INSTRUCTION_EXIT_XIAOAI");
 XposedHelpers.callMethod(ui,"exitBoard",exit,true);
 }catch(Throwable e){event("uifailed");}
 try{
 Object ac=XposedHelpers.callStaticMethod(XposedHelpers.findClass("y41.a",app.getClassLoader()),"getInstance");
 XposedHelpers.callMethod(ac,"resetAudio",true);
 }catch(Throwable e){event("resetfailed");}
 event("released");
 }
 static void installBand(ClassLoader cl){
 XposedHelpers.findAndHookMethod("mu1.e",cl,"sendAction",Bundle.class,new XC_MethodHook(9000){
 protected void beforeHookedMethod(MethodHookParam p){
  Bundle in=(Bundle)p.args[0];
  if(app==null||in==null)return;
  String action=in.getString("action");
  if(!Rules.BAND.equals(action)&&!Rules.RESUME.equals(action))return;
  try{
   if(Binder.getCallingUid()!=app.getPackageManager().getPackageUid("com.mi.health",0))return;
   String q=Rules.bandQuery(action,in.getString("query"));
   if(q.isEmpty()||!(Boolean)XposedHelpers.callMethod(p.thisObject,"f","query")||
       app.checkSelfPermission("android.permission.RECORD_AUDIO")!=0)return;
   ResultReceiver reply=in.getParcelable("reply",ResultReceiver.class);
   if(reply==null)return;
   long deadline=in.getLong("deadline",0);
   long identity=Binder.clearCallingIdentity();
   try{
    Bundle b=call(app,"resolve",q,null);
    if(b==null||b.getString("media","").isEmpty()){event("unmatched");return;}
    Bundle ack=new Bundle();ack.putBoolean("accepted",true);p.setResult(ack);
    new Handler(Looper.getMainLooper()).post(()->{
     PhoneFlow.record(UUID.randomUUID().toString().substring(0,8),Rules.RESUME.equals(action)?"protocolr":"protocol",SystemClock.elapsedRealtime());
     bandDispatch(b,reply,deadline);
    });
   }finally{Binder.restoreCallingIdentity(identity);}
  }catch(Throwable e){log("band setup failed "+e.getClass().getSimpleName());}
 }});
 bandReady=true;log("band hook loaded");
 }
 static void bandDispatch(Bundle b,ResultReceiver reply,long deadline){
  long start=SystemClock.elapsedRealtime();
  String id=UUID.randomUUID().toString().substring(0,8);
  event("cold."+id+".band.0");
  String result="exception",msg="手机音乐控制异常，未重试";
  try{
   android.telecom.TelecomManager tm=app.getSystemService(android.telecom.TelecomManager.class);
   boolean locked=app.getSystemService(KeyguardManager.class).isKeyguardLocked();
   boolean busy=app.getSystemService(AudioManager.class).getMode()!=AudioManager.MODE_NORMAL||
     (tm!=null&&app.checkSelfPermission("android.permission.READ_PHONE_STATE")==0&&tm.isInCall());
   if(start>=deadline){result="stale";msg="请求已过期，未执行";}
   else if(busy){result="busy";msg="通话中，未执行";}
   else if(locked&&!b.getBoolean("lock")){result="locked";msg="手机未允许锁屏控制音乐";}
   else if(control(b,b.getString("media"),locked,reply))return;
   else{result="missing";msg="请先在手机播放器中选一首歌";}
  }catch(RuntimeException e){log("band dispatch failed "+e.getClass().getSimpleName());}
  event("cold."+id+"."+result+"."+Math.min(99999,SystemClock.elapsedRealtime()-start));
  respond(reply,msg);
 }
 static boolean speakerOnly(){
  boolean speaker=false;
  for(android.media.AudioDeviceInfo d:app.getSystemService(AudioManager.class).getDevices(AudioManager.GET_DEVICES_OUTPUTS)){
   switch(d.getType()){
    case android.media.AudioDeviceInfo.TYPE_BUILTIN_SPEAKER:speaker=true;break;
    case android.media.AudioDeviceInfo.TYPE_WIRED_HEADSET:
    case android.media.AudioDeviceInfo.TYPE_WIRED_HEADPHONES:
    case android.media.AudioDeviceInfo.TYPE_BLUETOOTH_SCO:
    case android.media.AudioDeviceInfo.TYPE_BLUETOOTH_A2DP:
    case android.media.AudioDeviceInfo.TYPE_USB_DEVICE:
    case android.media.AudioDeviceInfo.TYPE_USB_HEADSET:
    case android.media.AudioDeviceInfo.TYPE_BLE_HEADSET:
    case android.media.AudioDeviceInfo.TYPE_BLE_SPEAKER:
    case android.media.AudioDeviceInfo.TYPE_HEARING_AID:return false;
   }
  }
  return speaker;
 }
 static boolean supportsExplicit(boolean external){
  ComponentName receiver=new ComponentName(ColdPlay.PLAYER,"com.hoilai.mm.music.BandPlayReceiver");
  try{app.getPackageManager().getReceiverInfo(receiver,0);
   if(!Rules.supportsRoute(external,app.getPackageManager().getPackageInfo(ColdPlay.PLAYER,0).getLongVersionCode()))return false;
  }
  catch(android.content.pm.PackageManager.NameNotFoundException e){return false;}
  return true;
 }
 static boolean explicitPlay(ResultReceiver reply,boolean external,long ticket){
  ComponentName receiver=new ComponentName(ColdPlay.PLAYER,"com.hoilai.mm.music.BandPlayReceiver");
  ColdPlay cold=new ColdPlay(ticket);
  cold.reply=reply;
  cold.sent=true;
  Intent play=new Intent("local.defaultplus.BAND_PLAY").setComponent(receiver)
     .addFlags(Intent.FLAG_RECEIVER_FOREGROUND).putExtra("external",external).putExtra("issued",System.currentTimeMillis());
  app.sendBroadcast(play,null,BroadcastOptions.makeBasic().setShareIdentityEnabled(true).toBundle());
  cold.report(reply==null?(external?"phonebt":"phonespk"):(external?"headset":"explicit"));
  cold.handler.postDelayed(cold.timeout,8500);
  cold.handler.postDelayed(cold.observe,350);
  return true;
 }
 static void respond(ResultReceiver r,String msg){
  if(r==null)return;
  try{Bundle out=new Bundle();out.putString("answer",msg);r.send(0,out);}
  catch(RuntimeException e){event("failed");}
 }
 static boolean control(Bundle b,String cmd,boolean locked){return control(b,cmd,locked,null);}
 static boolean control(Bundle b,String cmd,boolean locked,ResultReceiver reply){
 boolean band=reply!=null;
 ClipMusic ctx=ClipMusic.current;
 final ClipMusic feedback=!band&&clipRequest&&ctx!=null&&ctx.key.equals(clipKey)?ctx:null;
 if(feedback!=null){feedback.claimed=true;feedback.send(2);}
 boolean fromClip=!band&&clipRequest;
 AudioManager am=app.getSystemService(AudioManager.class);
 if(!cmd.equals("pause")&&am.getMode()!=AudioManager.MODE_NORMAL){event("callbusy");return false;}
 List<MediaController> active=app.getSystemService(MediaSessionManager.class).getActiveSessions(null);
 PlayerTarget target=PlayerTarget.select(app,b,active,"play".equals(cmd),fromClip);
 String pkg=target.pkg;
 if(pkg.isEmpty()){event("missing");return false;}
 final boolean clip=fromClip&&ColdPlay.PLAYER.equals(pkg)&&"play".equals(cmd);
 MediaController m=target.controller;
 long begin=SystemClock.elapsedRealtime();
 PhoneFlow.record(UUID.randomUUID().toString().substring(0,8),
   !pkg.equals(b.getStringArrayList("packages").get(0))?"backup":m==null?"primarynew":"primary",begin);
 if("play".equals(cmd)&&!fromClip&&ColdPlay.PLAYER.equals(pkg)&&Build.VERSION.SDK_INT>=34){
   boolean external=!speakerOnly();
   if(supportsExplicit(external)){
    long ticket=serial.incrementAndGet();
    Handler h=new Handler(Looper.getMainLooper());
    return h.post(()->{
     if(ticket!=serial.get()){respond(reply,"已被新指令取代");return;}
     if(!band)releaseVoice();
     h.postDelayed(()->{
      if(ticket!=serial.get()){respond(reply,"已被新指令取代");return;}
      if(am.getMode()!=AudioManager.MODE_NORMAL){event("callbusy");respond(reply,"通话中，未执行");return;}
      try{
       if(explicitPlay(reply,external,ticket))return;
       event("missing");respond(reply,"播放器恢复入口不可用");
      }catch(RuntimeException ex){event("failed");respond(reply,"播放结果未知，未重试");}
     },band?0:300);
    });
   }
 }
 if(m!=null){
 MediaController.TransportControls tc=m.getTransportControls();
 Handler h=new Handler(Looper.getMainLooper());
 final boolean skip=cmd.equals("next")||cmd.equals("prev");
 final boolean pause=cmd.equals("pause");
 final boolean prePause=pause||(skip&&pkg.equals("com.hoilai.mm.music.autotest"));
 final long ticket=serial.incrementAndGet();
 // Cancel KA's interruption-resume timer before returning XiaoAI's focus.
 if(prePause){
   try{tc.pause();event(pause?"pause":"hold");}
   catch(RuntimeException failure){event("failed");return false;}
 }
 h.postDelayed(()->{
 if(ticket!=serial.get()){respond(reply,"已被新指令取代");return;}
 if(!band)releaseVoice();
 if(clip&&ColdPlay.PLAYER.equals(pkg)){
  ColdPlay c=new ColdPlay(ticket);c.feedback=feedback;c.clip=true;c.ready=true;c.controller=m;
  try{m.registerCallback(c.callback,h);c.report("route");h.postDelayed(c.timeout,8500);c.check(m.getPlaybackState());}
  catch(RuntimeException e){c.fail(e);}
  return;
 }
 if(pause){if(feedback!=null)feedback.verify(m,ticket,true,0);respond(reply,"已发送暂停指令");return;}
 h.postDelayed(()->{
 if(ticket!=serial.get()){respond(reply,"已被新指令取代");return;}
 try{
 if(am.getMode()!=AudioManager.MODE_NORMAL){event("callbusy");respond(reply,"通话中，已跳过");return;}
 switch(cmd){case "play":tc.play();break;case "next":tc.skipToNext();break;case "prev":tc.skipToPrevious();break;default:return;}
 if(feedback!=null)h.postDelayed(()->feedback.verify(m,ticket,false,0),450);
 event(cmd);respond(reply,skip?"已发送切歌指令":"已发送播放指令");
 }catch(Exception e){event("failed");respond(reply,"手机音乐控制失败");}
 },skip?220:300);},prePause?90:0);
 return true;}
 if("play".equals(cmd)&&(!locked||b.getBoolean("lock"))){
  long n=serial.incrementAndGet();
  Handler main=new Handler(Looper.getMainLooper());
  return main.post(()->{
   ColdPlay cold=new ColdPlay(n);cold.clip=clip;cold.feedback=feedback;
   cold.target=pkg;cold.service=target.service;cold.button=target.button;
   cold.reply=reply;
   if(n!=serial.get()){cold.finish("stale");return;}
   if(!band)releaseVoice();
   main.postDelayed(cold::start,300);
  });
 }
 serial.incrementAndGet();
 event("missing");return false;
 }
 static synchronized boolean early(String id){
 long now=SystemClock.elapsedRealtime();
 if(turns.owns(id,now))return true;
 if(!Rules.PhoneTurns.eligible(id,request,query,now-time))return false;
 String trace=phoneTrace;
 PhoneFlow.record(trace,"flow",time);
 boolean accepted=route(id);
 PhoneFlow.record(trace,accepted?"taken":"pass",time);
 return accepted;
 }
 static synchronized boolean route(String id){
 return route(id,false);}
 static boolean route(String id,boolean exact){
 if(id==null||id.isEmpty())return false;long now=SystemClock.elapsedRealtime();
 if(turns.owns(id,now))return true;
 if(!id.equals(request)||query==null||now-time>8000){event("mismatch");return false;}
 boolean locked=app.getSystemService(KeyguardManager.class).isKeyguardLocked();
 try{Bundle b=app.getContentResolver().call(Uri.parse("content://local.defaultplus.rules"),exact?"sentence":"resolve",query,null);
 if(exact&&b==null)return false;
 query=null;
 if(b==null){event("unmatched");return false;}
 String cmd=b.getString("media","");
 boolean sent=false;
 if(locked&&(cmd.isEmpty()||!b.getBoolean("lock"))){event("blocked");return false;}if(!cmd.isEmpty())sent=control(b,cmd,locked);
 if(!sent&&!locked&&cmd.isEmpty())sent=Store.open(app,b.getParcelableArrayList("targets",Intent.class));
 if(!sent&&!cmd.isEmpty()){
  serial.incrementAndGet();
  new Handler(Looper.getMainLooper()).post(()->{
   releaseVoice();
   Toast.makeText(app,"未能控制所选播放器，请检查通话状态和播放队列",Toast.LENGTH_SHORT).show();
  });
  turns.accept(id,now);PhoneFlow.record(phoneTrace,"nosession",time);return true;
 }
 if(sent){turns.accept(id,now);return true;}}
 catch(Exception e){event("failed");log("route failed "+e.getClass().getSimpleName());}return false;}
}



