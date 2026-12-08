package io.github.panos994.receiptvault;

import android.content.Context;

/**
 * Categories are stored in the database by a stable English key, so a change of
 * the phone's language never changes existing data. Only the label shown is translated.
 */
public final class Categories {

    private static final String[] KEYS = {"Electronics", "Home", "Clothing", "Food", "Other"};
    private static final int[] LABELS = {
            R.string.cat_electronics,
            R.string.cat_home,
            R.string.cat_clothing,
            R.string.cat_food,
            R.string.cat_other
    };

    private Categories() {}

    public static String[] labels(Context context) {
        String[] out = new String[LABELS.length];
        for (int i = 0; i < LABELS.length; i++) {
            out[i] = context.getString(LABELS[i]);
        }
        return out;
    }

    /** The translated label for a stored key; unknown keys are shown as they are. */
    public static String label(Context context, String key) {
        for (int i = 0; i < KEYS.length; i++) {
            if (KEYS[i].equals(key)) return context.getString(LABELS[i]);
        }
        return key;
    }

    /** The key to store for a label picked in the UI. */
    public static String keyForLabel(Context context, String label) {
        for (int i = 0; i < LABELS.length; i++) {
            if (context.getString(LABELS[i]).equals(label)) return KEYS[i];
        }
        return label;
    }
}
