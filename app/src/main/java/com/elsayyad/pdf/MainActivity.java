package com.elsayyad.pdf;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.pdf.PdfRenderer;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;

public class MainActivity extends Activity {
 private PdfRenderer pdf; private ParcelFileDescriptor fd; private Uri source; private int page=0; private ImageView paper; private TextView status,title; private SeekBar pages;
 private final int gold=0xffdcb153, bg=0xff11151d, surface=0xff222936; private final ArrayList<Integer> marks=new ArrayList<>();
 private final String prefs="elsayyad_pdf_prefs";
 @Override public void onCreate(Bundle b){super.onCreate(b);ui();}
 int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
 TextView label(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}
 Button button(String s){Button b=new Button(this);b.setText(s);b.setTextColor(-1);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(surface));return b;}
 void ui(){
  LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(16),dp(12),dp(16),dp(10));root.setBackgroundColor(bg);setContentView(root);
  LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);TextView brand=label("ELSAYYAD  PDF",16,gold);header.addView(brand,new LinearLayout.LayoutParams(0,dp(48),1));Button open=button("Open");open.setOnClickListener(v->pick());header.addView(open);Button menu=button("Tools");menu.setOnClickListener(v->tools());header.addView(menu);root.addView(header);
  title=label("A calmer way to read.",21,-1);title.setPadding(0,dp(10),0,dp(5));root.addView(title);root.addView(label("LOCAL FILES • PRIVATE BY DESIGN",11,0xffaeb7c6));
  FrameLayout area=new FrameLayout(this);area.setBackgroundColor(0xff303846);LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-1,0,1);ap.setMargins(0,dp(15),0,dp(12));root.addView(area,ap);
  paper=new ImageView(this);paper.setScaleType(ImageView.ScaleType.FIT_CENTER);paper.setPadding(dp(6),dp(6),dp(6),dp(6));area.addView(paper,new FrameLayout.LayoutParams(-1,-1));
  TextView blank=label("YOUR PDF, READY WHEN YOU ARE\n\nTap Open to choose a document.",14,0xffc0c8d5);blank.setGravity(Gravity.CENTER);area.addView(blank,new FrameLayout.LayoutParams(-1,-1));paper.setTag(blank);
  LinearLayout nav=new LinearLayout(this);nav.setGravity(Gravity.CENTER_VERTICAL);Button prev=button("‹");prev.setOnClickListener(v->drawPage(page-1));nav.addView(prev,new LinearLayout.LayoutParams(dp(52),dp(46)));status=label("— / —",14,-1);status.setGravity(Gravity.CENTER);nav.addView(status,new LinearLayout.LayoutParams(0,dp(46),1));Button next=button("›");next.setOnClickListener(v->drawPage(page+1));nav.addView(next,new LinearLayout.LayoutParams(dp(52),dp(46)));root.addView(nav);
  pages=new SeekBar(this);pages.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int p,boolean u){if(u)drawPage(p);}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});root.addView(pages);
  TextView footer=label("READ   •   SEARCH   •   MARK   •   SHARE",10,0xff8792a4);footer.setGravity(Gravity.CENTER);root.addView(footer);
 }
 void pick(){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/pdf");startActivityForResult(i,20);}
 @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==20&&c==-1&&d!=null){try{source=d.getData();getContentResolver().takePersistableUriPermission(source,Intent.FLAG_GRANT_READ_URI_PERMISSION);openPdf();}catch(Exception e){toast("This PDF could not be opened.");}}}
 void openPdf()throws IOException{closePdf();fd=getContentResolver().openFileDescriptor(source,"r");pdf=new PdfRenderer(fd);page=0;pages.setMax(Math.max(0,pdf.getPageCount()-1));String nm=source.getLastPathSegment();title.setText(nm==null?"PDF document":nm);marks.clear();String key=source.toString();String saved=getSharedPreferences(prefs,0).getString(key,"");for(String x:saved.split(","))try{marks.add(Integer.parseInt(x));}catch(Exception ignored){}drawPage(0);}
 void drawPage(int p){if(pdf==null||p<0||p>=pdf.getPageCount())return;page=p;PdfRenderer.Page pg=null;try{pg=pdf.openPage(p);int w=Math.max(600,getResources().getDisplayMetrics().widthPixels);int h=Math.max(800,w*pg.getHeight()/pg.getWidth());Bitmap b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);b.eraseColor(Color.WHITE);pg.render(b,null,null,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);paper.setImageBitmap(b);View empty=(View)paper.getTag();if(empty!=null)empty.setVisibility(View.GONE);status.setText((p+1)+" / "+pdf.getPageCount()+(marks.contains(p)?"   ★":""));pages.setProgress(p);}catch(Exception e){toast("Page rendering failed.");}finally{if(pg!=null)pg.close();}}
 void tools(){String[] options={"Bookmark this page","Go to page","Find text (PDF text layer)","Share original PDF","Document details"};new AlertDialog.Builder(this).setTitle("PDF tools").setItems(options,(d,n)->{switch(n){case 0:bookmark();break;case 1:gotoPage();break;case 2:search();break;case 3:share();break;case 4:details();break;}}).show();}
 void bookmark(){if(pdf==null){toast("Open a PDF first.");return;}if(marks.contains(page))marks.remove((Integer)page);else marks.add(page);StringBuilder s=new StringBuilder();for(int x:marks){if(s.length()>0)s.append(',');s.append(x);}getSharedPreferences(prefs,0).edit().putString(source.toString(),s.toString()).apply();drawPage(page);toast(marks.contains(page)?"Page bookmarked":"Bookmark removed");}
 void gotoPage(){if(pdf==null)return;EditText e=new EditText(this);e.setInputType(2);e.setHint("Page number (1-"+pdf.getPageCount()+")");new AlertDialog.Builder(this).setTitle("Go to page").setView(e).setPositiveButton("Go",(d,w)->{try{drawPage(Integer.parseInt(e.getText().toString())-1);}catch(Exception x){toast("Enter a valid page number.");}}).setNegativeButton("Cancel",null).show();}
 void search(){if(source==null){toast("Open a PDF first.");return;}EditText e=new EditText(this);e.setHint("Word or phrase");new AlertDialog.Builder(this).setTitle("Search PDF text").setView(e).setPositiveButton("Find",(d,w)->{String q=e.getText().toString().trim();if(q.isEmpty())return;Uri uri=source;new Thread(()->{int found=-1;try{com.tom_roush.pdfbox.android.PDFBoxResourceLoader.init(getApplicationContext());java.io.InputStream in=getContentResolver().openInputStream(uri);com.tom_roush.pdfbox.pdmodel.PDDocument doc=com.tom_roush.pdfbox.pdmodel.PDDocument.load(in);com.tom_roush.pdfbox.text.PDFTextStripper stripper=new com.tom_roush.pdfbox.text.PDFTextStripper();for(int i=1;i<=doc.getNumberOfPages();i++){stripper.setStartPage(i);stripper.setEndPage(i);if(stripper.getText(doc).toLowerCase(Locale.ROOT).contains(q.toLowerCase(Locale.ROOT))){found=i-1;break;}}doc.close();in.close();}catch(Exception ex){}final int result=found;runOnUiThread(()->{if(result>=0){drawPage(result);toast("Match found on page "+(result+1));}else toast("No text match found. Scanned PDFs may contain images only.");});}).start();}).setNegativeButton("Cancel",null).show();}
 void share(){if(source==null){toast("Open a PDF first.");return;}Intent i=new Intent(Intent.ACTION_SEND);i.setType("application/pdf");i.putExtra(Intent.EXTRA_STREAM,source);i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(Intent.createChooser(i,"Share PDF"));}
 void details(){if(pdf==null){toast("Open a PDF first.");return;}new AlertDialog.Builder(this).setTitle("Document information").setMessage("Pages: "+pdf.getPageCount()+"\nCurrent page: "+(page+1)+"\nBookmarks: "+marks.size()+"\n\nStored and viewed locally on your device.").setPositiveButton("OK",null).show();}
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
 void closePdf(){try{if(pdf!=null)pdf.close();}catch(Exception ignored){}try{if(fd!=null)fd.close();}catch(Exception ignored){}pdf=null;fd=null;}
 @Override protected void onDestroy(){closePdf();super.onDestroy();}
}