package app.lumaloop.companion;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class PausedActivity extends Activity {
 @Override public void onCreate(Bundle b){super.onCreate(b);LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(28,48,28,28);root.setGravity(android.view.Gravity.CENTER_VERTICAL);root.setBackgroundColor(0xffe8eef8);TextView mark=new TextView(this);mark.setText("◌");mark.setTextSize(54);mark.setTextColor(0xff7869e8);root.addView(mark);TextView title=new TextView(this);title.setText("A little pause");title.setTextSize(28);title.setTextColor(0xff182032);title.setPadding(0,12,0,8);root.addView(title);TextView copy=new TextView(this);copy.setText("This app is paused while you work through your LumaLoop steps. Complete any three today in the LumaLoop companion to unlock your selected apps.");copy.setTextSize(16);copy.setTextColor(0xff596579);root.addView(copy);Button go=new Button(this);go.setText("Go to LumaLoop");go.setOnClickListener(v->startActivity(new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)));root.addView(go);Button stop=new Button(this);stop.setText("Turn blocking off for now");stop.setOnClickListener(v->{getSharedPreferences(MainActivity.PREFS,MODE_PRIVATE).edit().putBoolean("active",false).apply();startActivity(new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));finish();});root.addView(stop);setContentView(root);}
}
