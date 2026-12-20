package com.mahmoud.sawti;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;

public final class MediaStoreUtil {

    /** Saves a file into Music/صوتي and returns its content URI. */
    public static Uri saveToMusic(Context c, File src, String displayName, String mime) throws Exception {
        ContentResolver cr = c.getContentResolver();
        ContentValues v = new ContentValues();
        v.put(MediaStore.Audio.Media.DISPLAY_NAME, displayName);
        v.put(MediaStore.Audio.Media.MIME_TYPE, mime);
        v.put(MediaStore.Audio.Media.TITLE, displayName);
        Uri collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
        if (Build.VERSION.SDK_INT >= 29) {
            v.put(MediaStore.Audio.Media.RELATIVE_PATH, Environment.DIRECTORY_MUSIC + "/صوتي");
            v.put(MediaStore.Audio.Media.IS_PENDING, 1);
        } else {
            File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC), "صوتي");
            if (!dir.exists()) dir.mkdirs();
            v.put(MediaStore.Audio.Media.DATA, new File(dir, displayName).getAbsolutePath());
        }
        Uri uri = cr.insert(collection, v);
        if (uri == null) throw new Exception("مش قادر أحفظ في الموبايل");
        OutputStream os = cr.openOutputStream(uri);
        FileInputStream in = new FileInputStream(src);
        byte[] buf = new byte[16384];
        int n;
        while ((n = in.read(buf)) > 0) os.write(buf, 0, n);
        in.close();
        os.flush();
        os.close();
        if (Build.VERSION.SDK_INT >= 29) {
            ContentValues done = new ContentValues();
            done.put(MediaStore.Audio.Media.IS_PENDING, 0);
            cr.update(uri, done, null, null);
        }
        return uri;
    }
}
