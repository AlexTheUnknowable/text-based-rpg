package com.spellevator;

public interface GameParticipant {
    int getHealth();
    void setHealth(int health);
    int getMaxHP();
    int getAttackMultiplier();
    void setAttackMultiplier(int attackMultiplier);
    int getDefenseMultiplier();
    void setDefenseMultiplier(int defenseMultiplier);
    int getBaseAttack();
    void setBaseAttack(int baseAttack);
    int getBaseDefense();
    void setBaseDefense(int baseDefense);
    double getFinalAttack();
    double getFinalDefense();
    String getElement();
    void setElement(String element);
    boolean damage(int damageAmount);
}
