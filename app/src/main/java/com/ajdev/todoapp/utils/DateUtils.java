package com.ajdev.todoapp.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Utilidades de fecha/hora para mostrar timestamps legibles.
 */
public class DateUtils {

    private static final SimpleDateFormat FMT_FULL =
        new SimpleDateFormat("dd MMM yyyy, HH:mm", new Locale("es", "BO"));

    private static final SimpleDateFormat FMT_DAY =
        new SimpleDateFormat("dd MMM", new Locale("es", "BO"));

    /** Devuelve "Hoy, HH:mm" / "Ayer, HH:mm" / "dd MMM yyyy, HH:mm" */
    public static String formatRelative(long timestamp) {
        if (timestamp == 0) return "";

        long now   = System.currentTimeMillis();
        long delta = now - timestamp;
        long DAY   = 86_400_000L;

        SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm", Locale.getDefault());
        String time = timeFmt.format(new Date(timestamp));

        if (delta < DAY) {
            return "Hoy, " + time;
        } else if (delta < 2 * DAY) {
            return "Ayer, " + time;
        } else {
            return FMT_FULL.format(new Date(timestamp));
        }
    }

    /** Formato largo: "10 jun 2025, 09:00" */
    public static String formatFull(long timestamp) {
        if (timestamp == 0) return "";
        return FMT_FULL.format(new Date(timestamp));
    }
}
