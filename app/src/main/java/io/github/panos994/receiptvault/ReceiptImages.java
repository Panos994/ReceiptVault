package io.github.panos994.receiptvault;

import android.content.Context;

import java.io.File;

public final class ReceiptImages {

    private ReceiptImages() {}

    public static File dir(Context context) {
        File dir = new File(context.getFilesDir(), "receipts");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    public static File file(Context context, String name) {
        return new File(dir(context), name);
    }

    public static void delete(Context context, String name) {
        if (name == null) return;
        File f = file(context, name);
        if (f.exists()) {
            f.delete();
        }
    }
}
