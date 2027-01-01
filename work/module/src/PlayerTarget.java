package local.defaultplus;

import android.content.*;
import android.content.pm.*;
import android.media.session.MediaController;
import android.os.Bundle;
import java.util.*;

final class PlayerTarget {
 String pkg;
 ComponentName service,button;
 MediaController controller;

 static PlayerTarget select(Context context,Bundle b,List<MediaController> active,boolean play,boolean clip){
  PlayerTarget result=new PlayerTarget();
  List<String> order=b.getStringArrayList("packages");
  Set<String> available=new HashSet<>();
  List<Intent> targets=b.getParcelableArrayList("targets",Intent.class);
  if(targets!=null)for(Intent i:targets)available.add(i.getComponent()==null?i.getPackage():i.getComponent().getPackageName());
  Map<String,MediaController> sessions=new HashMap<>();
  for(MediaController c:active)sessions.putIfAbsent(c.getPackageName(),c);
  result.pkg=Rules.choose(order,available,sessions.keySet(),pkg->{
   if(!play)return false;
   if(ColdPlay.PLAYER.equals(pkg))return true;
   if(clip)return false;
   PackageManager pm=context.getPackageManager();
   try{
    for(ResolveInfo r:pm.queryIntentServices(new Intent("android.media.browse.MediaBrowserService").setPackage(pkg),0)){
     ServiceInfo s=r.serviceInfo;
     if(s!=null&&s.exported&&pkg.equals(s.packageName)&&(s.permission==null||context.checkSelfPermission(s.permission)==0)){
      result.service=new ComponentName(pkg,s.name);return true;
     }
    }
    for(ResolveInfo r:pm.queryBroadcastReceivers(new Intent(Intent.ACTION_MEDIA_BUTTON).setPackage(pkg),0)){
     ActivityInfo a=r.activityInfo;
     if(a!=null&&a.exported&&pkg.equals(a.packageName)&&(a.permission==null||context.checkSelfPermission(a.permission)==0)){
      result.button=new ComponentName(pkg,a.name);return true;
     }
    }
   }catch(RuntimeException e){Hook.event("failed");}
   return false;
  });
  result.controller=sessions.get(result.pkg);
  return result;
 }
}
