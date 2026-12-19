package com.dctimer.glow;

import android.annotation.TargetApi;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/** Persists the cropped icon and offers a launcher-pinned shortcut with it. */
public final class GlowIconManager {
    private static final String ICON_FILE = "glow_custom_icon.png";
    private static final String SHORTCUT_ID = "glow_custom_icon";

    private GlowIconManager() {
    }

    public static File iconFile(Context context) {
        String group=context.getSharedPreferences("dctimer",Context.MODE_PRIVATE).getString(GlowPresetTransfer.ICON_GROUP,"");
        if (group.matches("[0-9a-f-]{36}")) {
            File imported=GlowPresetTransfer.iconFile(context,group);
            if (imported.getParentFile().isDirectory()) return imported;
        }
        return new File(context.getFilesDir(), ICON_FILE);
    }

    public static boolean save(Context context, Bitmap bitmap) {
        if (bitmap == null) return false;
        File target = iconFile(context);
        File temp = new File(context.getFilesDir(), ICON_FILE + ".tmp");
        try (FileOutputStream out = new FileOutputStream(temp)) {
            if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) return false;
            out.flush();
        } catch (IOException e) {
            temp.delete();
            return false;
        }
        if (target.exists() && !target.delete()) {
            temp.delete();
            return false;
        }
        if (!temp.renameTo(target)) {
            // Some filesystems refuse rename over an existing file; copy fallback.
            try (FileOutputStream out = new FileOutputStream(target)) {
                byte[] bytes = new byte[8192];
                try (java.io.FileInputStream in = new java.io.FileInputStream(temp)) {
                    int read;
                    while ((read = in.read(bytes)) > 0) out.write(bytes, 0, read);
                }
            } catch (IOException e) {
                temp.delete();
                return false;
            }
            temp.delete();
        }
        return target.exists() && target.length() > 0;
    }

    public static Bitmap load(Context context) {
        File file = iconFile(context);
        if (!file.exists()) return null;
        try {
            return BitmapFactory.decodeFile(file.getAbsolutePath());
        } catch (OutOfMemoryError error) {
            return null;
        }
    }

    public static void clear(Context context) {
        File file = iconFile(context);
        if (file.exists()) file.delete();
        context.getSharedPreferences("dctimer",Context.MODE_PRIVATE).edit().remove(GlowPresetTransfer.ICON_GROUP).apply();
        File original=new File(context.getFilesDir(),ICON_FILE);
        if (!file.equals(original)) original.delete();
    }

    /**
     * Android does not allow a regular app to overwrite its package icon at
     * runtime. A pinned launcher shortcut is the supported way to place a
     * user-provided bitmap on the home screen with the real launcher mask.
     */
    @TargetApi(Build.VERSION_CODES.O)
    public static boolean requestPinShortcut(Activity activity, Bitmap bitmap, String label) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || bitmap == null) return false;
        try {
            return Api26Impl.pin(activity, bitmap, label);
        } catch (Exception | LinkageError ignored) {
            return false;
        }
    }

    /**
     * Kept in a separate nested class so Android 4.x–7.x never load the
     * API 26 ShortcutManager/Icon types while verifying GlowIconManager.
     */
    @TargetApi(Build.VERSION_CODES.O)
    private static final class Api26Impl {
        static boolean pin(Activity activity, Bitmap bitmap, String label) {
            ShortcutManager manager = activity.getSystemService(ShortcutManager.class);
            if (manager == null || !manager.isRequestPinShortcutSupported()) return false;
            Intent launch = new Intent(activity, activity.getClass());
            launch.setAction(Intent.ACTION_MAIN);
            launch.addCategory(Intent.CATEGORY_LAUNCHER);
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            ShortcutInfo shortcut = new ShortcutInfo.Builder(activity, SHORTCUT_ID)
                    .setShortLabel(label)
                    .setLongLabel(label)
                    .setIcon(Icon.createWithBitmap(bitmap))
                    .setIntent(launch)
                    .build();
            return manager.requestPinShortcut(shortcut, null);
        }
    }
}
