package com.copper.client;
import android.app.*; import android.os.Bundle; import android.graphics.Color; import android.graphics.Typeface; import android.graphics.drawable.GradientDrawable; import android.view.*; import android.widget.*;
public class MainActivity extends Activity {
 int bg=0xff090a0c,panel=0xff171412,copper=0xffd99062,cream=0xfff5f0ec,muted=0xffa5978d;
 LinearLayout root,content; String[] pages={"PLAY","VERSIONS","MODS","EDIT HUD","SETTINGS","COSMETICS"};
 String[] modules={"FPS Counter","CPS Counter","Ping","Keystrokes","Armor HUD","Clock","Battery","RAM","Free Look"};
 android.content.SharedPreferences prefs;
 int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
 GradientDrawable bg(int c){GradientDrawable g=new GradientDrawable();g.setColor(c);g.setCornerRadius(dp(12));g.setStroke(dp(1),0xff4b3327);return g;}
 TextView label(String s,int z,int c,boolean b){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);t.setTypeface(Typeface.create("sans-serif",b?1:0));return t;}
 LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
 public void onCreate(Bundle b){super.onCreate(b);prefs=getSharedPreferences("copper",0);getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);root=col();root.setPadding(dp(15),dp(12),dp(15),dp(10));root.setBackgroundColor(bg);
 LinearLayout head=new LinearLayout(this);head.setGravity(Gravity.CENTER_VERTICAL);TextView mark=label("C",26,copper,true);mark.setGravity(17);mark.setBackground(bg(panel));head.addView(mark,new LinearLayout.LayoutParams(dp(46),dp(42)));
 LinearLayout brand=col();brand.setPadding(dp(12),0,0,0);brand.addView(label("COPPER CLIENT",19,cream,true));brand.addView(label("MINECRAFT JAVA  •  ANDROID",9,muted,true));head.addView(brand,new LinearLayout.LayoutParams(0,-2,1));head.addView(label("BUILD 0.1.0",10,copper,true));root.addView(head,new LinearLayout.LayoutParams(-1,dp(50)));
 HorizontalScrollView navScroll=new HorizontalScrollView(this);navScroll.setHorizontalScrollBarEnabled(false);LinearLayout nav=new LinearLayout(this);
 for(String p:pages){Button btt=new Button(this);btt.setText(p);btt.setTextSize(9);btt.setAllCaps(false);btt.setTextColor(copper);btt.setBackground(bg(panel));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,dp(42));lp.setMargins(0,dp(8),dp(7),dp(8));nav.addView(btt,lp);btt.setOnClickListener(v->show(p));}
 navScroll.addView(nav);root.addView(navScroll);ScrollView scroll=new ScrollView(this);content=col();content.setPadding(0,dp(8),0,dp(12));scroll.addView(content);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));setContentView(root);show("PLAY");}
 void show(String p){content.removeAllViews();content.addView(label(p,23,cream,true));content.addView(label("A custom copper-themed Minecraft Java client for Android.",11,muted,false));
 if(p.equals("PLAY")){card("WELCOME TO COPPER CLIENT","Your custom Minecraft Java launcher. The launcher shell is ready; the game engine is not connected yet.");Button play=button("LAUNCH MINECRAFT");play.setOnClickListener(v->notice());content.addView(play);}
 else if(p.equals("VERSIONS"))card("VERSION MANAGER","Target version: Minecraft Java 1.21.11. Version manifests and game downloads are not integrated yet.");
 else if(p.equals("MODS"))for(String m:modules){Switch sw=new Switch(this);sw.setText(m);sw.setTextColor(cream);sw.setPadding(dp(12),dp(8),dp(12),dp(8));sw.setChecked(prefs.getBoolean(m,false));sw.setOnCheckedChangeListener((v,c)->prefs.edit().putBoolean(m,c).apply());content.addView(sw);}
 else if(p.equals("EDIT HUD")){card("HUD EDITOR PREVIEW","In-game HUD editing requires the Minecraft renderer bridge.");for(String m:modules){TextView tile=label(m+"   ⠿",12,copper,true);tile.setPadding(dp(14),dp(12),dp(14),dp(12));tile.setBackground(bg(panel));content.addView(tile);}}
 else if(p.equals("SETTINGS")){card("PERFORMANCE","Lightweight launcher interface preset. Does not change game rendering yet.");card("ENGINE STATUS","Authentication, Java runtime, assets, libraries, rendering and input integration remain to be implemented.");}
 else card("COSMETICS","Local theme preview. Online skins and capes are not connected.");}
 void card(String h,String s){LinearLayout c=col();c.setPadding(dp(14),dp(13),dp(14),dp(13));c.setBackground(bg(panel));c.addView(label(h,12,copper,true));TextView body=label(s,11,muted,false);body.setPadding(0,dp(7),0,0);c.addView(body);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(12),0,dp(8));content.addView(c,lp);}
 Button button(String s){Button b=new Button(this);b.setText(s);b.setTextColor(Color.BLACK);b.setBackground(bg(copper));return b;}
 void notice(){new AlertDialog.Builder(this).setTitle("Game engine not installed").setMessage("This is the launcher foundation. Minecraft authentication, game downloads, Java runtime and rendering integration are not implemented yet.").setPositiveButton("OK",null).show();}
}
