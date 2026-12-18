package com.novafiles.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.provider.DocumentsContract;
import android.database.Cursor;
import android.provider.OpenableColumns;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import java.io.*;
import java.util.*;
import java.util.zip.*;

public class MainActivity extends Activity {
    private static final int PICK_FILES = 10, SAVE_ZIP = 11, PICK_ZIP = 12, PICK_FOLDER = 13;
    private ArrayList<Uri> selectedFiles = new ArrayList<>();
    private Uri zipToExtract;
    private LinearLayout root;
    private TextView status;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(17,16,43));
        getWindow().setNavigationBarColor(Color.rgb(17,16,43));
        buildHome();
    }

    private GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(radius); return d;
    }
    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size);
        t.setTextColor(color); t.setGravity(Gravity.CENTER);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }
    private void buildHome() {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(22, 28, 22, 28);
        GradientDrawable gradient = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF171535,0xFF20265A,0xFF11102B});
        root.setBackground(gradient);
        scroll.addView(root); setContentView(scroll);

        TextView brand = text("✦  NOVA FILES", 17, 0xFFBDB5FF, true);
        brand.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
        root.addView(brand, new LinearLayout.LayoutParams(-1,48));

        TextView title = text("ملفاتك… بترتيب أذكى", 27, Color.WHITE, true);
        title.setGravity(Gravity.RIGHT);
        root.addView(title, new LinearLayout.LayoutParams(-1,58));
        TextView sub = text("اضغط، فك الضغط، ونظّم ملفاتك بسهولة.", 14, 0xFFC8C9E8, false);
        sub.setGravity(Gravity.RIGHT);
        root.addView(sub, new LinearLayout.LayoutParams(-1,36));

        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL); hero.setGravity(Gravity.CENTER);
        hero.setPadding(18,22,18,22); hero.setBackground(bg(0xFF29265B,28));
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1,150); hp.setMargins(0,22,0,22);
        root.addView(hero,hp);
        hero.addView(text("✧",38,0xFF9DEBFF,true));
        hero.addView(text("مساحة أقل • تنظيم أكثر",18,Color.WHITE,true));
        hero.addView(text("كل أدوات الأرشفة في مكان واحد",13,0xFFD0D0EE,false));

        addAction("▣   ضغط الملفات إلى ZIP","اجمع ملفاتك في ملف واحد مرتب",0xFF796BFF, v -> chooseFiles());
        addAction("↗   فك ضغط ملف ZIP","استخرج محتويات الأرشيف إلى مجلد",0xFF24AFC5, v -> chooseZip());
        addAction("◈   عن التطبيق","Nova Files — إصدار 1.0",0xFF45436F, v -> about());

        status = text("جاهز لاستقبال ملفاتك",13,0xFFBDB5FF,false);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1,54); sp.setMargins(0,12,0,0);
        root.addView(status,sp);
        TextView foot = text("NOVA  •  SIMPLE. CLEAN. YOURS.",10,0xFF77779E,true);
        root.addView(foot,new LinearLayout.LayoutParams(-1,42));
    }

    private void addAction(String title, String desc, int color, View.OnClickListener click) {
        LinearLayout card = new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(18,14,18,14); card.setBackground(bg(0xFFF7F7FF,22));
        card.setElevation(5);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,94); p.setMargins(0,8,0,8);
        root.addView(card,p);
        TextView a = text(title,17,0xFF19183A,true); a.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        card.addView(a,new LinearLayout.LayoutParams(-1,36));
        TextView b = text(desc,12,0xFF686887,false); b.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        card.addView(b,new LinearLayout.LayoutParams(-1,28));
        card.setOnClickListener(click);
    }

    private void chooseFiles() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.setType("*/*"); i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(i,PICK_FILES);
    }
    private void chooseZip() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.setType("application/zip"); i.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(i,PICK_ZIP);
    }
    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data) {
        super.onActivityResult(requestCode,resultCode,data);
        if(resultCode != RESULT_OK || data == null) return;
        if(requestCode == PICK_FILES) {
            selectedFiles.clear();
            if(data.getClipData()!=null) {
                for(int n=0;n<data.getClipData().getItemCount();n++)
                    selectedFiles.add(data.getClipData().getItemAt(n).getUri());
            } else if(data.getData()!=null) selectedFiles.add(data.getData());
            if(selectedFiles.isEmpty()) return;
            Intent save = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            save.setType("application/zip"); save.putExtra(Intent.EXTRA_TITLE,"Nova_Archive.zip");
            save.addCategory(Intent.CATEGORY_OPENABLE); startActivityForResult(save,SAVE_ZIP);
        } else if(requestCode == SAVE_ZIP) {
            compress(data.getData());
        } else if(requestCode == PICK_ZIP) {
            zipToExtract=data.getData();
            Intent folder = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
            startActivityForResult(folder,PICK_FOLDER);
        } else if(requestCode == PICK_FOLDER) {
            extract(zipToExtract,data.getData());
        }
    }

    private String displayName(Uri uri) {
        String name="file";
        try(Cursor c=getContentResolver().query(uri,null,null,null,null)) {
            if(c!=null && c.moveToFirst()) {
                int ix=c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if(ix>=0) name=c.getString(ix);
            }
        } catch(Exception ignored) {}
        return name==null?"file":name;
    }
    private void compress(Uri destination) {
        try(OutputStream out=getContentResolver().openOutputStream(destination);
            ZipOutputStream zip=new ZipOutputStream(out)) {
            byte[] buf=new byte[8192];
            for(Uri u:selectedFiles) {
                zip.putNextEntry(new ZipEntry(displayName(u)));
                try(InputStream in=getContentResolver().openInputStream(u)) {
                    if(in!=null) { int n; while((n=in.read(buf))>0) zip.write(buf,0,n); }
                }
                zip.closeEntry();
            }
            zip.finish(); status.setText("✓ تم إنشاء ملف ZIP بنجاح");
            toast("تم ضغط الملفات بنجاح");
        } catch(Exception e) { status.setText("تعذّر ضغط الملفات"); toast("حدث خطأ أثناء الضغط"); }
    }

    private void extract(Uri source, Uri tree) {
        try(InputStream raw=getContentResolver().openInputStream(source);
            ZipInputStream zip=new ZipInputStream(raw)) {
            byte[] buf=new byte[8192]; ZipEntry entry;
            while((entry=zip.getNextEntry())!=null) {
                String name=entry.getName();
                // Reject unsafe paths that could escape the selected folder.
                if(name.startsWith("/") || name.contains("..") || name.contains("\\")) {
                    zip.closeEntry(); continue;
                }
                String mime=name.endsWith("/") ? DocumentsContract.Document.MIME_TYPE_DIR : "application/octet-stream";
                Uri parent=tree;
                String[] parts=name.split("/");
                for(int k=0;k<parts.length;k++) {
                    if(parts[k].isEmpty()) continue;
                    boolean last=(k==parts.length-1);
                    if(entry.isDirectory() || !last) {
                        parent=findOrCreateDir(parent,parts[k]);
                    } else {
                        Uri file=DocumentsContract.createDocument(getContentResolver(),parent,mime,parts[k]);
                        try(OutputStream out=getContentResolver().openOutputStream(file)) {
                            int n; while((n=zip.read(buf))>0) out.write(buf,0,n);
                        }
                    }
                }
                zip.closeEntry();
            }
            status.setText("✓ اكتمل فك الضغط");
            toast("تم فك الضغط داخل المجلد المحدد");
        } catch(Exception e) { status.setText("تعذّر فك الملف"); toast("تأكد من صلاحية ملف ZIP والمجلد"); }
    }
    private Uri findOrCreateDir(Uri parent,String name) throws Exception {
        Uri children=DocumentsContract.buildChildDocumentsUriUsingTree(parent,
                DocumentsContract.getDocumentId(parent));
        try(Cursor c=getContentResolver().query(children,
                new String[]{DocumentsContract.Document.COLUMN_DOCUMENT_ID,DocumentsContract.Document.COLUMN_DISPLAY_NAME,DocumentsContract.Document.COLUMN_MIME_TYPE},
                null,null,null)) {
            if(c!=null) while(c.moveToNext()) {
                if(name.equals(c.getString(1)) &&
                    DocumentsContract.Document.MIME_TYPE_DIR.equals(c.getString(2)))
                    return DocumentsContract.buildDocumentUriUsingTree(parent,c.getString(0));
            }
        }
        return DocumentsContract.createDocument(getContentResolver(),parent,
                DocumentsContract.Document.MIME_TYPE_DIR,name);
    }
    private void about() {
        new android.app.AlertDialog.Builder(this).setTitle("✦ Nova Files")
          .setMessage("أدوات بسيطة وأنيقة لضغط الملفات وفك ضغطها.\n\nالإصدار 1.0\nصُنع ليكون خفيفاً وسهل الاستخدام.")
          .setPositiveButton("حسناً",null).show();
    }
    private void toast(String s) { Toast.makeText(this,s,Toast.LENGTH_LONG).show(); }
}