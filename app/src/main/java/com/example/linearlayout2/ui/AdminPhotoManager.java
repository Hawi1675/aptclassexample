package com.example.linearlayout2.ui;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.activity.ComponentActivity;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import com.example.linearlayout2.R;
import com.google.firebase.auth.FirebaseAuth;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.Executors;
import com.example.linearlayout2.BuildConfig;

public final class AdminPhotoManager {
    private static final String ADMIN = "wenwahawi@gmail.com";
    private static ImageView active;
    private static ActivityResultLauncher<String[]> pickerLauncher;
    private AdminPhotoManager() { }

    public static void showEditor(ComponentActivity activity, View root) {
        if (!isAdmin()) { Toast.makeText(activity, "Admin access required", Toast.LENGTH_SHORT).show(); return; }
        java.util.ArrayList<ImageView> images = new java.util.ArrayList<>(); collect(root, images);
        String[] names = new String[images.size()]; for (int i=0;i<images.size();i++) names[i] = String.valueOf(images.get(i).getContentDescription());
        new android.app.AlertDialog.Builder(activity).setTitle("Edit app icons").setItems(names,(d,which)->{active=images.get(which);if(pickerLauncher!=null)pickerLauncher.launch(new String[]{"image/*"});}).setNegativeButton("Cancel",null).show();
    }

    private static void collect(View view, java.util.List<ImageView> result) { if(view instanceof ImageView && view.getContentDescription()!=null) result.add((ImageView)view); if(view instanceof ViewGroup){ViewGroup g=(ViewGroup)view;for(int i=0;i<g.getChildCount();i++)collect(g.getChildAt(i),result);} }

    public static void attach(ComponentActivity activity, View root) {
        ActivityResultLauncher<String[]> picker = activity.registerForActivityResult(
                new ActivityResultContracts.OpenDocument(), uri -> {
                    if (uri != null && active != null) upload(activity, active, uri);
                });
        pickerLauncher = picker;
        walk(activity, root, picker);
    }

    private static boolean isAdmin() {
        return FirebaseAuth.getInstance().getCurrentUser() != null
                && ADMIN.equalsIgnoreCase(FirebaseAuth.getInstance().getCurrentUser().getEmail());
    }

    private static void walk(ComponentActivity activity, View view, ActivityResultLauncher<String[]> picker) {
        if (view instanceof ImageView) {
            ImageView image = (ImageView) view;
            String path = path(activity, image);
            load(image, path);
            if (isAdmin()) image.setOnClickListener(v -> {
                active = image;
                picker.launch(new String[]{"image/*"});
            });
            if (isAdmin()) image.setOnLongClickListener(v -> {
                active = image;
                new android.app.AlertDialog.Builder(activity)
                        .setItems(new String[]{"Replace icon", "Delete icon"}, (dialog, which) -> {
                            if (which == 0) picker.launch(new String[]{"image/*"});
                            else delete(activity, image, path);
                        }).show();
                return true;
            });
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) walk(activity, group.getChildAt(i), picker);
        }
    }

    private static void upload(ComponentActivity activity, ImageView image, Uri uri) {
        Executors.newSingleThreadExecutor().execute(() -> {
            try (InputStream input = activity.getContentResolver().openInputStream(uri)) {
                byte[] bytes = readAll(input); String key = path(activity, image);
                HttpURLConnection c = connection("/storage/v1/object/icons/" + key, "PUT");
                c.setRequestProperty("Content-Type", "image/jpeg"); c.setDoOutput(true);
                try (OutputStream out = c.getOutputStream()) { out.write(bytes); }
                int code = c.getResponseCode();
                activity.runOnUiThread(() -> { if(code >= 200 && code < 300){image.setImageURI(uri);Toast.makeText(activity,"Icon updated for everyone",Toast.LENGTH_SHORT).show();}else Toast.makeText(activity,"Icon upload failed ("+code+")",Toast.LENGTH_LONG).show(); });
            } catch (Exception e) { activity.runOnUiThread(() -> Toast.makeText(activity,"Icon upload failed: "+e.getMessage(),Toast.LENGTH_LONG).show()); }
        });
    }

    private static void load(ImageView image, String path) {
        String playerName = image.getContext() instanceof android.app.Activity
                ? ((android.app.Activity) image.getContext()).getIntent().getStringExtra("PLAYER_NAME") : null;
        if (playerName != null && playerName.trim().equalsIgnoreCase("Moses Gichana")) {
            image.setImageResource(R.drawable.moses_gichana_profile);
        }
        if (playerName != null && playerName.trim().equalsIgnoreCase("Elton Minene")) {
            image.setImageResource(R.drawable.elton_minene_profile);
        }
        if (playerName != null && playerName.trim().equalsIgnoreCase("George Kamanu")) {
            image.setImageResource(R.drawable.george_kamanu_profile);
        }
        if (playerName != null && playerName.trim().equalsIgnoreCase("Vitumbiko Mponela")) {
            image.setImageResource(R.drawable.vitumbiko_mponela_profile);
        }
        Executors.newSingleThreadExecutor().execute(() -> { try { HttpURLConnection c=connection("/storage/v1/object/public/icons/"+path,"GET"); if(c.getResponseCode()==200){byte[] bytes=readAll(c.getInputStream()); image.post(() -> image.setImageBitmap(BitmapFactory.decodeByteArray(bytes,0,bytes.length)));} } catch(Exception ignored){} });
    }

    private static void delete(ComponentActivity activity, ImageView image, String path) {
        Executors.newSingleThreadExecutor().execute(() -> { try { HttpURLConnection c=connection("/storage/v1/object/icons/"+path,"DELETE"); int code=c.getResponseCode(); activity.runOnUiThread(() -> {if(code>=200&&code<300)image.setImageResource(R.drawable.ic_launcher_foreground);else Toast.makeText(activity,"Icon delete failed ("+code+")",Toast.LENGTH_LONG).show();}); } catch(Exception e){activity.runOnUiThread(() -> Toast.makeText(activity,"Icon delete failed: "+e.getMessage(),Toast.LENGTH_LONG).show());} });
    }

    private static HttpURLConnection connection(String suffix, String method) throws Exception { HttpURLConnection c=(HttpURLConnection)new URL(BuildConfig.SUPABASE_URL+suffix).openConnection(); c.setRequestMethod(method); c.setRequestProperty("apikey",BuildConfig.SUPABASE_KEY); c.setRequestProperty("Authorization","Bearer "+BuildConfig.SUPABASE_KEY); return c; }
    private static byte[] readAll(InputStream in) throws Exception { java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream(); byte[] b=new byte[8192]; int n; while((n=in.read(b))!=-1)out.write(b,0,n); return out.toByteArray(); }

    private static String path(ComponentActivity activity, ImageView image) {
        String sport = activity.getIntent().getStringExtra("EXTRA_SPORT_NAME");
        if (sport == null) sport = activity.getIntent().getStringExtra("SPORT_NAME");
        if (sport == null) sport = "General";
        String gender = activity.getIntent().getStringExtra("EXTRA_GENDER");
        if (gender == null) gender = activity.getIntent().getStringExtra("GENDER");
        if (gender == null) gender = "All";
        String player = activity.getIntent().getStringExtra("PLAYER_ID");
        if (player == null) player = "Screen";
        String imageName = image.getContentDescription() == null ? null : image.getContentDescription().toString();
        if (imageName == null || imageName.trim().isEmpty()) {
            try { imageName = activity.getResources().getResourceEntryName(image.getId()); }
            catch (Exception ignored) { imageName = "image_" + image.getId(); }
        }
        return safe(activity.getClass().getSimpleName() + "_" + sport + "_" + gender + "_" + player + "_" + imageName) + ".png";
    }

    private static String safe(String value) { return value.replaceAll("[^A-Za-z0-9_-]", "_"); }
}
