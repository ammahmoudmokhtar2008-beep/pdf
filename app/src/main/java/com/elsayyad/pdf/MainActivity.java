package com.elsayyad.pdf;
import android.app.Activity;
import android.content.Intent;
import android.graphics.*;
import android.graphics.pdf.PdfRenderer;
import android.net.Uri;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.io.IOException;

public class MainActivity extends Activity {
 private PdfRenderer pdf; private ParcelFileDescriptor fd; private int current=0; private ImageView image; private TextView counter,headline; private SeekBar slider;
 private final int gold=Color.rgb(221,176,82), dark=Color.rgb(17,20,27), card=Color.rgb(31,36,45), text=Color.WHITE;
 public void onCreate(Bundle b){super.onCreate(b); drawUI();}
 private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
 private TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}
 private Button btn(String s){Button b=new Button(this);b.setText(s);b.setTextColor(text);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(card));return b;}
 private void drawUI(){
  LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(18),dp(14),dp(18),dp(12));root.setBackgroundColor(dark);setContentView(root);
  LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);TextView logo=text("ELSAYYAD  /  PDF",15,gold);bar.addView(logo,new LinearLayout.LayoutParams(0,dp(48),1));Button open=btn("+  Open PDF");open.setOnClickListener(v->pick());bar.addView(open);root.addView(bar);
  headline=text("Your documents.\nA better reading experience.",23,text);headline.setPadding(0,dp(18),0,dp(5));root.addView(headline);root.addView(text("Private on-device reader",13,0xffa6adba));
  FrameLayout frame=new FrameLayout(this);frame.setBackgroundColor(card);LinearLayout.LayoutParams fp=new LinearLayout.LayoutParams(-1,0,1);fp.setMargins(0,dp(18),0,dp(14));root.addView(frame,fp);
  image=new ImageView(this);image.setScaleType(ImageView.ScaleType.FIT_CENTER);image.setPadding(dp(7),dp(7),dp(7),dp(7));frame.addView(image,new FrameLayout.LayoutParams(-1,-1));
  TextView hint=text("OPEN A PDF\n\nChoose a document from your device.\nYour files stay on your phone.",14,0xffb5bdca);hint.setGravity(Gravity.CENTER);frame.addView(hint,new FrameLayout.LayoutParams(-1,-1));image.setTag(hint);
  LinearLayout nav=new LinearLayout(this);nav.setGravity(Gravity.CENTER_VERTICAL);Button back=btn("‹");back.setOnClickListener(v->render(current-1));nav.addView(back,new LinearLayout.LayoutParams(dp(54),dp(48)));
  counter=text("— / —",14,text);counter.setGravity(Gravity.CENTER);nav.addView(counter,new LinearLayout.LayoutParams(0,dp(48),1));Button next=btn("›");next.setOnClickListener(v->render(current+1));nav.addView(next,new LinearLayout.LayoutParams(dp(54),dp(48)));root.addView(nav);
  slider=new SeekBar(this);slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int p,boolean user){if(user)render(p);}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});root.addView(slider);
  TextView footer=text("READ  •  FOCUS  •  KEEP IT SIMPLE",10,0xff8d95a4);footer.setGravity(Gravity.CENTER);footer.setPadding(0,dp(8),0,0);root.addView(footer);
 }
 private void pick(){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/pdf");startActivityForResult(i,7);}
 protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==7&&result==RESULT_OK&&data!=null){Uri u=data.getData();try{getContentResolver().takePersistableUriPermission(u,Intent.FLAG_GRANT_READ_URI_PERMISSION);closePdf();fd=getContentResolver().openFileDescriptor(u,"r");pdf=new PdfRenderer(fd);current=0;slider.setMax(Math.max(0,pdf.getPageCount()-1));String name=u.getLastPathSegment();headline.setText(name==null?"Reading PDF":name);render(0);}catch(Exception e){Toast.makeText(this,"Unable to open this PDF file",Toast.LENGTH_LONG).show();}}}
 private void render(int n){if(pdf==null||n<0||n>=pdf.getPageCount())return;current=n;PdfRenderer.Page p=null;try{p=pdf.openPage(n);int width=Math.max(500,getResources().getDisplayMetrics().widthPixels);int height=Math.max(700,width*p.getHeight()/p.getWidth());Bitmap b=Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888);b.eraseColor(Color.WHITE);p.render(b,null,null,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);image.setImageBitmap(b);View h=(View)image.getTag();if(h!=null)h.setVisibility(View.GONE);counter.setText((n+1)+" / "+pdf.getPageCount());slider.setProgress(n);}catch(Exception e){Toast.makeText(this,"Page render failed",Toast.LENGTH_SHORT).show();}finally{if(p!=null)p.close();}}
 private void closePdf(){try{if(pdf!=null)pdf.close();}catch(Exception ignored){}try{if(fd!=null)fd.close();}catch(Exception ignored){}pdf=null;fd=null;}
 protected void onDestroy(){closePdf();super.onDestroy();}
}