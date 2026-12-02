package model;

/**
 * Turns int cents into text and back (rules M5 and I1).
 * All money in the program is int cents. Only this class makes "$4.50" text.
 * It has only static methods, so we never create a Money object.
 */
public class Money {

    /** 450 -> "$4.50", 5 -> "$0.05". */
    public static String format(int cents) {
        if (cents < 0) {
            return "-" + format(-cents);
        }
        int dollars = cents / 100;   // whole dollars: 450 / 100 = 4
        int rest = cents % 100;      // cents left over: 450 % 100 = 50
        return "$" + dollars + "." + String.format("%02d", rest);   // %02d: 5 -> "05"
    }

    /**
     * "4", "4.5", "4.50" or "$4.50" -> 450.
     * A leading minus ("-0.10" or "-$0.10") is allowed, so that the model can
     * reply with its own rule message ("Price cannot be negative.", M6).
     * Anything else throws "Please enter a price like 4.50." (I1).
     */
    public static int parse(String text) {
        String error = "Please enter a price like 4.50.";
        if (text == null) {
            throw new IllegalArgumentException(error);
        }

        String t = text.trim();
        boolean negative = false;
        if (t.startsWith("-")) {
            negative = true;
            t = t.substring(1);
        }
        if (t.startsWith("$")) {
            t = t.substring(1);
        }

        // Split "4.50" into "4" and "50". With no dot, the cents are "00".
        String dollarText;
        String centText;
        int dot = t.indexOf(".");
        if (dot == -1) {
            dollarText = t;
            centText = "00";
        } else {
            dollarText = t.substring(0, dot);
            centText = t.substring(dot + 1);
        }

        // Dollars: 1 to 6 digits. Cents: 1 or 2 digits.
        if (dollarText.length() < 1 || dollarText.length() > 6 || !isAllDigits(dollarText)) {
            throw new IllegalArgumentException(error);
        }
        if (centText.length() < 1 || centText.length() > 2 || !isAllDigits(centText)) {
            throw new IllegalArgumentException(error);
        }
        if (centText.length() == 1) {
            centText = centText + "0";   // "4.5" means 4.50, not 4.05
        }

        int total = Integer.parseInt(dollarText) * 100 + Integer.parseInt(centText);
        if (negative) {
            return -total;
        }
        return total;
    }

    /** True if every character is 0-9. ("4.5" has a dot, so a second dot ends up here and fails.) */
    private static boolean isAllDigits(String text) {
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }
}
