package app.lumaloop.companion;

import android.accessibilityservice.AccessibilityServiceInfo;
import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.view.accessibility.AccessibilityManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.content.SharedPreferences;
import java.util.List;
import java.util.Set;

public class MainActivity extends Activity {
    static final String PREFS = "lumaloop_focus";
    static final int REQUIRED_STEPS = 3;
    private SharedPreferences prefs;
    private EditText urlField;
    private TextView status;
    private WebView web;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(18,14,18,8); root.setBackgroundColor(0xffeef3fa);
        TextView title = new TextView(this); title.setText("LumaLoop Focus"); title.setTextSize(23); title.setTextColor(0xff20263a); title.setPadding(2,6,2,4); root.addView(title);
        TextView copy = new TextView(this); copy.setText("Choose apps to pause. Complete three of today’s steps in LumaLoop to release them. This companion checks app names on this phone only."); copy.setTextSize(13); copy.setTextColor(0xff596579); root.addView(copy);
        LinearLayout actions = new LinearLayout(this); actions.setOrientation(LinearLayout.HORIZONTAL);
        Button choose = new Button(this); choose.setText("Choose apps"); actions.addView(choose,new LinearLayout.LayoutParams(0,-2,1));
        Button enable = new Button(this); enable.setText("Accessibility setup"); actions.addView(enable,new LinearLayout.LayoutParams(0,-2,1)); root.addView(actions);
        LinearLayout actions2 = new LinearLayout(this); actions2.setOrientation(LinearLayout.HORIZONTAL);
        Button start = new Button(this); start.setText("Turn blocking on"); actions2.addView(start,new LinearLayout.LayoutParams(0,-2,1));
        Button stop = new Button(this); stop.setText("Turn it off"); actions2.addView(stop,new LinearLayout.LayoutParams(0,-2,1)); root.addView(actions2);
        status = new TextView(this); status.setTextSize(12); status.setTextColor(0xff596579); status.setPadding(2,4,2,6); root.addView(status);
        urlField = new EditText(this); urlField.setSingleLine(true); urlField.setTextSize(13); urlField.setHint("Your published HTTPS LumaLoop link"); urlField.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_URI); urlField.setText(prefs.getString("app_url","")); root.addView(urlField);
        Button open = new Button(this); open.setText("Save link and open LumaLoop"); root.addView(open);
        TextView notice = new TextView(this); notice.setText("Android asks you to enable Accessibility for the blocker. The service only checks which app is open; it does not read screen text, messages, or web pages. You can stop blocking here at any time."); notice.setTextSize(11); notice.setTextColor(0xff718096); notice.setPadding(2,2,2,7); root.addView(notice);
        web = new WebView(this); web.getSettings().setJavaScriptEnabled(true); web.getSettings().setDomStorageEnabled(true); web.getSettings().setAllowFileAccess(false); web.getSettings().setAllowContentAccess(false); web.addJavascriptInterface(new ProgressBridge(),"LumaLoopNative");
        web.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) { Uri target=request.getUrl(); Uri base=Uri.parse(prefs.getString("app_url","")); if("https".equalsIgnoreCase(target.getScheme()) && target.getHost()!=null && base.getHost()!=null && target.getHost().equalsIgnoreCase(base.getHost())) return false; Toast.makeText(MainActivity.this,"That link is outside your saved LumaLoop site.",Toast.LENGTH_SHORT).show(); return true; }
        });
        root.addView(web,new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root);
        choose.setOnClickListener(v->startActivity(new Intent(this,AppSelectActivity.class)));
        enable.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        start.setOnClickListener(v->startBlocking());
        stop.setOnClickListener(v->{prefs.edit().putBoolean("active",false).apply();Toast.makeText(this,"Blocking is off.",Toast.LENGTH_SHORT).show();refreshStatus();});
        open.setOnClickListener(v->openSite());
        refreshStatus();
        String saved=prefs.getString("app_url",""); if(!saved.isEmpty()) web.loadUrl(saved);
    }

    private void openSite(){String text=urlField.getText().toString().trim();Uri u=Uri.parse(text);if(!"https".equalsIgnoreCase(u.getScheme())||u.getHost()==null){Toast.makeText(this,"Enter the full HTTPS link to your published LumaLoop app.",Toast.LENGTH_LONG).show();return;}prefs.edit().putString("app_url",u.toString()).apply();web.loadUrl(u.toString());}
    private void startBlocking(){Set<String> apps=prefs.getStringSet("blocked_apps",java.util.Collections.emptySet());if(apps.isEmpty()){Toast.makeText(this,"Choose at least one app to pause first.",Toast.LENGTH_LONG).show();startActivity(new Intent(this,AppSelectActivity.class));return;}if(!serviceEnabled()){Toast.makeText(this,"Enable LumaLoop app blocker in Android Accessibility settings, then come back.",Toast.LENGTH_LONG).show();startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));return;}if(!todayKey().equals(prefs.getString("steps_day","")))prefs.edit().putInt("steps_done",0).putString("steps_day",todayKey()).apply();prefs.edit().putBoolean("active",true).putLong("expires_at",System.currentTimeMillis()+12L*60*60*1000).apply();Toast.makeText(this,"Blocking is on. Complete three daily steps to release your selected apps.",Toast.LENGTH_LONG).show();refreshStatus();}
    private boolean serviceEnabled(){AccessibilityManager am=(AccessibilityManager)getSystemService(Context.ACCESSIBILITY_SERVICE);if(am==null)return false;List<AccessibilityServiceInfo> list=am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK);String target=new ComponentName(this,BlockerService.class).flattenToString();for(AccessibilityServiceInfo i:list)if(i.getId()!=null&&i.getId().equalsIgnoreCase(target))return true;return false;}
    private void refreshStatus(){if(status==null)return;boolean active=prefs.getBoolean("active",false);Set<String> apps=prefs.getStringSet("blocked_apps",java.util.Collections.emptySet());int done=todayKey().equals(prefs.getString("steps_day",""))?prefs.getInt("steps_done",0):0;status.setText((active?"Blocking is ON":"Blocking is off")+" · "+apps.size()+" selected app(s) · "+done+"/"+REQUIRED_STEPS+" steps");}
    static String todayKey(){return new java.text.SimpleDateFormat("yyyy-MM-dd",java.util.Locale.US).format(new java.util.Date());}
    @Override protected void onResume(){super.onResume();if(prefs!=null)refreshStatus();}
    private class ProgressBridge {
        @JavascriptInterface public void setStepsCompleted(int count){int safe=Math.max(0,Math.min(100,count));prefs.edit().putInt("steps_done",safe).putString("steps_day",todayKey()).apply();if(safe>=REQUIRED_STEPS&&prefs.getBoolean("active",false)){prefs.edit().putBoolean("active",false).apply();runOnUiThread(()->Toast.makeText(MainActivity.this,"Three daily steps done — your selected apps are available again!",Toast.LENGTH_LONG).show());}runOnUiThread(()->refreshStatus());}
        @JavascriptInterface public void openAppPicker(){runOnUiThread(()->startActivity(new Intent(MainActivity.this,AppSelectActivity.class)));}
        @JavascriptInterface public void startBlocker(){runOnUiThread(()->startBlocking());}
        @JavascriptInterface public void stopBlocker(){runOnUiThread(()->{prefs.edit().putBoolean("active",false).apply();Toast.makeText(MainActivity.this,"Blocking is off.",Toast.LENGTH_SHORT).show();refreshStatus();});}
    }
}
