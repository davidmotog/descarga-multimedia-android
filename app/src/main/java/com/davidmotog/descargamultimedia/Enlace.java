package com.davidmotog.descargamultimedia;

import java.net.URI;
import java.util.regex.*;

final class Enlace {
    private static final Pattern URL = Pattern.compile("(?i)https?://[^\\s<>\"\\p{Cntrl}]+");
    static String extraer(String texto) {
        if (texto == null) return "";
        Matcher m = URL.matcher(texto);
        while (m.find()) {
            String s = m.group();
            try {
                URI u = URI.create(s);
                if (u.getHost() != null && u.getUserInfo() == null) return s;
            } catch (IllegalArgumentException ignored) {}
        }
        return "";
    }
}
