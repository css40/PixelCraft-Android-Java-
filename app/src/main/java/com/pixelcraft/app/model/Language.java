package com.pixelcraft.app.model;


/** Los lenguajes de PixelCraft, cada uno con su color apagado (estilo pixel-art). */
public enum Language {
    PYTHON("Python", "Py", "Fácil de leer, ideal para empezar a programar.",
            0xFF5AA2D6, 0xFF3A6F99, true, "py"),
    JAVA("Java", "Jv", "Orientado a objetos, presente en miles de apps.",
            0xFFDC9150, 0xFF9C5E2B, true, "java"),
    CPP("C++", "C++", "Potencia y control total sobre la máquina.",
            0xFFA882D2, 0xFF74529B, true, "cpp"),
    C("C", "C", "El clásico que vive debajo de casi todo.",
            0xFF4FB5A8, 0xFF2F7F75, true, "c"),
    HTML("HTML", "</>", "La estructura de todas las páginas web.",
            0xFFE0775A, 0xFFA0452B, false, "html"),
    CSS("CSS", "{}", "El color y el diseño de la web.",
            0xFFD66E9F, 0xFF98406A, false, "css"),
    JAVASCRIPT("JavaScript", "JS", "Hace que las páginas web cobren vida.",
            0xFFD9BC4E, 0xFF9A832A, true, "js"),
    CSHARP("C#", "C#", "Juegos y aplicaciones con .NET.",
            0xFF6EBA6C, 0xFF468245, true, "cs"),
    SQL("SQL", "SQL", "Habla con las bases de datos y consulta tus datos.",
            0xFF7A9BB5, 0xFF4D6A82, false, "sql"),
    RUST("Rust", "Rs", "Rápido y seguro, sin recolector de basura.",
            0xFFB5694A, 0xFF7A4129, true, "rs"),
    R("R", "R", "Estadística y análisis de datos con gráficos.",
            0xFF6F7FD6, 0xFF45529A, true, "r"),
    KOTLIN("Kotlin", "Kt", "Moderno y conciso, el lenguaje de Android.",
            0xFFB070C0, 0xFF7A4488, true, "kt");

    private final String displayName;
    private final String badge;
    private final String tagline;
    private final int color;
    private final int dark;
    private final boolean caseSensitive;
    private final String extension;

    Language(String displayName, String badge, String tagline, int color, int dark,
             boolean caseSensitive, String extension) {
        this.displayName = displayName;
        this.badge = badge;
        this.tagline = tagline;
        this.color = color;
        this.dark = dark;
        this.caseSensitive = caseSensitive;
        this.extension = extension;
    }

    public String displayName() { return displayName; }
    public String badge() { return badge; }
    public String tagline() { return tagline; }
    public int color() { return color; }
    public int dark() { return dark; }
    /** En HTML, CSS y SQL no importan las mayúsculas; en los demás sí. */
    public boolean caseSensitive() { return caseSensitive; }
    /** Extensión del archivo que se muestra en la ventana de código. */
    public String extension() { return extension; }
}
