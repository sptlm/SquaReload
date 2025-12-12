package kfu.itis.maslennikov.squares_shooter.master_server.model.entity;

import java.util.HashMap;
import java.util.Map;

public class Powerup {
    private String name;
    private Rarity rarity;
    private Map<StatType, Float> effects;

    public Powerup(String name, Rarity rarity) {
        this.name = name;
        this.rarity = rarity;
        this.effects = new HashMap<>();
    }

    public Powerup addEffect(StatType stat, float multiplier) {
        effects.put(stat, multiplier);
        return this; // Для цепочки вызовов
    }

    public String getName() {
        return name;
    }

    public Rarity getRarity() {
        return rarity;
    }

    public Map<StatType, Float> getEffects() {
        return effects;
    }

    // Формат: name|rarity|stat1:value1,stat2:value2,...
    public String serialize() {
        StringBuilder sb = new StringBuilder();
        sb.append(name).append("|").append(rarity.name()).append("|");

        int i = 0;
        for (Map.Entry<StatType, Float> entry : effects.entrySet()) {
            if (i > 0) sb.append(",");
            sb.append(entry.getKey().name()).append(":").append(entry.getValue());
            i++;
        }

        return sb.toString();
    }

    public static Powerup deserialize(String data) {
        String[] parts = data.split("\\|");
        String name = parts[0];
        Rarity rarity = Rarity.valueOf(parts[1]);

        Powerup powerup = new Powerup(name, rarity);

        if (parts.length > 2) {
            String[] effectsData = parts[2].split(",");
            for (String effectStr : effectsData) {
                String[] effect = effectStr.split(":");
                StatType stat = StatType.valueOf(effect[0]);
                float value = Float.parseFloat(effect[1]);
                powerup.addEffect(stat, value);
            }
        }

        return powerup;
    }

    public enum Rarity {
        COMMON(50),
        UNCOMMON(25),
        RARE(15),
        EPIC(7),
        LEGENDARY(3);

        private final int chance;

        Rarity(int chance) {
            this.chance = chance;
        }

        public int getChance() {
            return chance;
        }

        public String getColorHex() {
            switch (this) {
                case COMMON:
                    return "#FFFFFF"; // Белый
                case UNCOMMON:
                    return "#00FF00"; // Зеленый
                case RARE:
                    return "#0080FF"; // Синий
                case EPIC:
                    return "#A020F0"; // Фиолетовый
                case LEGENDARY:
                    return "#FFA500"; // Оранжевый
                default:
                    return "#FFFFFF";
            }
        }
    }

    public enum StatType {
        SIZE,
        SPEED,
        HEALTH,
        BULLET_SPEED,
        FIRE_RATE,
        DAMAGE
    }
}
