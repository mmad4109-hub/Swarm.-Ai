package com.swarm.ai;
import android.app.Activity;
import android.os.Bundle;
import android.widget.*;
import android.view.*;
import android.webkit.*;
import android.net.Uri;
public class MainActivity extends Activity {
 public void onCreate(Bundle b){super.onCreate(b);
 LinearLayout layout=new LinearLayout(this);layout.setOrientation(1);layout.setPadding(24,36,24,16);
 TextView title=new TextView(this);title.setText("Swarm AI — تعاون الذكاء الاصطناعي");title.setTextSize(23);layout.addView(title);
 EditText url=new EditText(this);url.setSingleLine(true);url.setHint("https:// رابط الخادم المستقل");url.setText(getPreferences(0).getString("server",""));layout.addView(url);
 Button connect=new Button(this);connect.setText("اتصال بالخادم");layout.addView(connect);
 WebView web=new WebView(this);layout.addView(web,new LinearLayout.LayoutParams(-1,0,1));
 web.getSettings().setJavaScriptEnabled(true);web.getSettings().setDomStorageEnabled(true);web.getSettings().setAllowFileAccess(false);web.setWebViewClient(new WebViewClient());
 connect.setOnClickListener(v->{String s=url.getText().toString().trim();Uri u=Uri.parse(s);if(!"https".equals(u.getScheme())||u.getHost()==null){url.setError("استخدم رابط HTTPS صالحاً");return;}getPreferences(0).edit().putString("server",s).apply();web.loadUrl(s);});
 setContentView(layout);
 }
}