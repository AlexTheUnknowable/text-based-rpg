package com.spellevator;

import java.util.ArrayList;
import java.util.List;

public class Enemy implements GameParticipant {
    private int powerLevel;
    private String name;
    private String element;
    private int health;
    private int mana;
    private int baseAttack;
    private int baseDefense;
    private int attackMultiplier = 100;
    private int defenseMultiplier = 100;
    private String statusEffect = "";
    private int maxHP;
    private int freezeCounter = 0;
    private List<Attack> attacks = new ArrayList<>();

    public int getBaseAttack() {
        return baseAttack;
    }
    public void setBaseAttack(int baseAttack) {
        this.baseAttack = baseAttack;
    }
    public int getBaseDefense() {
        return baseDefense;
    }
    public void setBaseDefense(int baseDefense) {
        this.baseDefense = baseDefense;
    }
    public int getAttackMultiplier() {
        return attackMultiplier;
    }
    public void setAttackMultiplier(int attackMultiplier) {
        this.attackMultiplier = attackMultiplier;
    }
    public int getDefenseMultiplier() {
        return defenseMultiplier;
    }
    public void setDefenseMultiplier(int defenseMultiplier) {
        this.defenseMultiplier = defenseMultiplier;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getElement() {
        return element;
    }
    public void setElement(String element) {
        this.element = element;
    }
    public int getPowerLevel() {
        return powerLevel;
    }
    public void setPowerLevel(int powerLevel) {
        this.powerLevel = powerLevel;
    }
    public int getHealth() {
        return health;
    }
    public void setHealth(int health) {
        this.health = health;
    }
    public int getMaxHP() {
        return maxHP;
    }
    public void setMaxHP(int maxHP) {
        this.maxHP = maxHP;
    }
    public int getMana() {
        return mana;
    }
    public void setMana(int mana) {
        this.mana = mana;
    }
    public String getStatusEffect() {
        return statusEffect;
    }
    public void setStatusEffect(String statusEffect) {
        this.statusEffect = statusEffect;
    }
    public int getFreezeCounter() {
        return freezeCounter;
    }
    public void setFreezeCounter(int freezeCounter) {
        this.freezeCounter = freezeCounter;
    }
    public List<Attack> getAttacks() {
        return attacks;
    }
    public void setAttacks(List<Attack> attacks) {
        this.attacks = attacks;
    }

    public double getFinalAttack() {
        return getBaseAttack() * (getAttackMultiplier() / 100.0);
    }
    public double getFinalDefense() {
        return getBaseDefense() * (getDefenseMultiplier() / 100.0);
    }

    public Enemy(int powerLevel, String name, String element, int health, int mana, int baseAttack, int baseDefense, List<Attack> attacks) {
        this.powerLevel = powerLevel;
        this.name = name;
        this.element = element;
        this.health = health;
        this.maxHP = health;
        this.mana = mana;
        this.baseAttack = baseAttack;
        this.baseDefense = baseDefense;
        this.attacks = attacks;
    }

    public boolean damage(int damageAmount) {
        // clamp damage amount if damage is greater than remaining health
        if (damageAmount > health) {
            damageAmount = health;
        }
        health -= damageAmount;
        // return if enemy is alive or dead
        if (health <= 0) {
            return false;
        }
        return true;
    }

}
