# Spellevator

A text-based role-playing game I developed as my first Java program during the Tech Elevator coding bootcamp, in Frbruary 2025!

The goal of the game is to battle through 10 procedurally loaded levels of enemies, using elemental attacks and spells.

It was designed as an object-oriented, data-driven system that integrates inheritance, polymorphism, encapsulation, and file I/O to create a replayable and **easily extendable** experience.

## 🧩 Key Features

* Turn-based combat system where the player spends 'mana' to cast spells with varying effects
    * Spells vary from damage modifiers to elemental effects, including: 
        * Burn - enemies take extra damage each turn
        * Freeze - enemies are unable to attack for 3 turns
        * Bind - enemies permanently have a chance of being unable to move

* Dynamic level generation using enemy and level configuration files

* Utilizes object-oriented principles to manage game state (i.e. HealSpell, ElementalSpell, StatChangeSpell inherit from the Spell interface)

* Persistent save/load system using text-based file I/O

## 💾 Game Flow Summary

1. Startup: Loads existing save data, or starts a new game.

2. Combat Loop:
    * Player can choose to spend mana to cast spells, before selecting an enemy to attack.
    * Enemies respond with randomly selected attacks.
    * Damage dealt is influnced by stat modifiers and elemental strengths and weaknesses.

3. Progression: After clearing a level, the player is given a pool of 3 randomly selected new spells to choose from.

4. Persistence: Player data is written to save-data.txt after each level.

## 🧠 Concepts Demonstrated

* **Encapsulation** - Player and enemy stats are managed through private fields with controlled getters/setters.

* **Inheritance** & **Polymorphism** - Specialized spell & attack types (HealSpell, ElementalSpell, etc.) extend base superclasses & interfaces; i.e. default `cast()` spell method is overriden to provide unique behaviors

* **Data structures** - ArrayLists and HashMaps for storing dynamic collections of spells, enemies, and attacks

* **File I/O** - Loads data from structured .txt files to generate levels, enemies,  spells, and read/write player save data

## 🧮 Example Gameplay (Console)
```
Entering Level 3...
The elevator door opens... Botanist attacks!
===================================================
Botanist    HP: 80
---------------------------------------------------
Your HP: 100    Mana: 45
[1] Heal - Heal 50 HP. Mana cost: 50
[2] Apply Fire - Makes your next attack deal fire damage. Mana cost: 25
[0] Attack
---------------------------------------------------
> 1
Insufficient mana to cast Heal.
> 2
You cast Apply Fire! Your next attack will deal Fire damage! (Mana remaining: 20)
> 0
You dealt 60 damage to Botanist! (80 HP → 40 HP)
Your attack burned Botanist!
---------------------------------------------------
Botanist used Leaf Blade! You took 30 damage! (100 HP -> 70 HP)
Botanist took burn damage! (40 HP -> 20 HP)
```

## 🚀 Future Improvements

* Refactor combat logic into separate manager classes

* Add spell upgrades to power up your existing spells

* Add more enemies & levels

### Demonstration

I uploaded this to JDoodle, but JDoodle seems pretty buggy so it stops after 2 minutes and randomly lags... it's fine for a quick demonstration, but for a more in-depth look, just download from Github instead lol https://www.jdoodle.com/ia/1MEV

