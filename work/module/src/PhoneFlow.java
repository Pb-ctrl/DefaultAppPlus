package local.defaultplus;

import android.os.SystemClock;
import de.robv.android.xposed.*;
import java.util.UUID;

/** Only consume output instructions. Recognition and dialog lifecycle stay native. */
final class PhoneFlow {
 static void record(String trace,String code,long start){
  Hook.event("cold."+trace+"."+code+"."+Math.min(99999,SystemClock.elapsedRealtime()-start));
 }
 static void installFinal(ClassLoader loader){
  XposedHelpers.findAndHookMethod("p31.p1$a",loader,"onResults","t51.b",new XC_MethodHook(10000){
   protected void beforeHookedMethod(MethodHookParam p){
    Object result=p.args[0];
    if(result==null||Hook.app==null)return;
    long start=SystemClock.elapsedRealtime();
    try{
     Hook.sentence((String)XposedHelpers.callMethod(result,"getRequestId"),
       (String)XposedHelpers.callMethod(result,"getQuery"),
       Boolean.TRUE.equals(XposedHelpers.callMethod(result,"getIsOnlineTimeOut")));
    }catch(RuntimeException|LinkageError e){
     record(UUID.randomUUID().toString().substring(0,8),"flowerror",start);
     Hook.log("PhoneFlow.final "+e.getClass().getSimpleName());
    }
   }
  });
 }
 static void install(Class<?> engine){
  XposedBridge.hookAllMethods(engine,"onFlowableInstruction",new XC_MethodHook(10000){
   protected void beforeHookedMethod(MethodHookParam p){
    if(Hook.app==null||p.args.length!=3||p.args[1]==null||
       !(p.method instanceof java.lang.reflect.Method)||
       ((java.lang.reflect.Method)p.method).getReturnType()!=void.class)return;
    long start=SystemClock.elapsedRealtime();
    try{
     Object item=p.args[1];
     String name=(String)XposedHelpers.callMethod(item,"getFullName");
     if(!Rules.PhoneTurns.output(name))return;
     Object opt=XposedHelpers.callMethod(item,"getDialogId");
     if(!Boolean.TRUE.equals(XposedHelpers.callMethod(opt,"isPresent")))return;
     String id=(String)XposedHelpers.callMethod(opt,"get");
     if(Hook.early(id))p.setResult(null);
    }catch(RuntimeException|LinkageError e){
     record(UUID.randomUUID().toString().substring(0,8),"flowerror",start);
     Hook.log("PhoneFlow: "+e.getClass().getSimpleName());
    }
   }
  });
 }
}
