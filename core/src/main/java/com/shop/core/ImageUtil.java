package com.shop.core;

import android.content.ContentResolver;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.net.Uri;
import android.util.Base64;

import androidx.exifinterface.media.ExifInterface;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Product photos are shrunk and stored as Base64 text inside Firestore, so the
 * free Firebase plan is enough (Cloud Storage needs the paid Blaze plan).
 */
public final class ImageUtil {
    private ImageUtil() {}

    /** Reads a photo from the gallery, fixes its rotation and shrinks it to maxSide pixels. */
    public static Bitmap load(ContentResolver cr, Uri uri, int maxSide) throws IOException {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        InputStream in1 = cr.openInputStream(uri);
        if (in1 == null) throw new IOException("Cannot open the image");
        try {
            BitmapFactory.decodeStream(in1, null, bounds);
        } finally {
            in1.close();
        }

        int sample = 1;
        int longest = Math.max(bounds.outWidth, bounds.outHeight);
        while (longest / (sample * 2) >= maxSide) sample *= 2;

        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sample;
        InputStream in2 = cr.openInputStream(uri);
        if (in2 == null) throw new IOException("Cannot open the image");
        Bitmap bmp;
        try {
            bmp = BitmapFactory.decodeStream(in2, null, opts);
        } finally {
            in2.close();
        }
        if (bmp == null) throw new IOException("This file is not a valid image");

        int rotation = 0;
        InputStream in3 = null;
        try {
            in3 = cr.openInputStream(uri);
            if (in3 != null) {
                ExifInterface exif = new ExifInterface(in3);
                int o = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
                if (o == ExifInterface.ORIENTATION_ROTATE_90) rotation = 90;
                else if (o == ExifInterface.ORIENTATION_ROTATE_180) rotation = 180;
                else if (o == ExifInterface.ORIENTATION_ROTATE_270) rotation = 270;
            }
        } catch (Exception ignored) {
            // no rotation info - keep the photo as it is
        } finally {
            if (in3 != null) {
                try {
                    in3.close();
                } catch (IOException ignored) {
                }
            }
        }

        float scale = Math.min(1f, (float) maxSide / Math.max(bmp.getWidth(), bmp.getHeight()));
        Matrix m = new Matrix();
        m.postScale(scale, scale);
        if (rotation != 0) m.postRotate(rotation);
        return Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), m, true);
    }

    public static Bitmap scaleTo(Bitmap src, int maxSide) {
        float scale = Math.min(1f, (float) maxSide / Math.max(src.getWidth(), src.getHeight()));
        if (scale >= 1f) return src;
        return Bitmap.createScaledBitmap(src, Math.round(src.getWidth() * scale),
                Math.round(src.getHeight() * scale), true);
    }

    public static String toBase64(Bitmap bmp, int quality) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        bmp.compress(Bitmap.CompressFormat.JPEG, quality, out);
        return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
    }

    public static Bitmap fromBase64(String b64) {
        if (b64 == null || b64.isEmpty()) return null;
        try {
            byte[] bytes = Base64.decode(b64, Base64.DEFAULT);
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
        } catch (Exception e) {
            return null;
        }
    }
}
