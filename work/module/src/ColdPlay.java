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
    if(!PLAYER.equals(m.getPackageName()))continue;
    controller=m;ready=true;report("found");
    controller.registerCallback(callback,handler);check(controller.getPlaybackState());return;
   }
   android.content.Intent key=new android.content.Intent(android.content.Intent.ACTION_MEDIA_BUTTON)
    .setComponent(new ComponentName(PLAYER,"com.ryanheise.audioservice.MediaButtonReceiver"))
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
    if(!PLAYER.equals(m.getPackageName()))continue;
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
   browser=new MediaBrowser(Hook.app,new ComponentName(PLAYER,"com.ryanheise.audioservice.AudioService"),this,null);
   handler.postDelayed(timeout,8000);
   handler.postDelayed(fallback,3200);
   browser.connect();
  }catch(RuntimeException e){fail(e);}
 }
 public void onConnected(){
  try{
   if(!valid()||controller!=null)return;
   controller=new MediaController(Hook.app,browser.getSessionToken());
   if(!PLAYER.equals(controller.getPackageName())){finish("wrong");return;}
   controller.registerCallback(callback,handler);
   check(controller.getPlaybackState());
  }catch(RuntimeException e){fail(e);}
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
  closed=true;handler.removeCallbacks(timeout);handler.removeCallbacks(prepared);report(code);
  handler.removeCallbacks(fallback);handler.removeCallbacks(observe);
  Hook.respond(reply,Rules.response(code));
  try{if(controller!=null)controller.unregisterCallback(callback);}catch(RuntimeException e){report("cleanup");}
  try{if(browser!=null)browser.disconnect();}catch(RuntimeException e){report("cleanup");}
 }
}


