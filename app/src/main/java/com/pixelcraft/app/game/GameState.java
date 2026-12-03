package com.pixelcraft.app.game;

import android.content.Context;
import android.content.SharedPreferences;

import com.pixelcraft.app.model.Language;
import com.pixelcraft.app.model.Level;

import java.util.HashSet;
import java.util.Set;
import java.util.TimeZone;

/**
 * Progreso global del jugador: XP, racha diaria y, por cada lenguaje,
 * los niveles desbloqueados y las estrellas. Se guarda en SharedPreferences.
 */
public class GameState {
    public static final int XP_PER_PLAYER_LEVEL = 100;

    private final SharedPreferences prefs;

    public GameState(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences("pixelcraft", Context.MODE_PRIVATE);
    }

    public void completeLevel(Level level, int earnedStars, int earnedXp) {
        Language lang = level.language();
        SharedPreferences.Editor e = prefs.edit();
        String sk = starKey(lang, level.number());
        e.putInt(sk, Math.max(prefs.getInt(sk, 0), earnedStars));
        String uk = "u." + lang.name();
        e.putInt(uk, Math.max(prefs.getInt(uk, 1), level.number() + 1));
        e.putInt("xp", getXp() + earnedXp);

        // racha: días seguidos con al menos un nivel completado
        long today = today();
        long last = prefs.getLong("lastDay", -10);
        int streak = prefs.getInt("streak", 0);
        if (last == today) {
            // ya contó hoy
        } else if (last == today - 1) {
            streak++;
        } else {
            streak = 1;
        }
        e.putInt("streak", streak);
        e.putInt("bestStreak", Math.max(prefs.getInt("bestStreak", 0), streak));
        e.putLong("lastDay", today);
        // días en que jugaste (para el calendario del perfil)
        Set<String> days = new HashSet<>(prefs.getStringSet("days", new HashSet<>()));
        days.add(String.valueOf(today));
        e.putStringSet("days", days);
        e.apply();
    }

    public int getXp() { return prefs.getInt("xp", 0); }

    /** Nivel del jugador (sube cada 100 XP). */
    public int getPlayerLevel() { return getXp() / XP_PER_PLAYER_LEVEL + 1; }

    /** XP dentro del nivel actual del jugador (0..99). */
    public int getXpInLevel() { return getXp() % XP_PER_PLAYER_LEVEL; }

    /** La racha se pierde si ayer no jugaste. */
    public int getStreak() {
        long last = prefs.getLong("lastDay", -10);
        return last >= today() - 1 ? prefs.getInt("streak", 0) : 0;
    }

    public boolean isHints() { return prefs.getBoolean("hints", true); }

    public void setHints(boolean hints) { prefs.edit().putBoolean("hints", hints).apply(); }

    /** Número del nivel más alto disponible en ese lenguaje (el primero siempre lo está). */
    public int unlockedLevel(Language lang) { return prefs.getInt("u." + lang.name(), 1); }

    public int starsFor(Language lang, int levelNumber) {
        return prefs.getInt(starKey(lang, levelNumber), 0);
    }

    /** Cuántos niveles de ese lenguaje ya tienen al menos una estrella. */
    public int completedLevels(Language lang) {
        int n = 0;
        for (java.util.Map.Entry<String, ?> e : prefs.getAll().entrySet()) {
            if (e.getKey().startsWith("s." + lang.name() + ".") && ((Integer) e.getValue()) > 0) n++;
        }
        return n;
    }

    public int totalStars(Language lang) {
        int sum = 0;
        for (java.util.Map.Entry<String, ?> e : prefs.getAll().entrySet()) {
            if (e.getKey().startsWith("s." + lang.name() + ".")) sum += (Integer) e.getValue();
        }
        return sum;
    }

    // ---------- perfil y medallas ----------

    public String getName() { return prefs.getString("name", "JUGADOR"); }

    public void setName(String name) {
        String n = name == null ? "" : name.trim();
        prefs.edit().putString("name", n.isEmpty() ? "JUGADOR" : n).apply();
    }

    /** La mejor racha que has tenido. */
    public int getBestStreak() { return Math.max(prefs.getInt("bestStreak", 0), getStreak()); }

    /** ¿Jugaste hace {@code daysAgo} días? (0 = hoy). */
    public boolean playedOn(int daysAgo) {
        return prefs.getStringSet("days", new HashSet<>()).contains(String.valueOf(today() - daysAgo));
    }

    /** Niveles con al menos una estrella, de todos los lenguajes. */
    public int totalCompletedLevels() { return countStars(1); }

    /** Niveles terminados con las 3 estrellas. */
    public int perfectLevels() { return countStars(3); }

    public int totalStars() {
        int sum = 0;
        for (java.util.Map.Entry<String, ?> e : prefs.getAll().entrySet()) {
            if (e.getKey().startsWith("s.")) sum += (Integer) e.getValue();
        }
        return sum;
    }

    /** En cuántos lenguajes ya completaste al menos un nivel. */
    public int languagesStarted() {
        int n = 0;
        for (Language l : Language.values()) if (completedLevels(l) > 0) n++;
        return n;
    }

    private int countStars(int min) {
        int n = 0;
        for (java.util.Map.Entry<String, ?> e : prefs.getAll().entrySet()) {
            if (e.getKey().startsWith("s.") && ((Integer) e.getValue()) >= min) n++;
        }
        return n;
    }

    public boolean hasProgress() { return getXp() > 0; }

    private static String starKey(Language lang, int n) { return "s." + lang.name() + "." + n; }

    private static long today() {
        long now = System.currentTimeMillis();
        return (now + TimeZone.getDefault().getOffset(now)) / 86_400_000L;
    }
}
