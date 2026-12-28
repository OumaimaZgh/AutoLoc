package tn.esprit.autoloc;

public final class Utils {

    private Utils() {
        // classe utilitaire : ne pas instancier
    }

    public static boolean isNotEmpty(String str) {
        return str != null && !str.trim().isEmpty();
    }
}