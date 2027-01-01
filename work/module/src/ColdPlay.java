package local.defaultplus;

import android.content.ComponentName;
import android.media.AudioManager;
import android.media.browse.MediaBrowser;
import android.media.session.MediaController;
import android.media.session.PlaybackState;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import java.util.UUID;

final class ColdPlay extends MediaBrowser.ConnectionCallback {
 static final String PLAYER="com.hoilai.mm.music.autotest";
 final Handler handler=new Handler(Looper.getMainLooper());
 final long ticket, start=SystemClock.elapsedRealtime();
 final String id=UUID.randomUUID().toString().substring(0,8);
 MediaBrowser browser;
 String target=PLAYER;
 ComponentName service,button;
 MediaController controller;
 boolean closed,sent;
 android.os.ResultReceiver reply;
 final Runnable timeout=()->finish("timeout");
 final Runnable fallback=this::wakePlayer;
 final Runnable observe=this::observePlayer;
 void wakePlayer(){
  try{
   if(!valid()||!Rules.canWake(controller!=null,sent,buffered))return;
   for(MediaController m:Hook.app.getSystemService(android.media.session.MediaSessionManager.class).getActiveSessions(null)){
    if(!target.equals(m.getPackageName()))continue;
    controller=m;ready=true;report("found");
    controller.registerCallback(callback,handler);check(controller.getPlaybackState());return;
   }
   if(!routeReady(fallback))return;
   android.content.Intent key=new android.content.Intent(android.content.Intent.ACTION_MEDIA_BUTTON)
    .setComponent(button!=null?button:new ComponentName(PLAYER,"com.ryanheise.audioservice.MediaButtonReceiver"))
    .addFlags(android.content.Intent.FLAG_RECEIVER_FOREGROUND)
    .putExtra(android.content.Intent.EXTRA_KEY_EVENT,new android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN,android.view.KeyEvent.KEYCODE_MEDIA_PLAY));
   sent=true;
   Hook.app.sendBroadcast(key);report("key");
   handler.postDelayed(observe,500);
  }catch(RuntimeException e){fail(e);}
 }
 void observePlayer(){
  try{
   if(!valid()||controller!=null)return;
   for(MediaController m:Hook.app.getSystemService(android.media.session.MediaSessionManager.class).getActiveSessions(null)){
    if(!target.equals(m.getPackageName()))continue;
    controller=m;controller.registerCallback(callback,handler);check(controller.getPlaybackState());return;
   }
   handler.postDelayed(observe,750);
  }catch(RuntimeException e){fail(e);}
 }
 final MediaController.Callback callback=new MediaController.Callback(){
  public void onPlaybackStateChanged(PlaybackState state){check(state);}
  public void onSessionDestroyed(){finish("lost");}
 };
 ColdPlay(long ticket){this.ticket=ticket;}
 void report(String code){Hook.event("cold."+id+"."+code+"."+Math.min(99999,SystemClock.elapsedRealtime()-start));}
 boolean valid(){
  if(closed)return false;
  if(ticket!=Hook.serial.get()){finish("stale");return false;}
  if(Hook.app.getSystemService(AudioManager.class).getMode()!=AudioManager.MODE_NORMAL){finish("busy");return false;}
  return true;
 }
 void start(){
  report("start");
  try{
   if(!valid())return;
   handler.postDelayed(timeout,8000);
   if(button!=null){wakePlayer();return;}
   if(service==null&&!PLAYER.equals(target)){finish("wrong");return;}
   browser=new MediaBrowser(Hook.app,service!=null?service:new ComponentName(PLAYER,"com.ryanheise.audioservice.AudioService"),this,null);
   if(PLAYER.equals(target))handler.postDelayed(fallback,3200);
   browser.connect();
  }catch(RuntimeException e){fail(e);}
 }
 public void onConnected(){
  try{
   if(!valid()||controller!=null)return;
   controller=new MediaController(Hook.app,browser.getSessionToken());
   if(!target.equals(controller.getPackageName())){finish("wrong");return;}
   controller.registerCallback(callback,handler);
   check(controller.getPlaybackState());
  }catch(RuntimeException e){fail(e);}
 }
 boolean clip,resume;ClipMusic feedback;
 long stableSince=-1;
 boolean routeReady(Runnable again){
  if(!clip)return true;
  android.media.AudioAttributes media=new android.media.AudioAttributes.Builder().setUsage(android.media.AudioAttributes.USAGE_MEDIA).build();
  boolean bt=false;
  for(android.media.AudioDeviceInfo d:Hook.app.getSystemService(AudioManager.class).getAudioDevicesForAttributes(media)){
   int t=d.getType();
   if(t!=android.media.AudioDeviceInfo.TYPE_BLUETOOTH_A2DP&&t!=android.media.AudioDeviceInfo.TYPE_BLE_HEADSET){bt=false;break;}
   bt=true;
  }
  long now=SystemClock.elapsedRealtime();
  if(!bt)stableSince=-1;else if(stableSince<0)stableSince=now;
  if(Rules.clipReady(now-start,now-stableSince,bt)){report("btready");return true;}
  if(now-start>=5000){finish("noroute");return false;}
  handler.removeCallbacks(again);handler.postDelayed(again,150);return false;
 }
 boolean buffered,pending,ready;
 final Runnable prepared=()->{
  try{if(valid()){ready=true;check(controller.getPlaybackState());}}catch(RuntimeException e){fail(e);}
 };
 void check(PlaybackState s){
  try{
   if(!valid())return;
   int state=s==null?PlaybackState.STATE_NONE:s.getState();
   String action=Rules.playback(sent,state==PlaybackState.STATE_PLAYING,
     state==PlaybackState.STATE_BUFFERING||state==PlaybackState.STATE_CONNECTING,state==PlaybackState.STATE_ERROR);
   switch(action){
    case "send":
     if(!ready){
      if(!pending){pending=true;report("restore");handler.postDelayed(prepared,2600);}
      return;
     }
     if(!routeReady(prepared))return;
     if(resume&&(ClipMusic.current!=null||Hook.app.getSystemService(AudioManager.class).isMusicActive())){finish("noresume");return;}
     sent=true;
     controller.getTransportControls().play();
     report("sent");
     break;
    case "buffer":
     if(!buffered){buffered=true;report("buffer");}
     break;
    case "wait":break;
    default:finish(action);
   }
  }catch(RuntimeException e){fail(e);}
 }
 public void onConnectionFailed(){finish("failed");}
 public void onConnectionSuspended(){finish("lost");}
 void fail(RuntimeException e){finish(e instanceof SecurityException?"denied":"exception");}
 void finish(String code){
  if(closed)return;
  if(feedback!=null)feedback.send(code.equals("ok")||code.equals("already")?3:5);
  closed=true;handler.removeCallbacks(timeout);handler.removeCallbacks(prepared);report(code);
  handler.removeCallbacks(fallback);handler.removeCallbacks(observe);
  Hook.respond(reply,Rules.response(code));
  try{if(controller!=null)controller.unregisterCallback(callback);}catch(RuntimeException e){report("cleanup");}
  try{if(browser!=null)browser.disconnect();}catch(RuntimeException e){report("cleanup");}
 }
}


