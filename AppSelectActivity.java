package app.lumaloop.companion;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AppSelectActivity extends Activity {
    @Override public void onCreate(Bundle b){super.onCreate(b);SharedPreferences p=getSharedPreferences(MainActivity.PREFS,MODE_PRIVATE);Set<String> stored=new HashSet<>(p.getStringSet("blocked_apps",Collections.emptySet()));LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(18,14,18,12);root.setBackgroundColor(0xffeef3fa);TextView title=new TextView(this);title.setText("Choose apps to pause");title.setTextSize(22);title.setTextColor(0xff20263a);root.addView(title);TextView help=new TextView(this);help.setText("Only apps you select are paused. Choose apps you personally want less access to during your routine.");help.setTextColor(0xff596579);help.setPadding(0,6,0,10);root.addView(help);ScrollView scroll=new ScrollView(this);LinearLayout list=new LinearLayout(this);list.setOrientation(LinearLayout.VERTICAL);Intent query=new Intent(Intent.ACTION_MAIN);query.addCategory(Intent.CATEGORY_LAUNCHER);List<ResolveInfo> resolved=getPackageManager().queryIntentActivities(query,0);ArrayList<ResolveInfo> sorted=new ArrayList<>(resolved);Collections.sort(sorted,(a,c)->String.valueOf(a.loadLabel(getPackageManager())).compareToIgnoreCase(String.valueOf(c.loadLabel(getPackageManager()))));Set<String> shown=new HashSet<>();for(ResolveInfo r:sorted){String pkg=r.activityInfo.packageName;if(pkg.equals(getPackageName())||!shown.add(pkg))continue;CheckBox box=new CheckBox(this);box.setText(r.loadLabel(getPackageManager()));box.setTextSize(14);box.setTag(pkg);box.setChecked(stored.contains(pkg));box.setPadding(2,8,2,8);box.setOnCheckedChangeListener((button,checked)->{Set<String> now=new HashSet<>(p.getStringSet("blocked_apps",Collections.emptySet()));if(checked)now.add(pkg);else now.remove(pkg);p.edit().putStringSet("blocked_apps",now).apply();});list.addView(box);}scroll.addView(list);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));Button accessibility=new Button(this);accessibility.setText("Open Accessibility settings");accessibility.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));root.addView(accessibility);Button done=new Button(this);done.setText("Done");done.setOnClickListener(v->finish());root.addView(done);setContentView(root);if(sorted.isEmpty())Toast.makeText(this,"No launchable apps were found.",Toast.LENGTH_LONG).show();}
}
