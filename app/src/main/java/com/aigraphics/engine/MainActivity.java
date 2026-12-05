package com.aigraphics.engine;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.*;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private static final int PICK_IMAGE=41, PICK_MODEL=42, PICK_A=43, PICK_B=44;
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private Bitmap source, output, frameA, frameB;
    private Uri modelUri;
    private ImageView preview;
    private TextView status;
    private LinearLayout page;
    private float scale=2f;
    private volatile boolean destroyed=false;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(10,14,24));
        getWindow().setNavigationBarColor(Color.rgb(10,14,24));
        LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setBackgroundColor(Color.rgb(10,14,24));
        TextView title=new TextView(this); title.setText("AI GRAPHICS ENGINE  •  ANDROID 0.4.0"); title.setTextColor(Color.WHITE); title.setTextSize(18); title.setPadding(18,20,18,16); root.addView(title);
        ScrollView scroll=new ScrollView(this); page=new LinearLayout(this); page.setPadding(16,8,16,20); page.setOrientation(1); scroll.addView(page); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout nav=new LinearLayout(this); String[] labels={"Home","Enhance","Frames","Profiles","Test"};
        for(int i=0;i<labels.length;i++){ final int n=i; Button x=button(labels[i]); nav.addView(x,new LinearLayout.LayoutParams(0,-2,1)); x.setOnClickListener(v->show(n)); }
        root.addView(nav); setContentView(root); show(0);
    }
    private Button button(String s){ Button b=new Button(this); b.setText(s); b.setAllCaps(false); return b; }
    private void line(String s,int size){ TextView t=new TextView(this); t.setText(s); t.setTextColor(Color.WHITE); t.setTextSize(size); t.setPadding(4,8,4,8); page.addView(t); }
    private void action(String s,Runnable r){ Button b=button(s); page.addView(b); b.setOnClickListener(v->r.run()); }
    private void show(int n){
        page.removeAllViews();
        if(n==0){
            line("Graphics processing, made practical.",23);
            line("Offline image-processing prototype • No root",14);
            line("Device: "+android.os.Build.MANUFACTURER+" "+android.os.Build.MODEL+"\nAndroid "+android.os.Build.VERSION.RELEASE,13);
            line("Implemented: local resize/sharpen, image export, optional user-supplied TFLite model, midpoint blend, Vulkan capability probe, profiles and bitmap benchmark.",14);
            line("Limitations: this app cannot inject into arbitrary games. Vulkan is probe-only; midpoint is not motion-aware frame generation. No AI model is bundled.",14);
        } else if(n==1){
            line("IMAGE ENHANCEMENT",21); line("Conventional resize/sharpen works without an AI model.",13);
            action("Choose image",()->pick(PICK_IMAGE,"image/*"));
            action("Scale 1.5×",()->{scale=1.5f; setStatus("Scale 1.5× selected");});
            action("Scale 2×",()->{scale=2f; setStatus("Scale 2× selected");});
            action("Process image",this::process);
            action("Import AI SR model (.tflite)",()->pick(PICK_MODEL,"application/octet-stream"));
            action("Run AI Super Resolution",this::runAi);
            preview=new ImageView(this); preview.setAdjustViewBounds(true); preview.setScaleType(ImageView.ScaleType.FIT_CENTER); page.addView(preview,new LinearLayout.LayoutParams(-1,520));
            action("Save enhanced image",this::save); statusView();
        } else if(n==2){
            line("FRAME INTERPOLATION",21); line("Select two frames and create a midpoint blend. This is not optical flow or neural frame generation.",13);
            action("Choose frame A",()->pick(PICK_A,"image/*")); action("Choose frame B",()->pick(PICK_B,"image/*"));
            action("Generate midpoint",this::midpoint);
            preview=new ImageView(this); preview.setAdjustViewBounds(true); page.addView(preview,new LinearLayout.LayoutParams(-1,480));
            action("Save midpoint",this::save); statusView();
        } else if(n==3){
            line("GAME PROFILES",21); line("Notes are stored locally; they do not change game settings.",13);
            EditText name=new EditText(this); name.setSingleLine(true); name.setHint("Game name"); page.addView(name);
            EditText notes=new EditText(this); notes.setHint("Graphics settings / notes"); page.addView(notes);
            action("Save profile",()->{String k=name.getText().toString().trim(); if(k.isEmpty()){setStatus("Enter a game name");return;} getSharedPreferences("profiles",0).edit().putString(k,notes.getText().toString()).apply(); setStatus("Profile saved");});
            Map<String,?> all=getSharedPreferences("profiles",0).getAll(); for(Map.Entry<String,?> e:all.entrySet()) line(e.getKey()+" — "+e.getValue(),13);
        } else {
            line("DEVICE TEST",21); line("Benchmark measures bitmap processing only, not game FPS.",13);
            action("Run bitmap benchmark",this::benchmark);
            action("Check Vulkan capability",()->{try{setStatus(VulkanProbe.query()+" (probe only; no image compute kernel)");}catch(Throwable t){setStatus("Vulkan probe failed: "+t.getClass().getSimpleName());}});
            statusView();
        }
    }
    private void statusView(){status=new TextView(this);status.setTextColor(Color.LTGRAY);status.setText("Ready");page.addView(status);}
    private void setStatus(String s){if(status!=null)status.setText(s);else Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    private void pick(int req,String type){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType(type);i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,req);}
    @Override protected void onActivityResult(int req,int res,Intent data){
        super.onActivityResult(req,res,data); if(res!=RESULT_OK||data==null||data.getData()==null)return; Uri u=data.getData();
        if(req==PICK_MODEL){modelUri=u;try{getContentResolver().takePersistableUriPermission(u,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception ignored){} setStatus("Model selected");return;}
        worker.execute(()->{try{Bitmap b=decode(u);runOnUiThread(()->{if(destroyed){b.recycle();return;} if(req==PICK_IMAGE){if(source!=null)source.recycle();source=b;if(output!=null){output.recycle();output=null;}}else if(req==PICK_A){if(frameA!=null)frameA.recycle();frameA=b;}else if(req==PICK_B){if(frameB!=null)frameB.recycle();frameB=b;} if(preview!=null&&req==PICK_IMAGE)preview.setImageBitmap(b);setStatus("Image loaded: "+b.getWidth()+"×"+b.getHeight());});}catch(Exception e){runOnUiThread(()->setStatus("Load failed: "+e.getMessage()));}});
    }
    private Bitmap decode(Uri u)throws Exception{
        BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;try(InputStream in=getContentResolver().openInputStream(u)){BitmapFactory.decodeStream(in,null,o);}
        int sample=1;while(Math.max(o.outWidth/sample,o.outHeight/sample)>1536)sample*=2;
        BitmapFactory.Options d=new BitmapFactory.Options();d.inSampleSize=sample;d.inPreferredConfig=Bitmap.Config.ARGB_8888;
        try(InputStream in=getContentResolver().openInputStream(u)){Bitmap b=BitmapFactory.decodeStream(in,null,d);if(b==null)throw new IllegalArgumentException("Unsupported image");return b;}
    }
    private void process(){if(source==null){setStatus("Choose an image first");return;} Bitmap in=source;float factor=scale;setStatus("Processing…");worker.execute(()->{try{Bitmap b=ImageProcessor.resizeAndSharpen(in,factor,2560,0.65f);runOnUiThread(()->{if(destroyed){b.recycle();return;}replaceOutput(b);if(preview!=null)preview.setImageBitmap(b);setStatus("Complete: conventional resize + sharpen (not AI)");});}catch(Throwable e){runOnUiThread(()->setStatus("Processing failed: "+e.getMessage()));}});}
    private void runAi(){if(source==null||modelUri==null){setStatus("Choose image and import compatible TFLite model first");return;}Bitmap in=source;Uri u=modelUri;setStatus("TFLite CPU inference…");worker.execute(()->{AiSuperResolution sr=null;try{sr=new AiSuperResolution(this,u);Bitmap b=sr.run(in);runOnUiThread(()->{if(destroyed){b.recycle();return;}replaceOutput(b);if(preview!=null)preview.setImageBitmap(b);setStatus("Imported TFLite model inference complete");});}catch(Throwable e){runOnUiThread(()->setStatus("AI SR failed: "+e.getMessage()));}finally{if(sr!=null)sr.close();}});}
    private void midpoint(){if(frameA==null||frameB==null){setStatus("Choose both frames");return;}Bitmap a=frameA,b=frameB;worker.execute(()->{try{Bitmap out=FrameInterpolator.midpoint(a,b);runOnUiThread(()->{if(destroyed){out.recycle();return;}replaceOutput(out);if(preview!=null)preview.setImageBitmap(out);setStatus("Midpoint blend created (not AI)");});}catch(Exception e){runOnUiThread(()->setStatus("Blend failed: "+e.getMessage()));}});}
    private void replaceOutput(Bitmap b){if(output!=null&&!output.isRecycled())output.recycle();output=b;}
    private void save(){if(output==null){setStatus("Process an image first");return;}try{android.content.ContentValues v=new android.content.ContentValues();v.put(MediaStore.Images.Media.DISPLAY_NAME,"AIGraphics_"+System.currentTimeMillis()+".png");v.put(MediaStore.Images.Media.MIME_TYPE,"image/png");v.put(MediaStore.Images.Media.RELATIVE_PATH,"Pictures/AI Graphics Engine");Uri u=getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,v);if(u==null)throw new IllegalStateException("MediaStore insert failed");try(OutputStream o=getContentResolver().openOutputStream(u)){if(o==null)throw new IllegalStateException("Output stream failed");output.compress(Bitmap.CompressFormat.PNG,100,o);}setStatus("Saved to Pictures/AI Graphics Engine");}catch(Exception e){setStatus("Save failed: "+e.getMessage());}}
    private void benchmark(){setStatus("Benchmark running…");worker.execute(()->{long t=System.nanoTime();try{Bitmap in=Bitmap.createBitmap(640,960,Bitmap.Config.ARGB_8888);for(int i=0;i<3;i++){Bitmap out=ImageProcessor.resizeAndSharpen(in,1.5f,1280,0.65f);out.recycle();}in.recycle();long ms=(System.nanoTime()-t)/1000000;runOnUiThread(()->setStatus("3 passes: "+ms+" ms total • "+(ms/3.0)+" ms/pass; not game FPS"));}catch(Throwable e){runOnUiThread(()->setStatus("Benchmark failed: "+e.getMessage()));}});}
    @Override protected void onDestroy(){destroyed=true;worker.shutdownNow();if(source!=null&&!source.isRecycled())source.recycle();if(output!=null&&!output.isRecycled())output.recycle();if(frameA!=null&&!frameA.isRecycled())frameA.recycle();if(frameB!=null&&!frameB.isRecycled())frameB.recycle();super.onDestroy();}
}