package io.github.panos994.receiptvault;

import java.text.DateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.TimeZone;

public final class WarrantyUtils {

    private WarrantyUtils() {}

    /** Η σημερινή τοπική ημερομηνία ως μεσάνυχτα UTC  */
    public static long todayUtcMillis() {
        return LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
    }

    public static LocalDate purchaseDay(long purchaseDate) {
        return Instant.ofEpochMilli(purchaseDate).atZone(ZoneOffset.UTC).toLocalDate();
    }

    /** Ημερομηνία λήξης εγγύησης, ή null αν δεν υπάρχει εγγύηση. */
    public static LocalDate expiryDay(Receipt r) {
        if (r.warrantyMonths <= 0) return null;
        return purchaseDay(r.purchaseDate).plusMonths(r.warrantyMonths);
    }

    /** Μέρες μέχρι τη λήξη (0 = λήγει σήμερα, αρνητικό = έχει λήξει). */
    public static long daysLeft(LocalDate expiry) {
        return ChronoUnit.DAYS.between(LocalDate.now(), expiry);
    }

    public static String formatDate(long utcMillis) {
        DateFormat f = DateFormat.getDateInstance();
        f.setTimeZone(TimeZone.getTimeZone("UTC"));
        return f.format(new Date(utcMillis));
    }

    public static String formatDay(LocalDate day) {
        return formatDate(day.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli());
    }
}
