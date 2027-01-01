package local.defaultplus;

import android.content.*;
import android.media.*;
import android.media.session.*;
import android.os.*;
import java.util.UUID;

// One signed FreeClip wake, never a global media-key toggle.
final class ClipMusic extends BroadcastReceiver {
 static final String ACTION="local.freeclip.assist.MUSIC";
 static final Handler main=new Handler(Looper.getMainLooper());
 static volatile ClipMusic current;
 String key;
 ResultReceiver sink;
 MediaController held;
 long generation, start;
 volatile boolean claimed,closed;
 String logId=UUID.randomUUID().toString().substring(0,8);
 static void install(Context c){
  c.registerReceiver(new ClipMusic(),new IntentFilter(ACTION),"local.freeclip.assist.permission.WAKE",main,Context.RECEIVER_EXPORTED);
 }
 void log(String code){Hook.event("cold."+logId+"."+code+"."+Math.min(99999,SystemClock.elapsedRealtime()-start));}
 void send(int code){
  if(current!=this||closed)return;
  try{sink.send(code,null);}catch(RuntimeException e){log("exception");}
 }
 public void onReceive(Context c,Intent i){
  try{receive(i);}catch(RuntimeException failure){Hook.event("failed");}
 }
 void receive(Intent i){
  String id=i.getStringExtra("clip.music");
  if(id==null)return;
  if(i.getBooleanExtra("end",false)){
   ClipMusic a=current;
   if(a!=null&&id.equals(a.key))a.end(i.getBooleanExtra("resume",false));
   return;
  }
  ResultReceiver r=i.getParcelableExtra("sink",ResultReceiver.class);
  if(r==null)return;
  ClipMusic a=new ClipMusic();
  a.key=id;a.sink=r;a.start=SystemClock.elapsedRealtime();a.generation=Hook.serial.get();
  current=a;
  main.postDelayed(()->{if(current==a){a.log("stale");current=null;}},90000);
  if(i.getBooleanExtra("active",false))a.hold();
 }
 static int state(MediaController m){
  PlaybackState p=m.getPlaybackState();return p==null?0:p.getState();
 }
 void hold(){
  try{
   for(MediaController m:Hook.app.getSystemService(MediaSessionManager.class).getActiveSessions(null)){
    if(!ColdPlay.PLAYER.equals(m.getPackageName())||state(m)!=PlaybackState.STATE_PLAYING)continue;
    m.getTransportControls().pause();held=m;log("holding");send(1);return;
   }
   log("idle");
  }catch(RuntimeException e){log("exception");send(7);}
 }
 void end(boolean allowed){
  closed=true;current=null;
  if(held==null||claimed)return;
  try{
   if(!Rules.resumeClip(allowed,generation==Hook.serial.get(),state(held)==PlaybackState.STATE_PAUSED)
     ||Hook.app.getSystemService(AudioManager.class).isMusicActive()){log("noresume");return;}
   ColdPlay c=new ColdPlay(generation);
   c.clip=true;c.ready=true;c.controller=held;c.resume=true;c.report("resuming");
   held.registerCallback(c.callback,main);main.postDelayed(c.timeout,7500);c.check(held.getPlaybackState());
  }catch(RuntimeException e){log("exception");}
 }
 void verify(MediaController m,long serial,boolean pause,int step){
  if(closed||current!=this||serial!=Hook.serial.get())return;
  try{
   int s=state(m);
   if(pause?(s==PlaybackState.STATE_PAUSED||s==PlaybackState.STATE_STOPPED):s==PlaybackState.STATE_PLAYING){
    log(pause?"paused":"ok");send(pause?4:3);
   }else if(step<15)main.postDelayed(()->verify(m,serial,pause,step+1),200);
   else{log("timeout");send(5);}
  }catch(RuntimeException e){log("exception");send(5);}
 }
}
