package app.lumaloop.companion;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.view.accessibility.AccessibilityEvent;
import java.util.Collections;
import java.util.Set;

public class BlockerService extends AccessibilityService {
    private long lastLaunch=0;
    @Override public void onAccessibilityEvent(AccessibilityEvent event){if(event==null||event.getPackageName()==null||event.getEventType()!=AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED)return;String opened=event.getPackageName().toString();if(opened.equals(getPackageName()))return;android.content.SharedPreferences p=getSharedPreferences(MainActivity.PREFS,MODE_PRIVATE);if(!p.getBoolean("active",false))return;if(System.currentTimeMillis()>p.getLong("expires_at",0)){p.edit().putBoolean("active",false).apply();return;}int done=MainActivity.todayKey().equals(p.getString("steps_day",""))?p.getInt("steps_done",0):0;if(done>=MainActivity.REQUIRED_STEPS){p.edit().putBoolean("active",false).apply();return;}Set<String> blocked=p.getStringSet("blocked_apps",Collections.emptySet());if(!blocked.contains(opened)||System.currentTimeMillis()-lastLaunch<1300)return;lastLaunch=System.currentTimeMillis();Intent lock=new Intent(this,PausedActivity.class);lock.putExtra("blocked_package",opened);lock.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);startActivity(lock);}
    @Override public void onInterrupt(){}
}
