package com.spellevator;

public class StatChangeSpell implements Spell {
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

    public StatChangeSpell(String name, String type, String target, int level, String description, int manaCost) {
        this.name = name;
        this.type = type;
        this.target = target;
        this.level = level;
        this.description = description;
        this.manaCost = manaCost;
    }

    public void cast(GameParticipant target) {
        if (name.equals("Focus")) { // increase attack
            target.setAttackMultiplier((int)Math.ceil((target.getAttackMultiplier() + (target.getBaseAttack()/3.0))));
            System.out.println("Your next attack will deal more damage! (Multiplier: " + target.getAttackMultiplier()/100.0 + ")");
        }
        if (name.equals("Guard")) { // increase defense
            target.setDefenseMultiplier((int)Math.ceil(((target.getDefenseMultiplier() + (target.getBaseDefense()/3.0)))));
            System.out.println("You will take less damage from enemy attacks this turn! (Multiplier: " + target.getDefenseMultiplier()/100.0 + ")");
        }
        if (name.equals("Hinder")) { // decrease attack
            target.setAttackMultiplier((int)(target.getAttackMultiplier() / 1.5));
            System.out.println("This enemy now deals less damage! (Multiplier: " + target.getAttackMultiplier()/100.0 + ")");
        }
        if (name.equals("Intimidate")) { // decrease defense
            target.setDefenseMultiplier((int)(target.getDefenseMultiplier() / 1.5));
            System.out.println("This enemy now takes more damage! (Multiplier: " + target.getDefenseMultiplier()/100.0 + ")");
        }
    }

    @Override
    public String toString() {
        return name + "|" + type + "|" + target + "|" + level + "|" + description + "|" + manaCost;
    }
}
