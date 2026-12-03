package com.pixelcraft.app.game;

import com.pixelcraft.app.model.Language;
import com.pixelcraft.app.model.Level;

import java.util.List;

/** Las medallas del juego y la condición para ganar cada una. */
public enum Medal {
    FIRST_LEVEL("Primer paso", "Completa tu primer nivel.", 0xFF7FC783),
    LEVELS_10("Constante", "Completa 10 niveles.", 0xFF62AEE0),
    LEVELS_25("Imparable", "Completa 25 niveles.", 0xFFEBC25E),
    STREAK_3("En racha", "Juega 3 días seguidos.", 0xFFE39A55),
    STREAK_7("Una semana", "Juega 7 días seguidos.", 0xFFE39A55),
    STREAK_30("Leyenda", "Juega 30 días seguidos.", 0xFFE8736E),
    XP_100("Aprendiz", "Gana 100 XP.", 0xFF62AEE0),
    XP_500("Veterano", "Gana 500 XP.", 0xFFEBC25E),
    PERFECT("Perfecto", "Termina un nivel con 3 estrellas.", 0xFFEBC25E),
    PERFECT_10("Sin errores", "Termina 10 niveles con 3 estrellas.", 0xFFEBC25E),
    POLYGLOT("Políglota", "Completa un nivel en 3 lenguajes distintos.", 0xFFB070C0),
    MASTER("Maestro", "Completa todos los niveles de un lenguaje.", 0xFF7FC783);

    private final String title;
    private final String description;
    private final int color;

    Medal(String title, String description, int color) {
        this.title = title;
        this.description = description;
        this.color = color;
    }

    public String title() { return title; }
    public String description() { return description; }
    public int color() { return color; }

    public boolean unlocked(GameState gs, List<Level> levels) {
        switch (this) {
            case FIRST_LEVEL: return gs.totalCompletedLevels() >= 1;
            case LEVELS_10: return gs.totalCompletedLevels() >= 10;
            case LEVELS_25: return gs.totalCompletedLevels() >= 25;
            case STREAK_3: return gs.getBestStreak() >= 3;
            case STREAK_7: return gs.getBestStreak() >= 7;
            case STREAK_30: return gs.getBestStreak() >= 30;
            case XP_100: return gs.getXp() >= 100;
            case XP_500: return gs.getXp() >= 500;
            case PERFECT: return gs.perfectLevels() >= 1;
            case PERFECT_10: return gs.perfectLevels() >= 10;
            case POLYGLOT: return gs.languagesStarted() >= 3;
            case MASTER:
                for (Language lang : Language.values()) {
                    int total = 0;
                    for (Level l : levels) if (l.language() == lang) total++;
                    if (total > 0 && gs.completedLevels(lang) >= total) return true;
                }
                return false;
            default: return false;
        }
    }
}
