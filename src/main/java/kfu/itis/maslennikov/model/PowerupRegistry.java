package kfu.itis.maslennikov.model;

import kfu.itis.maslennikov.model.entity.Powerup;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class PowerupRegistry {
    private static final List<Powerup> ALL_POWERUPS = new ArrayList<>();

    static {
        // ========== COMMON ==========
        ALL_POWERUPS.add(new Powerup("Swift Steps", Powerup.Rarity.COMMON)
                .addEffect(Powerup.StatType.SPEED, 1.15f));

        ALL_POWERUPS.add(new Powerup("Tough Skin", Powerup.Rarity.COMMON)
                .addEffect(Powerup.StatType.HEALTH, 1.1f));

        ALL_POWERUPS.add(new Powerup("Quick Reload", Powerup.Rarity.COMMON)
                .addEffect(Powerup.StatType.FIRE_RATE, 1.15f));

        ALL_POWERUPS.add(new Powerup("Sharp Bullets", Powerup.Rarity.COMMON)
                .addEffect(Powerup.StatType.DAMAGE, 1.1f));

        ALL_POWERUPS.add(new Powerup("Compact Form", Powerup.Rarity.COMMON)
                .addEffect(Powerup.StatType.SIZE, 0.9f));

        // ========== UNCOMMON ==========
        ALL_POWERUPS.add(new Powerup("Speed Demon", Powerup.Rarity.UNCOMMON)
                .addEffect(Powerup.StatType.SPEED, 1.25f)
                .addEffect(Powerup.StatType.SIZE, 0.95f));

        ALL_POWERUPS.add(new Powerup("Tank Mode", Powerup.Rarity.UNCOMMON)
                .addEffect(Powerup.StatType.HEALTH, 1.25f)
                .addEffect(Powerup.StatType.SPEED, 0.9f));

        ALL_POWERUPS.add(new Powerup("Rapid Fire", Powerup.Rarity.UNCOMMON)
                .addEffect(Powerup.StatType.FIRE_RATE, 1.3f)
                .addEffect(Powerup.StatType.DAMAGE, 0.9f));

        ALL_POWERUPS.add(new Powerup("Heavy Rounds", Powerup.Rarity.UNCOMMON)
                .addEffect(Powerup.StatType.DAMAGE, 1.25f)
                .addEffect(Powerup.StatType.FIRE_RATE, 0.9f));

        ALL_POWERUPS.add(new Powerup("Nimble Fighter", Powerup.Rarity.UNCOMMON)
                .addEffect(Powerup.StatType.SIZE, 0.85f)
                .addEffect(Powerup.StatType.SPEED, 1.15f));

        // ========== RARE ==========
        ALL_POWERUPS.add(new Powerup("Berserker", Powerup.Rarity.RARE)
                .addEffect(Powerup.StatType.DAMAGE, 1.35f)
                .addEffect(Powerup.StatType.FIRE_RATE, 1.2f)
                .addEffect(Powerup.StatType.HEALTH, 0.85f));

        ALL_POWERUPS.add(new Powerup("Juggernaut", Powerup.Rarity.RARE)
                .addEffect(Powerup.StatType.HEALTH, 1.4f)
                .addEffect(Powerup.StatType.SIZE, 1.15f)
                .addEffect(Powerup.StatType.SPEED, 0.85f));

        ALL_POWERUPS.add(new Powerup("Ghost", Powerup.Rarity.RARE)
                .addEffect(Powerup.StatType.SIZE, 0.7f)
                .addEffect(Powerup.StatType.SPEED, 1.3f)
                .addEffect(Powerup.StatType.HEALTH, 0.9f));

        ALL_POWERUPS.add(new Powerup("Sniper", Powerup.Rarity.RARE)
                .addEffect(Powerup.StatType.DAMAGE, 1.5f)
                .addEffect(Powerup.StatType.BULLET_SPEED, 1.3f)
                .addEffect(Powerup.StatType.FIRE_RATE, 0.7f));

        ALL_POWERUPS.add(new Powerup("Machine Gun", Powerup.Rarity.RARE)
                .addEffect(Powerup.StatType.FIRE_RATE, 1.5f)
                .addEffect(Powerup.StatType.BULLET_SPEED, 1.2f)
                .addEffect(Powerup.StatType.DAMAGE, 0.8f));

        // ========== EPIC ==========
        ALL_POWERUPS.add(new Powerup("Demon Hunter", Powerup.Rarity.EPIC)
                .addEffect(Powerup.StatType.SPEED, 1.4f)
                .addEffect(Powerup.StatType.DAMAGE, 1.3f)
                .addEffect(Powerup.StatType.SIZE, 0.85f));

        ALL_POWERUPS.add(new Powerup("Immortal", Powerup.Rarity.EPIC)
                .addEffect(Powerup.StatType.HEALTH, 1.6f)
                .addEffect(Powerup.StatType.SIZE, 1.2f)
                .addEffect(Powerup.StatType.FIRE_RATE, 1.15f));

        ALL_POWERUPS.add(new Powerup("Storm Bringer", Powerup.Rarity.EPIC)
                .addEffect(Powerup.StatType.FIRE_RATE, 1.6f)
                .addEffect(Powerup.StatType.SPEED, 1.25f)
                .addEffect(Powerup.StatType.BULLET_SPEED, 1.3f));

        ALL_POWERUPS.add(new Powerup("Titan's Wrath", Powerup.Rarity.EPIC)
                .addEffect(Powerup.StatType.DAMAGE, 1.5f)
                .addEffect(Powerup.StatType.HEALTH, 1.3f)
                .addEffect(Powerup.StatType.SPEED, 0.85f));

        // ========== LEGENDARY (Легендарные) ==========
        ALL_POWERUPS.add(new Powerup("God Mode", Powerup.Rarity.LEGENDARY)
                .addEffect(Powerup.StatType.HEALTH, 1.5f)
                .addEffect(Powerup.StatType.DAMAGE, 1.4f)
                .addEffect(Powerup.StatType.SPEED, 1.3f)
                .addEffect(Powerup.StatType.FIRE_RATE, 1.3f));

        ALL_POWERUPS.add(new Powerup("Shadow Assassin", Powerup.Rarity.LEGENDARY)
                .addEffect(Powerup.StatType.SIZE, 0.6f)
                .addEffect(Powerup.StatType.SPEED, 1.5f)
                .addEffect(Powerup.StatType.DAMAGE, 1.4f)
                .addEffect(Powerup.StatType.FIRE_RATE, 1.2f));

        ALL_POWERUPS.add(new Powerup("War Machine", Powerup.Rarity.LEGENDARY)
                .addEffect(Powerup.StatType.FIRE_RATE, 1.8f)
                .addEffect(Powerup.StatType.BULLET_SPEED, 1.5f)
                .addEffect(Powerup.StatType.DAMAGE, 1.2f)
                .addEffect(Powerup.StatType.HEALTH, 1.2f));

        ALL_POWERUPS.add(new Powerup("Colossus", Powerup.Rarity.LEGENDARY)
                .addEffect(Powerup.StatType.HEALTH, 1.8f)
                .addEffect(Powerup.StatType.SIZE, 1.3f)
                .addEffect(Powerup.StatType.DAMAGE, 1.3f)
                .addEffect(Powerup.StatType.SPEED, 0.8f));
    }

    public static List<Powerup> getRandomPowerups(int count) {
        Random random = new Random();
        List<Powerup> result = new ArrayList<>();
        
        // Создаем копию списка для выбора
        List<Powerup> available = new ArrayList<>(ALL_POWERUPS);
        
        for (int i = 0; i < count && !available.isEmpty(); i++) {
            Powerup selected = selectByRarity(available, random);
            result.add(selected);
            available.remove(selected); // чтобы не повторялось
        }
        
        return result;
    }

    private static Powerup selectByRarity(List<Powerup> powerups, Random random) {
        int totalWeight = 0;
        for (Powerup p : powerups) {
            totalWeight += p.getRarity().getChance();
        }
        
        int randomValue = random.nextInt(totalWeight);
        int currentWeight = 0;
        
        for (Powerup p : powerups) {
            currentWeight += p.getRarity().getChance();
            if (randomValue < currentWeight) {
                return p;
            }
        }
        
        return powerups.getFirst();
    }

    public static List<Powerup> getAllPowerups() {
        return new ArrayList<>(ALL_POWERUPS);
    }
}