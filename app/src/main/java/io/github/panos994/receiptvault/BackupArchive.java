package io.github.panos994.receiptvault;

import android.content.Context;
import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * Export / import of all receipts and their photos as one ZIP file:
 * <pre>
 *   receipts.json      {"format": 1, "receipts": [ ... ]}
 *   images/NAME.jpg    one entry per photo
 * </pre>
 * Every method does disk I/O: call it off the main thread.
 */
public final class BackupArchive {

    private static final String JSON_ENTRY = "receipts.json";
    private static final String IMAGE_PREFIX = "images/";
    private static final int FORMAT = 1;
    private static final long MAX_JSON_BYTES = 20L * 1024 * 1024;

    public static final class ImportResult {
        public final int imported;
        public final int skipped;

        ImportResult(int imported, int skipped) {
            this.imported = imported;
            this.skipped = skipped;
        }
    }

    private BackupArchive() {}

    /** Writes every receipt to the ZIP at {@code target}; returns how many. */
    public static int export(Context context, Uri target) throws IOException, JSONException {
        List<Receipt> all = AppDatabase.get(context).receiptDao().getAll();

        JSONArray items = new JSONArray();
        for (Receipt r : all) {
            items.put(toJson(r));
        }
        JSONObject root = new JSONObject();
        root.put("format", FORMAT);
        root.put("receipts", items);

        try (OutputStream raw = context.getContentResolver().openOutputStream(target)) {
            if (raw == null) throw new IOException("Cannot open " + target);
            try (ZipOutputStream zip = new ZipOutputStream(raw)) {
                zip.putNextEntry(new ZipEntry(JSON_ENTRY));
                zip.write(root.toString(2).getBytes(StandardCharsets.UTF_8));
                zip.closeEntry();

                for (Receipt r : all) {
                    if (r.imagePath == null) continue;
                    File img = ReceiptImages.file(context, r.imagePath);
                    if (!img.isFile()) continue;
                    zip.putNextEntry(new ZipEntry(IMAGE_PREFIX + r.imagePath));
                    try (InputStream in = new FileInputStream(img)) {
                        copy(in, zip);
                    }
                    zip.closeEntry();
                }
            }
        }
        return all.size();
    }

    /**
     * Adds the receipts in the ZIP at {@code source} to the ones already on the phone.
     * A receipt identical to one already there is skipped, so importing twice is harmless.
     */
    public static ImportResult importFrom(Context context, Uri source)
            throws IOException, JSONException {
        File staging = new File(context.getCacheDir(), "import");
        deleteRecursive(staging);
        if (!staging.mkdirs()) throw new IOException("Cannot create " + staging);

        try {
            String json = null;
            try (InputStream raw = context.getContentResolver().openInputStream(source)) {
                if (raw == null) throw new IOException("Cannot open " + source);
                try (ZipInputStream zip = new ZipInputStream(raw)) {
                    ZipEntry entry;
                    while ((entry = zip.getNextEntry()) != null) {
                        String name = entry.getName();
                        if (JSON_ENTRY.equals(name)) {
                            json = readText(zip);
                        } else if (name.startsWith(IMAGE_PREFIX)) {
                            String file = name.substring(IMAGE_PREFIX.length());
                            if (isSafeFileName(file)) {
                                try (OutputStream out =
                                             new FileOutputStream(new File(staging, file))) {
                                    copy(zip, out);
                                }
                            }
                        }
                        zip.closeEntry();
                    }
                }
            }
            if (json == null) throw new JSONException("No " + JSON_ENTRY + " in archive");

            JSONObject root = new JSONObject(json);
            if (root.optInt("format", -1) != FORMAT) {
                throw new JSONException("Unsupported backup format");
            }
            JSONArray items = root.getJSONArray("receipts");

            ReceiptDao dao = AppDatabase.get(context).receiptDao();
            Set<String> existing = new HashSet<>();
            for (Receipt r : dao.getAll()) {
                existing.add(identity(r));
            }

            int imported = 0;
            int skipped = 0;
            for (int i = 0; i < items.length(); i++) {
                Receipt r = fromJson(items.getJSONObject(i));
                if (!existing.add(identity(r))) {
                    skipped++;
                    continue;
                }
                r.imagePath = adoptImage(context, staging, r.imagePath, i);
                dao.insert(r);
                imported++;
            }
            return new ImportResult(imported, skipped);
        } finally {
            deleteRecursive(staging);
        }
    }

    /** Moves the staged photo into the receipts folder under a fresh name. */
    private static String adoptImage(Context context, File staging, String name, int index)
            throws IOException {
        if (name == null || !isSafeFileName(name)) return null;
        File staged = new File(staging, name);
        if (!staged.isFile()) return null;

        String fresh = "receipt_import_" + System.currentTimeMillis() + "_" + index + ".jpg";
        File target = ReceiptImages.file(context, fresh);
        try (InputStream in = new FileInputStream(staged);
             OutputStream out = new FileOutputStream(target)) {
            copy(in, out);
        }
        return fresh;
    }

    private static JSONObject toJson(Receipt r) throws JSONException {
        JSONObject o = new JSONObject();
        o.put("storeName", r.storeName);
        o.put("amountCents", r.amountCents);
        o.put("category", r.category);
        o.put("purchaseDate", r.purchaseDate);
        o.put("warrantyMonths", r.warrantyMonths);
        o.put("imagePath", r.imagePath == null ? JSONObject.NULL : r.imagePath);
        o.put("notes", r.notes == null ? JSONObject.NULL : r.notes);
        o.put("reminderSent", r.reminderSent);
        return o;
    }

    private static Receipt fromJson(JSONObject o) throws JSONException {
        Receipt r = new Receipt();
        r.storeName = o.getString("storeName");
        r.amountCents = o.getLong("amountCents");
        r.category = o.getString("category");
        r.purchaseDate = o.getLong("purchaseDate");
        r.warrantyMonths = Math.max(0, o.optInt("warrantyMonths", 0));
        r.imagePath = o.isNull("imagePath") ? null : o.optString("imagePath", null);
        r.notes = o.isNull("notes") ? null : o.optString("notes", null);
        r.reminderSent = o.optBoolean("reminderSent", false);
        return r;
    }

    private static String identity(Receipt r) {
        return r.storeName + '\u0000' + r.amountCents + '\u0000' + r.category
                + '\u0000' + r.purchaseDate + '\u0000' + r.warrantyMonths;
    }

    /** A plain file name: no folders, no "..", so a crafted ZIP cannot write elsewhere. */
    private static boolean isSafeFileName(String name) {
        return !name.isEmpty() && !name.contains("/") && !name.contains("\\")
                && !name.equals(".") && !name.equals("..");
    }

    private static String readText(InputStream in) throws IOException {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        byte[] chunk = new byte[8192];
        int n;
        long total = 0;
        while ((n = in.read(chunk)) != -1) {
            total += n;
            if (total > MAX_JSON_BYTES) throw new IOException("receipts.json too large");
            buf.write(chunk, 0, n);
        }
        return buf.toString(StandardCharsets.UTF_8.name());
    }

    private static void copy(InputStream in, OutputStream out) throws IOException {
        byte[] chunk = new byte[8192];
        int n;
        while ((n = in.read(chunk)) != -1) {
            out.write(chunk, 0, n);
        }
    }

    private static void deleteRecursive(File f) {
        File[] children = f.listFiles();
        if (children != null) {
            for (File c : children) deleteRecursive(c);
        }
        f.delete();
    }
}
