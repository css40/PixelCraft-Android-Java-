package com.pixelcraft.app.game;

import com.pixelcraft.app.model.Exercise;
import com.pixelcraft.app.model.Level;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Lógica de una lección: vidas, progreso y cola de ejercicios.
 * Si fallas un ejercicio vuelve al final de la cola (como en Duolingo).
 */
public class LessonSession {
    public static final int MAX_LIVES = 3;
    public static final int XP_PER_ANSWER = 10;

    private final Level level;
    private final Deque<Exercise> queue;
    private final int total;
    private int lives = MAX_LIVES;
    private int completed;
    private int correctAnswers;

    public LessonSession(Level level) {
        this.level = level;
        this.queue = new ArrayDeque<>(level.exercises());
        this.total = queue.size();
    }

    public Exercise current() { return queue.peek(); }

    /** Evalúa lo que escribió el jugador; devuelve true si es correcto. */
    public boolean submit(String typed) {
        Exercise ex = queue.poll();
        boolean ok = ex != null && ex.matches(typed, level.language().caseSensitive());
        if (ok) {
            completed++;
            correctAnswers++;
        } else {
            lives--;
            if (ex != null) queue.addLast(ex);
        }
        return ok;
    }

    public boolean finished() { return queue.isEmpty(); }
    public boolean failed() { return lives <= 0; }
    public double progress() { return (double) completed / total; }
    public int lives() { return lives; }
    public int stars() { return Math.max(1, lives); }
    public int xpEarned() { return correctAnswers * XP_PER_ANSWER; }
    public Level level() { return level; }
}
