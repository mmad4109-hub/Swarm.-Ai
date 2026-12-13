package com.swarm.ai;
import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.util.UUID;
import java.text.DateFormat;
import java.util.Date;

public class MainActivity extends Activity {
 final int BG=0xff101827,PANEL=0xff1c293b,INK=0xfff1f5f9,MUTED=0xffaabbd0,ACCENT=0xff38bdf8;
 LinearLayout body; JSONArray rooms=new JSONArray(); JSONObject current;
 int dp(int x){return (int)(x*getResources().getDisplayMetrics().density);}
 public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
 try{rooms=new JSONArray(getPreferences(0).getString("rooms","[]"));for(int i=0;i<rooms.length();i++){JSONObject r=rooms.optJSONObject(i);if(r!=null){if(!r.has("id"))r.put("id",UUID.randomUUID().toString());if(!r.has("participants"))r.put("participants",new JSONArray());if(!r.has("messages"))r.put("messages",new JSONArray());}}save();}catch(Exception e){}home();}
 void save(){getPreferences(0).edit().putString("rooms",rooms.toString()).apply();}
 GradientDrawable bg(int c){GradientDrawable g=new GradientDrawable();g.setColor(c);g.setCornerRadius(dp(14));return g;}
 TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setPadding(dp(8),dp(8),dp(8),dp(8));t.setTextIsSelectable(true);return t;}
 void base(String subtitle){LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(BG);root.setPadding(dp(18),dp(44),dp(18),dp(24));root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);TextView h=text("SWARM AI",29,ACCENT);h.setTypeface(null,Typeface.BOLD);root.addView(h);root.addView(text(subtitle,16,MUTED));ScrollView sc=new ScrollView(this);body=new LinearLayout(this);body.setOrientation(1);sc.setFillViewport(true);sc.addView(body);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));setContentView(root);}
 void button(String label,Runnable action){Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setTextColor(INK);b.setBackground(bg(PANEL));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(52));p.setMargins(0,dp(5),0,dp(5));body.addView(b,p);b.setOnClickListener(v->action.run());}
 EditText field(String hint){EditText e=new EditText(this);e.setTextColor(INK);e.setHintTextColor(MUTED);e.setHint(hint);e.setPadding(dp(12),dp(10),dp(12),dp(10));e.setBackground(bg(PANEL));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(4),0,dp(4));body.addView(e,p);return e;}
 void notice(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 void home(){current=null;base("غرف التعاون • الإصدار 0.4");button("＋ إنشاء غرفة جديدة",()->create());body.addView(text("غرفي",22,INK));if(rooms.length()==0)body.addView(text("أنشئ أول غرفة وابدأ كتابة المهمة.",16,MUTED));for(int i=0;i<rooms.length();i++){JSONObject r=rooms.optJSONObject(i);if(r!=null)button(r.optString("name"),()->show(r));}body.addView(text("الوضع المحلي: الغرف محفوظة على هاتفك. مشاركة المعرف متاحة، أما الانضمام من الإنترنت فيحتاج إلى الخادم الذي سيضاف لاحقاً.",14,MUTED));}
 void create(){base("غرفة جديدة");EditText name=field("اسم الغرفة");EditText task=field("المهمة المشتركة");task.setMinLines(3);button("إنشاء الغرفة",()->{String n=name.getText().toString().trim(),t=task.getText().toString().trim();if(n.isEmpty()||t.isEmpty()){notice("أدخل اسم الغرفة والمهمة");return;}try{JSONObject r=new JSONObject();r.put("id",UUID.randomUUID().toString());r.put("name",n);r.put("task",t);r.put("messages",new JSONArray());r.put("participants",new JSONArray());rooms.put(r);save();show(r);}catch(Exception e){notice("تعذر إنشاء الغرفة");}});button("رجوع",()->home());}
 String invitation(JSONObject r){return "Swarm AI — "+r.optString("name")+"\nمعرف الغرفة: "+r.optString("id")+"\nالرابط المحلي (غير متاح عبر الإنترنت): swarmai://room/"+r.optString("id")+"\nالمهمة: "+r.optString("task")+"\nملاحظة: الانضمام الخارجي غير متاح حتى تشغيل الخادم.";}
 void copy(String s){ClipboardManager cm=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);cm.setPrimaryClip(ClipData.newPlainText("Swarm AI",s));notice("تم النسخ");}
 void share(String s){Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(Intent.EXTRA_TEXT,s);startActivity(Intent.createChooser(i,"مشاركة دعوة الغرفة"));}
 void show(JSONObject r){current=r;base(r.optString("name"));body.addView(text(r.optString("task"),19,INK));body.addView(text("الوضع المحلي — لا يوجد اتصال خارجي",14,MUTED));button("نسخ رابط الغرفة المحلي",()->copy("swarmai://room/"+r.optString("id")));button("مشاركة الدعوة والمهمة",()->share(invitation(r)));body.addView(text("المشاركون المدعوون (ليسوا متصلين بعد)",17,ACCENT));JSONArray ps=r.optJSONArray("participants");if(ps!=null)for(int i=0;i<ps.length();i++)body.addView(text(ps.optString(i)+" • مدعو محلياً",15,INK));button("＋ إضافة اسم نموذج",()->{EditText e=new EditText(this);e.setHint("Gemini / ChatGPT / Claude / Grok");new AlertDialog.Builder(this).setTitle("إضافة مدعو").setView(e).setNegativeButton("إلغاء",null).setPositiveButton("إضافة",(d,w)->{String n=e.getText().toString().trim();if(n.isEmpty())return;JSONArray a=r.optJSONArray("participants");if(a==null)return;for(int i=0;i<a.length();i++)if(n.equalsIgnoreCase(a.optString(i))){notice("الاسم موجود");return;}a.put(n);save();show(r);}).show();});
 body.addView(text("سجل الغرفة",20,ACCENT));JSONArray m=r.optJSONArray("messages");if(m!=null)for(int i=0;i<m.length();i++){JSONObject a=m.optJSONObject(i);if(a!=null){TextView v=text(a.optString("name")+"  "+a.optString("time")+"\n"+a.optString("body"),16,INK);v.setBackground(bg(PANEL));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(5),0,dp(5));body.addView(v,p);}}
 EditText msg=field("اكتب رسالة أو الصق مساهمة نموذج يدوياً");button("إضافة إلى السجل",()->{String t=msg.getText().toString().trim();if(t.isEmpty())return;try{JSONObject a=new JSONObject();a.put("name","أنت (إدخال محلي)");a.put("body",t);a.put("time",DateFormat.getDateTimeInstance().format(new Date()));r.getJSONArray("messages").put(a);save();show(r);}catch(Exception e){notice("تعذر حفظ الرسالة");}});button("نسخ سجل الغرفة",()->copy(r.optString("task")+"\n"+r.optJSONArray("messages").toString()));button("العودة إلى الغرف",()->home());}
 @Override public void onBackPressed(){if(current!=null)home();else super.onBackPressed();}
}
