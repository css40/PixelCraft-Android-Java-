package com.pixelcraft.app.model;

import java.util.List;

/**
 * Un ejercicio de completar: el jugador ESCRIBE lo que va en el hueco "___".
 * Las opciones sirven como pista (se pueden tocar o ignorar).
 *
 * @param instruction texto que explica qué hay que hacer
 * @param code        código con "___" donde va la respuesta (un solo hueco)
 * @param answer      respuesta correcta; se pueden aceptar varias separadas por "|"
 * @param options     pistas disponibles (incluye la correcta)
 * @param explanation explicación que se muestra al responder
 */
public record Exercise(String instruction, String code, String answer,
                       List<String> options, String explanation) {

    /** La respuesta que se muestra al jugador (la primera si hay varias). */
    public String displayAnswer() {
        return answer.split("\\|")[0];
    }

    /** Compara lo escrito ignorando espacios y, si hace falta, mayúsculas. */
    public boolean matches(String typed, boolean caseSensitive) {
        if (typed == null) return false;
        String t = typed.replaceAll("\\s+", "");
        if (t.isEmpty()) return false;
        for (String accepted : answer.split("\\|")) {
            String a = accepted.replaceAll("\\s+", "");
            if (caseSensitive ? a.equals(t) : a.equalsIgnoreCase(t)) return true;
        }
        return false;
    }
}
