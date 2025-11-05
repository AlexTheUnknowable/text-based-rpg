package com.spellevator;

public class ElementalSpell implements Spell {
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

    public ElementalSpell(String name, String type, String target, int level, String description, int manaCost) {
        this.name = name;
        this.type = type;
        this.target = target;
        this.level = level;
        this.description = description;
        this.manaCost = manaCost;
    }

    public void cast(GameParticipant target) {
        if (name.equals("Apply Fire")) {
            target.setElement("Fire");
        }
        if (name.equals("Apply Water")) {
            target.setElement("Water");
        }
        if (name.equals("Apply Grass")) {
            target.setElement("Grass");
        }
        System.out.println("Your next attack will deal " + target.getElement() + " damage!");
    }

    @Override
    public String toString() {
        return name + "|" + type + "|" + target + "|" + level + "|" + description + "|" + manaCost;
    }
}
