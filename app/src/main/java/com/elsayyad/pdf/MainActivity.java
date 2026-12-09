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
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader;
import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.text.PDFTextStripper;

public class MainActivity extends Activity {
 private PdfRenderer pdf; private ParcelFileDescriptor fd; private Uri source; private int page=0; private ImageView paper; private TextView status,title; private SeekBar pages;
 private final int gold=0xffdcb153,bg=0xff11151d,surface=0xff222936; private final ArrayList<Integer> marks=new ArrayList<>();
 private ArrayList<Uri> pendingImages=new ArrayList<>();
 @Override public void onCreate(Bundle b){super.onCreate(b);PDFBoxResourceLoader.init(getApplicationContext());ui();}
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
 void openPdf() throws Exception {closePdf();fd=getContentResolver().openFileDescriptor(source,"r");pdf=new PdfRenderer(fd);page=0;pages.setMax(Math.max(0,pdf.getPageCount()-1));title.setText(getFileName(source));drawPage(0);}
 String getFileName(Uri u){String n=u.getLastPathSegment();if(n==null)n="PDF document";return n;}
 void drawPage(int n){if(pdf==null)return;if(n<0||n>=pdf.getPageCount())return;try(PdfRenderer.Page p=pdf.openPage(n)){Bitmap b=Bitmap.createBitmap(p.getWidth(),p.getHeight(),Bitmap.Config.ARGB_8888);b.eraseColor(Color.WHITE);p.render(b,null,null,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);paper.setImageBitmap(b);if(paper.getTag() instanceof View)((View)paper.getTag()).setVisibility(View.GONE);page=n;pages.setProgress(n);status.setText((n+1)+" / "+pdf.getPageCount());}catch(Exception e){toast("Could not render this page.");}}
 void tools(){String[] items={"Search in PDF","Bookmark this page","View bookmarks","Share PDF","Document information","Convert images to PDF"};new AlertDialog.Builder(this).setTitle("PDF tools").setItems(items,(d,w)->{switch(w){case 0:search();break;case 1:if(pdf!=null&&!marks.contains(page)){marks.add(page);toast("Page bookmarked.");}break;case 2:bookmarks();break;case 3:share();break;case 4:details();break;case 5:imagePick();break;}}).show();}
 void search(){if(source==null){toast("Open a PDF first.");return;}EditText input=new EditText(this);input.setHint("Search text");new AlertDialog.Builder(this).setTitle("Search PDF").setView(input).setPositiveButton("Search",(d,w)->{String q=input.getText().toString().trim();if(q.isEmpty())return;new Thread(()->{try(InputStream is=getContentResolver().openInputStream(source);PDDocument doc=PDDocument.load(is)){PDFTextStripper stripper=new PDFTextStripper();for(int i=1;i<=doc.getNumberOfPages();i++){stripper.setStartPage(i);stripper.setEndPage(i);if(stripper.getText(doc).toLowerCase(Locale.ROOT).contains(q.toLowerCase(Locale.ROOT))){final int found=i-1;final int pageNumber=i;runOnUiThread(()->{drawPage(found);toast("Found on page "+pageNumber);});return;}}runOnUiThread(()->toast("No match found."));}catch(Exception e){runOnUiThread(()->toast("Search failed for this PDF."));}}).start();}).setNegativeButton("Cancel",null).show();}
 void bookmarks(){if(marks.isEmpty()){toast("No bookmarks yet.");return;}String[] list=new String[marks.size()];for(int i=0;i<list.length;i++)list[i]="Page "+(marks.get(i)+1);new AlertDialog.Builder(this).setTitle("Bookmarks").setItems(list,(d,w)->drawPage(marks.get(w))).show();}
 void share(){if(source==null){toast("Open a PDF first.");return;}Intent i=new Intent(Intent.ACTION_SEND);i.setType("application/pdf");i.putExtra(Intent.EXTRA_STREAM,source);i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(Intent.createChooser(i,"Share PDF"));}
 void imagePick(){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("image/*");i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true);startActivityForResult(i,21);}
 @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==20&&c==RESULT_OK&&d!=null&&d.getData()!=null){try{source=d.getData();getContentResolver().takePersistableUriPermission(source,Intent.FLAG_GRANT_READ_URI_PERMISSION);openPdf();}catch(Exception e){toast("This PDF could not be opened.");}}else if(r==21&&c==RESULT_OK&&d!=null){ArrayList<Uri> chosen=new ArrayList<>();if(d.getClipData()!=null){for(int i=0;i<d.getClipData().getItemCount();i++)chosen.add(d.getClipData().getItemAt(i).getUri());}else if(d.getData()!=null)chosen.add(d.getData());if(!chosen.isEmpty()){Intent out=new Intent(Intent.ACTION_CREATE_DOCUMENT);out.addCategory(Intent.CATEGORY_OPENABLE);out.setType("application/pdf");out.putExtra(Intent.EXTRA_TITLE,"Elsayyad-Images.pdf");pendingImages=chosen;startActivityForResult(out,22);}}else if(r==22&&c==RESULT_OK&&d!=null&&d.getData()!=null){createPdfFromImages(d.getData());}}
 void createPdfFromImages(Uri destination){new Thread(()->{try{android.graphics.pdf.PdfDocument output=new android.graphics.pdf.PdfDocument();int idx=1;for(Uri u:pendingImages){Bitmap bitmap;try(InputStream is=getContentResolver().openInputStream(u)){bitmap=BitmapFactory.decodeStream(is);}if(bitmap==null)continue;int max=1600;float scale=Math.min(1f,max/(float)Math.max(bitmap.getWidth(),bitmap.getHeight()));int w=Math.max(1,(int)(bitmap.getWidth()*scale)),h=Math.max(1,(int)(bitmap.getHeight()*scale));Bitmap scaled=Bitmap.createScaledBitmap(bitmap,w,h,true);android.graphics.pdf.PdfDocument.PageInfo info=new android.graphics.pdf.PdfDocument.PageInfo.Builder(w,h,idx++).create();android.graphics.pdf.PdfDocument.Page pg=output.startPage(info);pg.getCanvas().drawBitmap(scaled,0,0,null);output.finishPage(pg);if(scaled!=bitmap)scaled.recycle();bitmap.recycle();}try(OutputStream os=getContentResolver().openOutputStream(destination)){output.writeTo(os);}output.close();runOnUiThread(()->toast("Image PDF created and saved."));}catch(Exception ex){runOnUiThread(()->toast("Could not create image PDF."));}}).start();}
 void details(){if(pdf==null){toast("Open a PDF first.");return;}new AlertDialog.Builder(this).setTitle("Document information").setMessage("Pages: "+pdf.getPageCount()+"\nCurrent page: "+(page+1)+"\nBookmarks: "+marks.size()+"\n\nStored and viewed locally on your device.").setPositiveButton("OK",null).show();}
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
 void closePdf(){try{if(pdf!=null)pdf.close();}catch(Exception ignored){}try{if(fd!=null)fd.close();}catch(Exception ignored){}pdf=null;fd=null;}
 @Override protected void onDestroy(){closePdf();super.onDestroy();}
}