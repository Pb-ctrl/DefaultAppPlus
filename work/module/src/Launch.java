package local.defaultplus;
import android.app.*;import android.os.*;import android.content.*;
public class Launch extends Activity{
 protected void onCreate(Bundle b){super.onCreate(b);String id=getIntent().getStringExtra("id");String cls=getIntent().getComponent().getClassName();
 if(cls.endsWith(".Music"))id="k0";else if(cls.endsWith(".Maps"))id="k3";
 if(getSystemService(KeyguardManager.class).isKeyguardLocked()){finish();return;}Store s=new Store(this);
 if(!Store.open(this,s.intents(id)))startActivity(new Intent(this,Main.class).putExtra("id",id).putExtra("missing",true));finish();}
}
