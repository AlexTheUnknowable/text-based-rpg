package com.spellevator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Player implements GameParticipant {
    private int level;
    private int health;
    private int mana;
    private int xp;
    private int maxHP;
    private int maxMana;
    private int baseAttack;
    private int baseDefense;
    private int baseManaRecoveryRate;
    private int manaMultiplier = 100;
    private int attackMultiplier = 100;
    private int defenseMultiplier = 100;
    private String element = "";
    private List<Spell> spells = new ArrayList<>();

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
    public int getBaseDefense() {
        return baseDefense;
    }
    public void setBaseDefense(int baseDefense) {
        this.baseDefense = baseDefense;
    }
    public int getBaseAttack() {
        return baseAttack;
    }
    public void setBaseAttack(int baseAttack) {
        this.baseAttack = baseAttack;
    }
    public int getLevel() {
        return level;
    }
    public void setLevel(int level) {
        this.level = level;
    }
    public int getHealth() {
        return health;
    }
    public void setHealth(int health) {
        this.health = health;
    }
    public int getMana() {
        return mana;
    }
    public void setMana(int mana) {
        this.mana = mana;
    }
    public int getMaxMana() {
        return maxMana;
    }
    public void setMaxMana(int maxMana) {
        this.maxMana = maxMana;
    }
    public List<Spell> getSpells() {
        return spells;
    }
    public int getXp() {
        return xp;
    }
    public void setXp(int xp) {
        this.xp = xp;
    }
    public int getMaxHP() {
        return maxHP;
    }
    public void setMaxHP(int maxHP) {
        this.maxHP = maxHP;
    }
    public int getBaseManaRecoveryRate() {
        return baseManaRecoveryRate;
    }
    public void setBaseManaRecoveryRate(int baseManaRecoveryRate) {
        this.baseManaRecoveryRate = baseManaRecoveryRate;
    }
    public int getManaMultiplier() {
        return manaMultiplier;
    }
    public void setManaMultiplier(int manaMultiplier) {
        this.manaMultiplier = manaMultiplier;
    }
    public String getElement() {
        return element;
    }
    public void setElement(String element) {
        this.element = element;
    }
    public void setSpells(List<Spell> spells) {
        this.spells = spells;
    }

    public double getFinalAttack() {
        return getBaseAttack() * (getAttackMultiplier() / 100.0);
    }
    public double getFinalDefense() {
        return getBaseDefense() * (getDefenseMultiplier() / 100.0);
    }
    public int getFinalManaRecoveryRate() {
        return getBaseManaRecoveryRate() * (getManaMultiplier() / 100);
    }

    public Player(int level, int health, int mana) {
        this.level = level;
        this.health = health;
        this.mana = mana;
        maxHP = 100;
        baseAttack = 100;
        baseDefense = 100;
        baseManaRecoveryRate = 20;
    }

    public Player(int level, int health, int mana, int xp, int maxHP, int baseAttack, int baseDefense, int baseManaRecoveryRate, List<Spell> spells) {
        this(level, health, mana);
        this.xp = xp;
        this.maxHP = maxHP;
        this.baseAttack = baseAttack;
        this.baseDefense = baseDefense;
        this.baseManaRecoveryRate = baseManaRecoveryRate;
        this.spells = spells;
    }

    public void resetMultipliers() {
        attackMultiplier = 100;
        defenseMultiplier = 100;
        element = "";
    }

    public boolean damage(int damageAmount) {
        // clamp damage amount if damage is greater than remaining health
        if (damageAmount > health) {
            damageAmount = health;
        }
        health -= damageAmount;
        // return if player is alive or dead
        if (health <= 0) {
            return false;
        }
        return true;
    }
}
