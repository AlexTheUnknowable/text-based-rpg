package com.spellevator;

public interface Spell {
    String getName();
    void setName(String name);
    String getDescription();
    void setDescription(String description);
    String getType();
    void setType(String type);
    String getTarget();
    void setTarget(String target);
    int getManaCost();
    void setManaCost(int manaCost) ;
    int getLevel();
    void setLevel(int level);
    void cast(GameParticipant target);
}
