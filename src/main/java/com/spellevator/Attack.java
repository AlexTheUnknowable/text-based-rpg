package com.spellevator;

import java.util.List;

public class Attack {
    private String name;
    private int damage;
    private List<String> effects;

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public int getDamage() {
        return damage;
    }
    public void setDamage(int damage) {
        this.damage = damage;
    }
    public List<String> getEffects() {
        return effects;
    }
    public void setEffects(List<String> effects) {
        this.effects = effects;
    }

    public Attack(String name, int damage, List<String> effects) {
        this.name = name;
        this.damage = damage;
        this.effects = effects;
    }
}
