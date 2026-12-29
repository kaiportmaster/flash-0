package com.superheroes;

/** El orden coincide con las teclas: R G V Z X C B N M H J. */
public enum SpeedAbility {
    PUNCHES("Golpes rapidos", 0, 20), KICK("Patada", 0, 15), DASH("Embestida corta", 0, 30),
    SUPER("Super velocidad", 0, 10), WALL("Correr por paredes", 120, 100), IMPACT("Impacto supersonico", 220, 80),
    TORNADO("Tornado", 250, 160), REFLEX("Reflejos veloces", 150, 300), STEAL("Robo de velocidad", 130, 100),
    ULTIMATE("Dominio de la velocidad", 0, 600), WATER("Correr sobre agua", 0, 10);

    public final String title;
    public final int cost, cooldown;

    SpeedAbility(String title, int cost, int cooldown) {
        this.title = title;
        this.cost = cost;
        this.cooldown = cooldown;
    }
}
