package com.superheroes;

import net.minecraftforge.common.config.Configuration;

public class Config {
    public static int droneWeight, sentinelWeight, ultimateTicks, sentinelRarity, epicRarity;
    public static float pieceChance, moduleChance, damageMult, regenMult, costMult, ultimateRange, sentinelHealth;

    public static String activationKey;
    public static int zombieWeight, zombieRarity, wallTicks, ultDuration, reflexTicks, stealTicks;
    public static float braceletChance, speedPieceChance, superSpeed, superDrain, zombieHealth, tornadoRange,
            ultRange;

    public static void load(Configuration c) {
        c.load();
        droneWeight = c.getInt("droneSpawnWeight", "spawn", 8, 0, 1000, "Peso de aparicion de armaduras autonomas");
        sentinelWeight = c.getInt("sentinelSpawnWeight", "spawn", 1, 0, 1000, "Peso de aparicion del Iron Sentinel");
        sentinelRarity = c.getInt("sentinelRarity", "spawn", 25, 1, 10000, "1 de cada N intentos tiene exito");
        epicRarity = c.getInt("epicRarity", "spawn", 30, 1, 10000, "1 de cada N centinelas es epico");
        pieceChance = c.getFloat("pieceDropChance", "drops", 0.15F, 0F, 1F, "Probabilidad de soltar una pieza");
        moduleChance = c.getFloat("moduleDropChance", "drops", 1.0F, 0F, 1F, "Probabilidad del modulo");
        damageMult = c.getFloat("damageMultiplier", "balance", 1F, 0.1F, 10F, "Dano de habilidades");
        regenMult = c.getFloat("regenMultiplier", "balance", 1F, 0.1F, 10F, "Regeneracion de energia");
        costMult = c.getFloat("costMultiplier", "balance", 1F, 0F, 10F, "Consumo de energia");
        sentinelHealth = c.getFloat("sentinelHealth", "balance", 400F, 20F, 2000F, "Vida del Sentinel");
        ultimateTicks = c.getInt("ultimateTicks", "balance", 40, 10, 200, "Duracion del Unibeam maximo");
        ultimateRange = c.getFloat("ultimateRange", "balance", 40F, 5F, 96F, "Alcance del Unibeam maximo");
        activationKey = c.getString("activationKey", "controles", "A", "Tecla que activa la armadura");
        zombieWeight = c.getInt("speedZombieWeight", "velocidad", 3, 0, 1000, "Peso de aparicion del zombi");
        zombieRarity = c.getInt("speedZombieRarity", "velocidad", 15, 1, 10000, "1 de cada N intentos");
        zombieHealth = c.getFloat("speedZombieHealth", "velocidad", 160F, 20F, 2000F, "Vida del zombi");
        braceletChance = c.getFloat("braceletDropChance", "velocidad", 0.4F, 0F, 1F, "Brazalete");
        speedPieceChance = c.getFloat("speedPieceDropChance", "velocidad", 0.3F, 0F, 1F, "Cada pieza");
        superSpeed = c.getFloat("superSpeed", "velocidad", 2.0F, 0.5F, 4F, "Aumento de velocidad");
        superDrain = c.getFloat("superDrain", "velocidad", 5F, 1F, 50F, "Energia por tick al correr");
        wallTicks = c.getInt("wallTicks", "velocidad", 100, 20, 600, "Duracion en paredes");
        tornadoRange = c.getFloat("tornadoRange", "velocidad", 5F, 2F, 12F, "Alcance del tornado");
        reflexTicks = c.getInt("reflexTicks", "velocidad", 120, 20, 600, "Duracion de reflejos");
        stealTicks = c.getInt("stealTicks", "velocidad", 100, 20, 600, "Duracion de la ralentizacion");
        ultDuration = c.getInt("ultDuration", "velocidad", 120, 40, 400, "Duracion del tiempo detenido");
        ultRange = c.getFloat("ultRange", "velocidad", 20F, 5F, 40F, "Alcance del tiempo detenido");
        if (c.hasChanged()) c.save();
    }
}
