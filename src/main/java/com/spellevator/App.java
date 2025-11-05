package com.spellevator;

import com.spellevator.util.exception.InsufficientManaException;
import com.spellevator.util.exception.InvalidInputException;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.util.*;

public class App {
    private static final String SAVE_DATA_FILE_PATH = "src/main/data/save-data.txt";
    private static final String DEFAULT_SAVE_DATA_FILE_PATH = "src/main/data/default-save-data.txt";
    private static final String LEVEL_LIST_FILE_PATH = "src/main/data/levels.txt";
    private static final String SPELL_LIST_FILE_PATH = "src/main/data/spells.txt";
    private static final String ENEMY_LIST_FILE_PATH_BASE = "src/main/data/enemies/power-level-";
    private static final int BURN_DAMAGE = 10;
    private final Scanner input = new Scanner(System.in);


    public static void main(String[] args) {
        com.spellevator.App app = new com.spellevator.App();
        app.initialize();
        app.run();
    }

    private void initialize() {
    }

    private void run() {
        // Check for save data
        File saveData = new File(SAVE_DATA_FILE_PATH);
        // If there is existing sava data, prompt if the user wants to start a new game or load the saved one
        if (saveDataExists(saveData)) {
            System.out.println("Welcome back to Spellevator. Would you like to load your saved game?");
            System.out.println("[0] New Game\t[1] Load Game");
            int userInput = promptForInput(2);
            if (userInput == 0) {
                startGame(saveData, true);
            }
            if (userInput == 1) {
                startGame(saveData, false);
            }
        } else {
            // If there is no existing save data, start a new game
            startGame(saveData, true);
        }
    }

    private boolean saveDataExists(File saveData) {
        if (saveData.exists() && saveData.isFile()) {
            return true;
        }
        return false;
    }

    private void startGame(File saveData, boolean newGame) {
        // create a new player
        Player player = new Player(1, 100, 0); // make new player with default stats
        if (newGame) { // if this is a new game, give a quick tutorial and leave the player at default stats
            System.out.println("Welcome to Spellevator! Kill all the enemies on this level to move on to the next! Reach level 10 to win!");
        } else { // if this is a loaded game, set the player's stats from save-data.txt
            try (Scanner data = new Scanner(saveData)) {
                List<Spell> spells = new ArrayList<>();
                int lineCount = 0;
                while (data.hasNextLine()) {
                    lineCount++;
                    if (lineCount >= 9) { // spells
                        String[] spellInfo = data.nextLine().split("\\|");
                        if (spellInfo[1].equals("Heal")) {
                            spells.add(new HealSpell(spellInfo[0], spellInfo[1], spellInfo[2], Integer.parseInt(spellInfo[3]), spellInfo[4], Integer.parseInt(spellInfo[5])));
                        }
                        if (spellInfo[1].equals("Stat change")) {
                            spells.add(new StatChangeSpell(spellInfo[0], spellInfo[1], spellInfo[2], Integer.parseInt(spellInfo[3]), spellInfo[4], Integer.parseInt(spellInfo[5])));
                        }
                        if (spellInfo[1].equals("Elemental")) {
                            spells.add(new ElementalSpell(spellInfo[0], spellInfo[1], spellInfo[2], Integer.parseInt(spellInfo[3]), spellInfo[4], Integer.parseInt(spellInfo[5])));
                        }
                    } else if (lineCount == 1) { // level
                        player.setLevel(Integer.parseInt(data.nextLine()));
                    } else if (lineCount == 2) { // health
                        player.setHealth(Integer.parseInt(data.nextLine()));
                    } else if (lineCount == 3) { // mana
                        player.setMana(Integer.parseInt(data.nextLine()));
                    } else if (lineCount == 4) { // xp
                        player.setXp(Integer.parseInt(data.nextLine()));
                    } else if (lineCount == 5) { // maxHP
                        player.setMaxHP(Integer.parseInt(data.nextLine()));
                    } else if (lineCount == 6) { // baseAttack
                        player.setBaseAttack(Integer.parseInt(data.nextLine()));
                    } else if (lineCount == 7) { // baseDefense
                        player.setBaseDefense(Integer.parseInt(data.nextLine()));
                    } else if (lineCount == 8) { // baseManaRecoveryRate
                        player.setBaseManaRecoveryRate(Integer.parseInt(data.nextLine()));
                    }
                }
                player.setSpells(spells);
            } catch (FileNotFoundException e) {
                System.out.println("Error reading save data");
            }
        }
        boolean isGameActive = true;
        while (isGameActive) {
            // run the current level (on new game, this will be level 1)
            player.setHealth(player.getMaxHP()); // heal the player between levels??
            boolean playerWon = startLevel(player);
            if (playerWon) {
                levelComplete(player); // increment player level, choose new spell, save game
                if (player.getLevel() == 10) {
                    System.out.println("YOU WIN! CONGRATULATIONS!");
                    isGameActive = false;
                }
            } else {
                System.out.println("GAME OVER");
                //saveData.delete();
                // delete save data
                isGameActive = false;
            }
        }
    }

    public boolean startLevel(Player player) {
        // Get this level's enemy data
        List<String> enemiesToRoll = new ArrayList<>();
        try (Scanner dataInput = new Scanner(new File(LEVEL_LIST_FILE_PATH))) { // read from levels.txt
            if (player.getLevel() > 1) {
                for (int i = 1; i < player.getLevel(); i++) { // go to this level's line
                    dataInput.nextLine();
                }
            }
            enemiesToRoll = Arrays.stream(dataInput.nextLine().split(",")).toList(); // make a list of each enemy as their power level
        } catch (FileNotFoundException e) {
            System.out.println("Could not find level file");
        }
        // Choose enemies and store them in a list
        List<Enemy> enemiesInThisLevel = new ArrayList<>();
        for (String enemyLevel : enemiesToRoll) { // for each enemy in the level (represented by their power level as a string)
            File enemyFile = new File(ENEMY_LIST_FILE_PATH_BASE + enemyLevel + ".txt");
            // get the line count of the enemy list to be read from, to use when randomly selecting enemies
            int enemyPoolSize = getFileLineCount(enemyFile);
            // initialize enemy - select a random line (i.e. enemy) and store its contents in variables, which are passed into a new enemy
            try (Scanner dataInput = new Scanner(enemyFile)) {
                // go forward a random amount of times between 0 and enemyPoolSize - 1
                int linesToSkip = new Random().nextInt(enemyPoolSize);
                for (int i = 0; i < linesToSkip; i++) {
                    dataInput.nextLine();
                }
                // store the line in a string, split that string, assign variables
                String lineOfInput = dataInput.nextLine();
                String[] enemyInfo = lineOfInput.split("\\|");
                // powerLevel|name|element|health|mana|baseAttack|baseDefense|attack(name,damage,effects)
                int enemyPowerLevel = Integer.parseInt(enemyInfo[0]);
                String enemyName = enemyInfo[1];
                String enemyElement = enemyInfo[2];
                int enemyHealth = Integer.parseInt(enemyInfo[3]);
                int enemyMana = Integer.parseInt(enemyInfo[4]);
                int enemyBaseAttack = Integer.parseInt(enemyInfo[5]);
                int enemyBaseDefense = Integer.parseInt(enemyInfo[6]);
                // set attacks
                List<Attack> enemyAttacks = new ArrayList<>();
                for (int i = 7; i < enemyInfo.length; i++) {
                    // set attack stats
                    String[] attackInfo = enemyInfo[i].split(",");
                    String attackName = attackInfo[0];
                    int attackDamage = Integer.parseInt(attackInfo[1]);
                    // set attack's effects
                    List<String> attackEffects = new ArrayList<>();
                    if (attackInfo.length > 2) {
                        for (int j = 2; j < attackInfo.length; j++) {
                            attackEffects.add(attackInfo[j]);
                        }
                    }
                    enemyAttacks.add(new Attack(attackName, attackDamage, attackEffects));
                }
                enemiesInThisLevel.add(new Enemy(enemyPowerLevel, enemyName, enemyElement, enemyHealth, enemyMana, enemyBaseAttack, enemyBaseDefense, enemyAttacks));
            } catch (FileNotFoundException e) {
                System.out.println("Could not find enemy list file");
            }
        }
        // say the enemies appear
        System.out.println("Entering Level " + player.getLevel() + "...");
        System.out.print("The elevator door opens... ");
        System.out.print(enemiesInThisLevel.get(0).getName());
        if (enemiesInThisLevel.size() > 1) {
            for (int i = 1; i < enemiesInThisLevel.size(); i++) {
                if (enemiesInThisLevel.size() > 2) {
                    System.out.print(",");
                }
                System.out.print(" ");
                if (i == enemiesInThisLevel.size() - 1) {
                    System.out.print("and ");
                }
                System.out.print(enemiesInThisLevel.get(i).getName());
            }
        }
        System.out.print(" attack");
        if (enemiesInThisLevel.size() == 1) {
            System.out.print("s");
        }
        System.out.println("!");
        // run combat loop, return whether the player won or lost
        return combat(player, enemiesInThisLevel);
    }

    private boolean combat(Player player, List<Enemy> enemies) {
        boolean playerWon = true;
        boolean isLevelActive = true;
        while (isLevelActive) {
            // give player mana every turn
            if (player.getLevel() > 1) {
                player.setMana(player.getMana() + player.getFinalManaRecoveryRate());
            }
            // player selects spells and enemy to attack, and attacks
            boolean enemiesRemain = playerTurn(player, enemies);
            // if no enemies remain, win level. if enemies remain, enemies attack
            if (!enemiesRemain) {
                isLevelActive = false;
            } else {
                // enemies attack
                boolean playerSurvived = enemyTurn(player, enemies);
                for (Enemy enemy : enemies) {
                    if (enemy.getStatusEffect().equals("Freeze")) {
                        if (enemy.getFreezeCounter() == 0) {
                            enemy.setStatusEffect("");
                            System.out.println(enemy.getName() + " unfroze!");
                        }
                    }
                }
                // check if player dies
                if (!playerSurvived) {
                    System.out.println("Your HP reached 0.");
                    playerWon = false;
                    isLevelActive = false;
                }
            }
        }
        return playerWon;
    }

    private boolean playerTurn(Player player, List<Enemy> enemies) {
        boolean enemiesRemain = true;
        boolean playerTurn = true;
        while (playerTurn) {
            // display enemies, player stats, and player options
            System.out.println("==============================================================");
            for (Enemy enemy : enemies) { // display enemies
                System.out.println(enemy.getName() + "\tHP: " + enemy.getHealth() + "\t" + enemy.getStatusEffect());
            }
            System.out.println("--------------------------------------------------------------");
            System.out.println("Your HP: " + player.getHealth() + "\t\tMana: " + player.getMana()); // display player health and mana
            System.out.println("--------------------------------------------------------------");
            int spellCount = 0;
            if (!player.getSpells().isEmpty()) { // display player spells
                for (Spell spell : player.getSpells()) {
                    System.out.println("[" + (player.getSpells().indexOf(spell) + 1) + "] " + spell.getName() + " " + spell.getLevel() + " - " + spell.getDescription() + " Mana Cost: " + spell.getManaCost());
                    spellCount++;
                }
            }
            System.out.println("[0] Attack");
            System.out.println("--------------------------------------------------------------");

            // ask user to use a spell or attack
            int playerAction = promptForInput(spellCount);

            // if a spell is selected, do that spell if you have enough mana. while loop continues after
            if (playerAction > 0) {
                try {
                    doSpell(player, playerAction - 1, enemies);
                } catch (InsufficientManaException e) {
                    System.out.println("Not enough mana to cast that spell.");
                }
            }

            // if attack is selected, ask which enemy to target
            if (playerAction == 0) {
                int enemyIndexToAttack = promptWhichEnemyToTarget(enemies);
                if (enemyIndexToAttack == 0) { // if you selected to return to the previous menu, end this loop, returning to the beginning of the player turn
                    continue;
                } else { // player attacks!!!
                    enemiesRemain = attackEnemy(player, enemies, enemyIndexToAttack - 1);
                    playerTurn = false;
                }
            }
        }
        return enemiesRemain;
    }

    private void doSpell(Player player, int spellIndex, List<Enemy> enemies) throws InsufficientManaException {
        Spell spell = player.getSpells().get(spellIndex);
        if (player.getMana() < spell.getManaCost()) {
            throw new InsufficientManaException();
        }
        if (spell.getTarget().equals("Enemy")) {
            int enemyIndexToTarget = promptWhichEnemyToTarget(enemies);
            if (enemyIndexToTarget == 0) { // if you selected to return to the previous menu, end this method, which ends the loop, returning to the beginning of the player turn
                return;
            } else {
                spell.cast(enemies.get(enemyIndexToTarget - 1));
            }
        } else {
            spell.cast(player);
        }
        player.setMana(player.getMana() - spell.getManaCost());
    }

    private int promptWhichEnemyToTarget(List<Enemy> enemies) {
        System.out.println("==============================================================");
        System.out.println("Target which enemy?");
        for (int i = 1; i <= enemies.size(); i++) {
            System.out.println("[" + i + "] " + enemies.get(i - 1).getName() + "\tHP: " + enemies.get(i - 1).getHealth()+ "\t" + enemies.get(i - 1).getStatusEffect());
        }
        System.out.println("--------------------------------------------------------------");
        System.out.println("[0] Return");
        return promptForInput(enemies.size() + 1);
    }

    private boolean attackEnemy(Player player, List<Enemy> enemies, int enemyIndex) {
        Enemy targetedEnemy = enemies.get(enemyIndex);
        double damageToDeal = player.getFinalAttack() / (targetedEnemy.getFinalDefense() / 100.0);

        // take elements into account
        boolean isEnemyWeakToElement = false;
        boolean isEnemyResistantToElement = false;
        if (targetedEnemy.getElement().equals("Fire")) {
            if (player.getElement().equals("Water")) {
                isEnemyWeakToElement = true;
            }
            if (player.getElement().equals("Fire") || player.getElement().equals("Grass")) {
                isEnemyResistantToElement = true;
            }
        }
        if (targetedEnemy.getElement().equals("Water")) {
            if (player.getElement().equals("Grass")) {
                isEnemyWeakToElement = true;
            }
            if (player.getElement().equals("Fire") || player.getElement().equals("Water")) {
                isEnemyResistantToElement = true;
            }
        }
        if (targetedEnemy.getElement().equals("Grass")) {
            if (player.getElement().equals("Fire")) {
                isEnemyWeakToElement = true;
            }
            if (player.getElement().equals("Water") || player.getElement().equals("Grass")) {
                isEnemyResistantToElement = true;
            }
        }
        if (isEnemyWeakToElement) {
            damageToDeal *= 2;
        }
        if (isEnemyResistantToElement) {
            damageToDeal /= 2;
        }

        int damage = (int)Math.ceil(damageToDeal);

        int oldHealth = targetedEnemy.getHealth();
        boolean enemySurvived = targetedEnemy.damage(damage);

        // display how much damage you dealt
        System.out.println("==============================================================");
        System.out.println("You dealt " + damage + " damage to " + targetedEnemy.getName() + "! (" + oldHealth + " HP --> " + targetedEnemy.getHealth() + " HP)");

        if (enemySurvived) {
            // roll to apply elemental status effects
            if (targetedEnemy.getStatusEffect().isEmpty()) {
                if (player.getElement().equals("Fire")) {
                    int chance = new Random().nextInt(100);
                    if (chance >= 75) {
                        targetedEnemy.setStatusEffect("Burn");
                        System.out.println("Your attack burned the enemy! They will take extra damage every turn!");
                    }
                }
                if (player.getElement().equals("Water")) {
                    int chance = new Random().nextInt(100);
                    if (chance >= 75) {
                        targetedEnemy.setStatusEffect("Freeze");
                        targetedEnemy.setFreezeCounter(2);
                        System.out.println("Your attack froze the enemy! They will be unable to attack for 2 turns!");
                    }
                }
                if (player.getElement().equals("Grass")) {
                    int chance = new Random().nextInt(100);
                    if (chance >= 75) {
                        targetedEnemy.setStatusEffect("Bind");
                        System.out.println("Your attack bound the enemy! Each turn, they have a 50% chance of being unable to attack!");
                    }
                }
            }
        }

        if (!enemySurvived) { // kill enemy
            System.out.print(targetedEnemy.getName() + " was defeated!");
            // give mana
            if (player.getLevel() > 1) {
                player.setMana(player.getMana() + player.getFinalManaRecoveryRate());
                System.out.println(" You got " + player.getFinalManaRecoveryRate() + " mana!");
            } else {
                System.out.println();
            }
            enemies.remove(targetedEnemy);
        }

        // apply burn damage to all enemies that are burned, and kill enemies that are killed by burn damage
        List<Enemy> killedEnemies = new ArrayList<>();
        for (Enemy enemy : enemies) {
            if (enemy.getStatusEffect().equals("Burn")) {
                oldHealth = enemy.getHealth();
                boolean thisEnemySurvived = enemy.damage(enemy.getMaxHP() / BURN_DAMAGE);
                System.out.println(enemy.getName() + " took burn damage! + (" + oldHealth + " HP --> " + enemy.getHealth() + " HP)");
                if (!thisEnemySurvived) {
                    System.out.print(enemy.getName() + " was defeated!");
                    if (player.getLevel() > 1) {
                        player.setMana(player.getMana() + player.getFinalManaRecoveryRate());
                        System.out.println(" You got " + player.getFinalManaRecoveryRate() + " mana!");
                    } else {
                        System.out.println();
                    }
                    killedEnemies.add(enemy);
                }
            }
        }
        enemies.removeAll(killedEnemies);

        // reset player's attack and defense multipliers (and attack element)
        player.resetMultipliers();

        // return whether any enemies remain or not
        return !enemies.isEmpty();
    }

    private boolean enemyTurn(Player player, List<Enemy> enemies) {
        boolean isPlayerAlive = true;
        int totalDamage = 0;
        int oldHealth = player.getHealth();
        System.out.println("--------------------------------------------------------------");
        for (Enemy enemy : enemies) {
            // choose an attack (random for now, may implement logic later)
            if (enemy.getStatusEffect().equals("Bind")) {
                int chance = new Random().nextInt(100);
                if (chance >= 50) {
                    System.out.println(enemy.getName() + " was bound and couldn't attack!");
                    continue;
                }
            }
            if (enemy.getStatusEffect().equals("Freeze")) {
                System.out.println(enemy.getName() + " was frozen and couldn't attack!");
                enemy.setFreezeCounter(enemy.getFreezeCounter() - 1);
                continue;
            }
            int attackIndex = new Random().nextInt(enemy.getAttacks().size());
            double attackDamage = enemy.getFinalAttack() * (enemy.getAttacks().get(attackIndex).getDamage() / 100.0);
            double damageToDeal = attackDamage / (player.getFinalDefense() / 100);
            // take other effects into account
            int damage = (int)Math.floor(damageToDeal);
            totalDamage += damage;

            isPlayerAlive = player.damage(damage);

            System.out.println(enemy.getName() + " used " + enemy.getAttacks().get(attackIndex).getName() + "!");
            if (enemies.size() > 1) {
                System.out.println("You took " + damage + " damage!");
            } else {
                System.out.println("You took " + damage + " damage!" + " (" + oldHealth + " HP --> " + player.getHealth() + " HP)");
            }
        }
        // if still alive, take other damage sources into account (i.e. poison)
        if (enemies.size() > 1) {
            System.out.println("Total damage taken: " + totalDamage + " (" + oldHealth + " HP --> " + player.getHealth() + " HP)");
        }
        return isPlayerAlive;
    }

    private void levelComplete(Player player){
        System.out.println("You beat level " + player.getLevel() + "!");
        // if that was the last level, finish the game
        if (player.getLevel() == 10) {
            return;
        }
        player.setLevel(player.getLevel() + 1); // increase player's level
        chooseNewSpell(player); // let the player choose a new spell
        saveGame(player); // save game
    }
    
    private void chooseNewSpell (Player player) {
        // pick 3 random spells
        File spellFile = new File(SPELL_LIST_FILE_PATH);
        int spellPoolSize = getFileLineCount(spellFile);
        List<Spell> newSpells = new ArrayList<>();
        List<Integer> spellLines = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            try (Scanner dataInput = new Scanner(spellFile)) {
                int linesToSkip = new Random().nextInt(spellPoolSize);
                while (spellLines.contains(linesToSkip)) {
                    linesToSkip = new Random().nextInt(spellPoolSize);
                }
                spellLines.add(linesToSkip);
                for (int j = 0; j < linesToSkip; j++) {
                    dataInput.nextLine();
                }
                String lineOfInput = dataInput.nextLine();
                String[] spellInfo = lineOfInput.split("\\|");
                String spellName = spellInfo[0];
                String spellType = spellInfo[1];
                String spellTarget = spellInfo[2];
                int spellLevel = 1;
                for (Spell spell : player.getSpells()) { // if the player already has this spell, set its level to the level of the player's spell + 1
                    if (spell.getName().equals(spellName)) {
                        spellLevel = spell.getLevel() + 1;
                        break;
                    }
                }
                String spellDescription = spellInfo[3];
                int spellManaCost = Integer.parseInt(spellInfo[4]);
                if (spellType.equals("Heal")) {
                    newSpells.add(new HealSpell(spellName, "Heal", spellTarget, spellLevel, spellDescription, spellManaCost));
                }
                if (spellType.equals("Stat change")) {
                    newSpells.add(new StatChangeSpell(spellName, "Stat change", spellTarget, spellLevel, spellDescription, spellManaCost));
                }
                if (spellType.equals("Elemental")) {
                    newSpells.add(new ElementalSpell(spellName, "Elemental", spellTarget, spellLevel, spellDescription, spellManaCost));
                }
            } catch (FileNotFoundException e) {
                System.out.println("Could not find spell list file");
            }
        }
        // display spells and their descriptions
        System.out.println("--------------------------------------------------------------");
        System.out.println("Choose a new spell:");
        for (Spell spell : newSpells) {
            System.out.println("[" + newSpells.indexOf(spell) + "] " + spell.getName() + " " + spell.getLevel() + " - " + spell.getDescription() + " Mana Cost: " + spell.getManaCost());
        }
        // prompt user to select a spell
        int spellIndex = promptForInput(newSpells.size() - 1);
        Spell spellToAdd = newSpells.get(spellIndex);
        // when a spell is selected, add it to the player's list of spells
        List<Spell> newSpellList = player.getSpells();
        for (Spell spell : player.getSpells()) { // if the player already has this spell, remove the lower level spell
            if (spell.getName().equals(spellToAdd.getName())) {
                newSpellList.remove(spell);
                break;
            }
        }
        newSpellList.add(spellToAdd);
        player.setSpells(newSpellList);
    }

    private int getFileLineCount(File file) {
        int lineCount = 0;
        try (Scanner dataInput = new Scanner(file)) {
            while (dataInput.hasNextLine()) {
                dataInput.nextLine();
                lineCount++;
            }
        } catch (FileNotFoundException e) {
            System.out.println("Could not find file");
        }
        return lineCount;
    }

    private int promptForInput(int optionCount) {
        int selection = 0;
        boolean isInputValid = false;
        do {
            try {
                selection = Integer.parseInt(input.nextLine());
                if (selection >= 0 && selection <= optionCount) {
                    isInputValid = true;
                } else {
                    throw new InvalidInputException();
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please input a number.");
            } catch (InvalidInputException e) {
                System.out.println("Invalid input. Please select a valid option.");
            }
        } while (!isInputValid);
        return selection;
    }

    private void saveGame(Player player) {
        System.out.println("Saving your game data...");
        File saveData = new File(SAVE_DATA_FILE_PATH);
        try (PrintWriter dataOutput = new PrintWriter(saveData)) {
            if (!saveDataExists(saveData)) { // if save data file doesn't exist, create the file
                boolean wasFileCreated = saveData.createNewFile();
                if (wasFileCreated) {
                    System.out.println("Created new file");
                } else {
                    System.out.println("Error creating save data");
                    throw new IOException();
                }
            }
            dataOutput.println(player.getLevel()); // level
            dataOutput.println(player.getHealth()); // health
            dataOutput.println(player.getMana()); // mana
            dataOutput.println(player.getXp()); // xp
            dataOutput.println(player.getMaxHP()); // maxHP
            dataOutput.println(player.getBaseAttack()); // baseAttack
            dataOutput.println(player.getBaseDefense()); // baseDefense
            dataOutput.println(player.getBaseManaRecoveryRate()); // baseManaRecoveryRate
            for (Spell spell : player.getSpells()) { // spells
                dataOutput.println(spell.toString());
            }
        } catch (IOException e) {
            System.out.println("Error writing save data");
        }
        System.out.println("Saved your game!");
    }

    private void resetSaveData(File saveData) {
        File defaultSaveData = new File(DEFAULT_SAVE_DATA_FILE_PATH);
        try (
                Scanner dataInput = new Scanner(defaultSaveData);
                PrintWriter dataOutput = new PrintWriter(saveData)
        ) {
            while(dataInput.hasNextLine()) {
                String lineOfInput = dataInput.nextLine();
                dataOutput.println(lineOfInput.replace("mobile", "cellphone"));
            }
        } catch (FileNotFoundException e) {
            System.out.println("Error resetting save data.");
        }

    }
}
