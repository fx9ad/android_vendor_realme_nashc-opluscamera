package com.coloros.gallery3d;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;

public class Forward extends Activity {
    private static final String PHOTOS = "com.google.android.apps.photos";
    private static final String REVIEW = "com.android.camera.action.REVIEW";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent in = getIntent();
        Uri uri = in.getData();
        Log.i("GalleryShim", "in: " + in);
        if (uri != null) {
            String type = in.getType();
            if (type == null) {
                try {
                    type = getContentResolver().getType(uri);
                } catch (Exception ignored) {
                }
            }
            if (!tryStart(build(REVIEW, uri, type).setPackage(PHOTOS))
                    && !tryStart(build(Intent.ACTION_VIEW, uri, type).setPackage(PHOTOS))) {
                tryStart(build(Intent.ACTION_VIEW, uri, type));
            }
        }
        finish();
        overridePendingTransition(0, 0);
    }

    private static Intent build(String action, Uri uri, String type) {
        Intent out = new Intent(action);
        if (type != null) {
            out.setDataAndType(uri, type);
        } else {
            out.setData(uri);
        }
        return out;
    }

    private boolean tryStart(Intent i) {
        try {
            startActivity(i);
            Log.i("GalleryShim", "started " + i);
            return true;
        } catch (ActivityNotFoundException | SecurityException e) {
            Log.w("GalleryShim", "failed " + i + ": " + e);
            return false;
        }
    }
}
