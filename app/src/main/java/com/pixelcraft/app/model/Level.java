package com.pixelcraft.app.model;

import java.util.List;

public record Level(int number, String title, Language language, List<Exercise> exercises) {
}
