package com.pixelcraft.app.ui;

import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;

import com.pixelcraft.app.model.Language;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** Colorea el código del ejercicio y dibuja el hueco con lo que va escribiendo el jugador. */
final class CodeHighlighter {
    private CodeHighlighter() {}

    static final int NEUTRAL = 0, CORRECT = 1, WRONG = 2;

    private static final Set<String> KEYWORDS = new HashSet<>(Arrays.asList(
            "def", "class", "for", "while", "if", "else", "elif", "return", "import", "from", "in",
            "and", "or", "not", "break", "continue", "pass", "public", "private", "static", "void",
            "int", "double", "float", "char", "boolean", "String", "new", "this", "extends",
            "final", "const", "let", "var", "function", "true", "false", "null", "None", "True",
            "False", "struct", "switch", "case", "default", "do", "foreach", "string", "using",
            "namespace", "delete", "std",
            "fn", "mut", "impl", "match", "loop", "fun", "val", "when", "open", "override",
            "library", "require"));

    private static final Set<String> SQL_KEYWORDS = new HashSet<>(Arrays.asList(
            "SELECT", "FROM", "WHERE", "AND", "OR", "NOT", "LIKE", "ORDER", "BY", "GROUP", "HAVING",
            "LIMIT", "DISTINCT", "ASC", "DESC", "INSERT", "INTO", "VALUES", "UPDATE", "SET", "DELETE",
            "JOIN", "INNER", "LEFT", "RIGHT", "ON", "AS", "NULL", "COUNT", "SUM", "AVG", "MIN", "MAX",
            "CREATE", "TABLE", "DROP", "ALTER"));

    private static final String[] COMMENT_MARKERS = {"#", "//", "--", "/*"};

    /**
     * @param code    código con "___" en el hueco
     * @param typed   lo que lleva escrito el jugador ("" si nada)
     * @param answer  respuesta correcta (para saber si el hueco es un marcador de comentario)
     * @param state   NEUTRAL, CORRECT o WRONG
     */
    static SpannableStringBuilder build(String code, Language lang, String typed, String answer, int state) {
        SpannableStringBuilder out = new SpannableStringBuilder();
        int slot = code.indexOf("___");
        if (slot < 0) {
            highlight(out, code, lang, new char[1], false);
            return out;
        }
        String before = code.substring(0, slot);
        String after = code.substring(slot + 3);

        char[] quote = new char[1]; // comillas abiertas, se arrastran por encima del hueco
        highlight(out, before, lang, quote, false);

        // el hueco
        boolean empty = typed.isEmpty();
        String shown = empty ? "____" : typed;
        int fg, bg;
        if (state == CORRECT) { fg = Theme.GREEN; bg = Theme.GREEN_BG; }
        else if (state == WRONG) { fg = Theme.RED; bg = Theme.RED_BG; }
        else { fg = empty ? Theme.BLUE_DARK : Theme.BLUE; bg = Theme.BLUE_BG; }
        int start = out.length();
        out.append(shown);
        out.setSpan(new ForegroundColorSpan(fg), start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        out.setSpan(new BackgroundColorSpan(bg), start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        out.setSpan(new StyleSpan(Typeface.BOLD), start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        // si el hueco es el "#" o "//" de un comentario, lo que sigue en la línea es comentario
        boolean commentSlot = false;
        String lineBefore = before.substring(before.lastIndexOf('\n') + 1);
        if (lineBefore.trim().isEmpty()) {
            for (String m : COMMENT_MARKERS) if (answer.split("\\|")[0].equals(m)) commentSlot = true;
        }
        highlight(out, after, lang, quote, commentSlot);
        return out;
    }

    private static void highlight(SpannableStringBuilder out, String text, Language lang,
                                  char[] quote, boolean firstLineIsComment) {
        boolean html = lang == Language.HTML;
        String[] lines = text.split("\n", -1);
        for (int li = 0; li < lines.length; li++) {
            if (li > 0) { out.append('\n'); quote[0] = 0; }
            String line = lines[li];
            if (li == 0 && firstLineIsComment) {
                add(out, line, Theme.TEXT_DIM);
                continue;
            }
            int i = 0, n = line.length();
            while (i < n) {
                char c = line.charAt(i);
                if (quote[0] != 0) {
                    int j = i;
                    while (j < n && line.charAt(j) != quote[0]) j++;
                    boolean closed = j < n;
                    if (closed) j++;
                    add(out, line.substring(i, j), Theme.C_STRING);
                    i = j;
                    if (closed) quote[0] = 0;
                } else if (c == '"' || c == '\'') {
                    quote[0] = c;
                    add(out, String.valueOf(c), Theme.C_STRING);
                    i++;
                } else if (!html && (line.startsWith("//", i)
                        || (c == '#' && (lang == Language.PYTHON || lang == Language.R) && i == 0)
                        || (lang == Language.SQL && line.startsWith("--", i)))) {
                    add(out, line.substring(i), Theme.TEXT_DIM);
                    i = n;
                } else if (html && "<>/=!".indexOf(c) >= 0) {
                    add(out, String.valueOf(c), Theme.C_TAG);
                    i++;
                } else if (Character.isDigit(c)) {
                    int j = i;
                    while (j < n && (Character.isDigit(line.charAt(j)) || line.charAt(j) == '.')) j++;
                    add(out, line.substring(i, j), Theme.C_NUMBER);
                    i = j;
                } else if (Character.isLetter(c) || c == '_') {
                    int j = i;
                    while (j < n && (Character.isLetterOrDigit(line.charAt(j)) || line.charAt(j) == '_')) j++;
                    String word = line.substring(i, j);
                    boolean kw = !html && (lang == Language.SQL
                            ? SQL_KEYWORDS.contains(word.toUpperCase())
                            : KEYWORDS.contains(word));
                    add(out, word, kw ? Theme.C_KEYWORD : Theme.TEXT);
                    i = j;
                } else {
                    add(out, String.valueOf(c), Theme.TEXT);
                    i++;
                }
            }
        }
    }

    private static void add(SpannableStringBuilder out, String s, int color) {
        if (s.isEmpty()) return;
        int start = out.length();
        out.append(s);
        out.setSpan(new ForegroundColorSpan(color), start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    }
}
