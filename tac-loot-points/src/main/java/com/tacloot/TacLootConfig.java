package com.tacloot;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.ArrayList;
import java.util.List;

public final class TacLootConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.IntValue SPACING_CHUNKS;
    public static final ForgeConfigSpec.DoubleValue SPAWN_CHANCE;
    public static final ForgeConfigSpec.DoubleValue RARE_CHANCE;
    public static final ForgeConfigSpec.DoubleValue COMMON_GUN_CHANCE;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> GUNS;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> AMMO;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

        b.comment("Geracao dos pontos de loot").push("points");
        SPACING_CHUNKS = b
                .comment("Tamanho da celula em chunks. Cada celula (NxN chunks) tem no maximo 1 ponto de loot.",
                        "Menor = mais pontos. 6 = cerca de 1 ponto a cada 96x96 blocos.")
                .defineInRange("spacingChunks", 6, 2, 64);
        SPAWN_CHANCE = b
                .comment("Chance (0.0 a 1.0) de uma celula ter um ponto de loot.")
                .defineInRange("spawnChance", 0.8D, 0.0D, 1.0D);
        RARE_CHANCE = b
                .comment("Chance de o ponto ser um bau militar (armas completas + municao).",
                        "Os demais pontos sao barris de municao.")
                .defineInRange("rareChance", 0.2D, 0.0D, 1.0D);
        COMMON_GUN_CHANCE = b
                .comment("Chance de um barril de municao tambem conter uma arma.")
                .defineInRange("commonGunChance", 0.1D, 0.0D, 1.0D);
        b.pop();

        b.comment("Itens do TAC usados como loot").push("items");
        GUNS = b
                .comment("Armas completas. Formato: \"id,peso,min,max\" (peso/min/max opcionais).",
                        "Exemplo: \"tac:m1911,10,1,1\"",
                        "VAZIO = detecta automaticamente as armas do TAC (use /tacloot items para ver).")
                .defineList("guns", new ArrayList<String>(), o -> o instanceof String);
        AMMO = b
                .comment("Municao. Mesmo formato. Exemplo: \"tac:algum_item_de_municao,10,8,24\"",
                        "VAZIO = detecta automaticamente a municao do TAC (use /tacloot items para ver).")
                .defineList("ammo", new ArrayList<String>(), o -> o instanceof String);
        b.pop();

        SPEC = b.build();
    }

    private TacLootConfig() {
    }
}
