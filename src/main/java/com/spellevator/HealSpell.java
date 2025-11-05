package com.spellevator;

public class HealSpell implements Spell {
    private String name;
    private String type;
    private String target;
    private int level;
    private String description;
    private int manaCost;

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public String getType() {
        return type;
    }
    public void setType(String type) {
        this.type = type;
    }
    public String getTarget() {
        return target;
    }
    public void setTarget(String target) {
        this.target = target;
    }
    public int getManaCost() {
        return manaCost;
    }
    public void setManaCost(int manaCost) {
        this.manaCost = manaCost;
    }
    public int getLevel() {
        return level;
    }
    public void setLevel(int level) {
        this.level = level;
    }

    public HealSpell(String name, String type, String target, int level, String description, int manaCost) {
        this.name = name;
        this.type = type;
        this.target = target;
        this.level = level;
        this.description = description;
        this.manaCost = manaCost;
    }

    public HealSpell() {
        this.name = "If you're seeing this, something broke haha";
    }

    public void cast(GameParticipant target) {
        // heal HP based on level (make sure it doesn't go over max. not important rn tho)
            int oldHealth = target.getHealth();
            int hpToHeal = 50;
//            for (int i = 1; i < this.getLevel(); i++) { // account for different levels
//                hpToHeal += 20;
//            }
            if ((oldHealth + hpToHeal) > target.getMaxHP()) { // clamp if it would go over max HP
                hpToHeal = target.getMaxHP() - oldHealth;
            }
            target.setHealth(oldHealth + hpToHeal);
            System.out.println("Healed " + hpToHeal + " HP!");
    }

    @Override
    public String toString() {
        return name + "|" + type + "|" + target + "|" + level + "|" + description + "|" + manaCost;
    }
}
