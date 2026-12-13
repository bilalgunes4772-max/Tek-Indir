package com.tekindir.mobile;
import android.app.Activity;
import android.os.Bundle;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.provider.MediaStore;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.UUID;
import com.yausername.youtubedl_android.YoutubeDL;
import com.yausername.youtubedl_android.YoutubeDLRequest;
import kotlin.Unit;
public class MainActivity extends Activity {
 EditText link; Button download,paste,update; TextView status; ProgressBar progress; boolean busy=false;
 int dp(int v){return (int)(v*getResources().getDisplayMetrics().density+.5);}
 GradientDrawable bg(int color){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(14));return d;}
 TextView label(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}
 void add(LinearLayout l,View v,int h,int gap){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,h<0?h:dp(h));p.topMargin=dp(gap);l.addView(v,p);}
 Button button(String s,int color){Button b=new Button(this);b.setText(s);b.setTextColor(Color.WHITE);b.setBackground(bg(color));return b;}
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);getWindow().setStatusBarColor(0xff101114);getWindow().setNavigationBarColor(0xff101114);
 ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(0xff101114);LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(dp(24),dp(52),dp(24),dp(32));scroll.addView(l);setContentView(scroll);
 TextView head=label("Tek İndir.",40,Color.WHITE);head.setTypeface(null,Typeface.BOLD);add(l,head,-2,0);add(l,label("YouTube · Video ve Shorts",16,0xffa7a9b2),-2,8);add(l,label("Video bağlantısı",14,Color.WHITE),-2,32);
 link=new EditText(this);link.setSingleLine(true);link.setTextColor(Color.WHITE);link.setHintTextColor(0xff92949e);link.setHint("https://youtu.be/…");link.setInputType(17);link.setBackground(bg(0xff24262c));link.setPadding(dp(14),0,dp(14),0);add(l,link,58,8);
 paste=button("Panodan yapıştır",0xff30323a);add(l,paste,48,10);paste.setOnClickListener(v->{ClipboardManager c=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);if(c!=null&&c.hasPrimaryClip()&&c.getPrimaryClip()!=null)link.setText(c.getPrimaryClip().getItemAt(0).coerceToText(this));});
 download=button("MP4 İNDİR",0xffbd293a);add(l,download,58,20);download.setOnClickListener(v->start());progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);progress.setMax(100);progress.setVisibility(View.GONE);add(l,progress,12,24);status=label("Hazır · MP4 · Hızlı mod",14,0xffb9bac4);add(l,status,-2,12);
 update=button("İndirme motorunu güncelle",0xff30323a);add(l,update,48,24);update.setOnClickListener(v->updateEngine());add(l,label("Yalnızca indirme hakkınız olan videoları kaydedin. İndirme bitene kadar uygulamayı açık tutun.",12,0xff9496a1),-2,20);
 if(Intent.ACTION_SEND.equals(getIntent().getAction()))link.setText(getIntent().getStringExtra(Intent.EXTRA_TEXT));}
 void begin(String s){busy=true;download.setEnabled(false);paste.setEnabled(false);update.setEnabled(false);progress.setVisibility(View.VISIBLE);progress.setIndeterminate(true);status.setText(s);}
 String error(Exception e){String m=e.getMessage();return m==null?"Tekrar dene.":m.substring(0,Math.min(m.length(),300));}
 void updateEngine(){if(busy)return;begin("Motor güncelleniyor…");new Thread(()->{try{YoutubeDL.INSTANCE.init(getApplicationContext());YoutubeDL.INSTANCE.updateYoutubeDL(getApplicationContext(),YoutubeDL.UpdateChannel._STABLE);finishWork("İndirme motoru güncel.",true);}catch(Exception e){finishWork("Güncelleme başarısız. "+error(e),false);}}).start();}
 void start(){if(busy)return;String url=link.getText().toString().trim();if(!Links.valid(url)){status.setText("Geçerli bir YouTube bağlantısı yapıştır.");return;}begin("Bağlantı hazırlanıyor…");
 new Thread(()->{File dir=new File(getCacheDir(),UUID.randomUUID().toString());try{
 if(!dir.mkdirs())throw new IOException("Geçici klasör oluşturulamadı.");YoutubeDL.INSTANCE.init(getApplicationContext());YoutubeDLRequest r=new YoutubeDLRequest(url);
 r.addOption("--no-playlist");r.addOption("--no-mtime");r.addOption("--concurrent-fragments","5");r.addOption("--retries","3");r.addOption("--newline");r.addOption("-f","b[height<=720][ext=mp4]/b[ext=mp4]");r.addOption("-o",new File(dir,"%(title).100s [%(id)s].%(ext)s").getAbsolutePath());
 YoutubeDL.INSTANCE.execute(r,null,(p,eta,line)->{runOnUiThread(()->{if(p>=0&&p<=100){progress.setIndeterminate(false);progress.setProgress(p.intValue());status.setText("İndiriliyor · %"+p.intValue());}else{progress.setIndeterminate(true);status.setText("Video hazırlanıyor…");}});return Unit.INSTANCE;});
 File[] videos=dir.listFiles((d,n)->n.endsWith(".mp4"));if(videos==null||videos.length==0)throw new IOException("MP4 dosyası bulunamadı.");runOnUiThread(()->{progress.setIndeterminate(true);status.setText("Galeriye kaydediliyor…");});for(File f:videos)save(f);finishWork("İndirildi · Galeri / Tek İndir",true);
 }catch(Exception e){finishWork("İndirme başarısız. "+error(e),false);}finally{File[] all=dir.listFiles();if(all!=null)for(File f:all)f.delete();dir.delete();}}).start();}
 void save(File file)throws IOException{ContentValues v=new ContentValues();v.put(MediaStore.Video.Media.DISPLAY_NAME,file.getName());v.put(MediaStore.Video.Media.MIME_TYPE,"video/mp4");v.put(MediaStore.Video.Media.RELATIVE_PATH,"Movies/Tek Indir");v.put(MediaStore.Video.Media.IS_PENDING,1);ContentResolver resolver=getContentResolver();Uri uri=resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,v);if(uri==null)throw new IOException("Galeriye yazılamadı.");try(InputStream in=new FileInputStream(file);OutputStream out=resolver.openOutputStream(uri)){if(out==null)throw new IOException("Dosya açılamadı.");byte[] buf=new byte[131072];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);}catch(IOException e){resolver.delete(uri,null,null);throw e;}v.clear();v.put(MediaStore.Video.Media.IS_PENDING,0);resolver.update(uri,v,null,null);}
 void finishWork(String s,boolean ok){runOnUiThread(()->{busy=false;download.setEnabled(true);paste.setEnabled(true);update.setEnabled(true);progress.setIndeterminate(false);progress.setProgress(ok?100:0);status.setText(s);});}
}