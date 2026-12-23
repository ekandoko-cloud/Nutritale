package main;

import DummyData.*;

import java.io.*;
import java.util.*;
import java.nio.file.Files;

import minigames.GiziGame;
import minigames.QuizGame;
import models.account.AccountProfile;
import models.character.GameCharacter;
import models.character.Monster;
import models.character.PlayerCharacter;
import models.character.Skill;
import models.item.Item;
import models.item.Equipment;
import models.location.Location;
import models.quest.MainQuest;
import models.quest.Quest;
import models.quest.SubQuest;
import systems.battle.AdventureSystem;
import systems.craft.ForgeSystem;
import systems.craft.CraftingSystem;
import systems.encyclopedia.Encyclopedia;
import systems.gacha.GachaSystem;
import systems.inventory.Inventory;
import systems.save.SaveLoadSystem;
import systems.shop.Shop;
import systems.map.MapTraversal;
import systems.map.WaypointSystem;
import systems.quest.QuestTracker;
import systems.classSystem.ClassNode;
import systems.skill.SkillSystem;
import systems.skill.SkillNode;
import systems.classSystem.ClassSystem;
import systems.vault.Vault;
import systems.music.MusicPlayer;

public class App {
    //SCANNER
    public Scanner inpInt = new Scanner(System.in);
    public Scanner inpStr = new Scanner(System.in);

    //ensiklopedia
    private final HashMap<Integer, Item> ingredientAlamCatalog = inqredients_alam.getDummyIngredientsAlamMap();
    private final HashMap<Integer, Item> ingredientMonsterCatalog = inqredients_monster.getDummyIngredientsMonsterMap();
    private final HashMap<Integer, Item> ingredientConsumablesCatalog = inqredients_consumables.getDummyIngredientsConsumablesMap();
    private final HashMap<Integer, Item> consumables = DummyData.consumables.getDummyConsumablesMap();
    private final HashMap<Integer, Item> weaponCatalog = DummyData.weapon.getDummyWeaponsMap();
    private final HashMap<Integer, Item> armorCatalog = DummyData.armor.getDummyArmorsMap();
    private final HashMap<Integer, Item> accessoryCatalog = DummyData.accessory.getDummyAccessoriesMap();
    private final HashMap<Integer, systems.craft.craftingRecipe> craftingRecipes = DummyData.craftingRecipe.getDummyRecipesMap();
    private final HashMap<Integer, Location> kotaMap = kota.getDummyKotaMap();
    private final HashMap<Integer, Monster> monster = DummyData.monster.getDummyMonstersMap();
    private final HashMap<Integer, Encyclopedia> ensiklopedia = new HashMap<>();

    // Current logged-in account
    private AccountProfile currentAccount;
    private ForgeSystem forgeSystem;
    private CraftingSystem craftingSystem;
    private PlayerCharacter[] party = new PlayerCharacter[4];

    //class skills
    private static final Map<String, Skill> classSkills = new HashMap<>();

    static {
        Skill Warrior = new Skill() {
            @Override
            public void gunakanSkill(GameCharacter source, GameCharacter target) {
                if (source.getCurrentMp() < 15) {
                    System.out.println("Mana tidak cukup");
                    return;
                }
                source.setCurrentMp(source.getCurrentMp() - 15);
                target.terimaDamage(40 + Math.max(0, source.getKekuatan() / 2));
            }
        };

        Skill Knight = new Skill() {
            @Override
            public void gunakanSkill(GameCharacter source, GameCharacter target) {
                if (source.getCurrentMp() < 12) {
                    System.out.println("Mana tidak cukup");
                    return;
                }
                source.setCurrentMp(source.getCurrentMp() - 12);
                target.terimaDamage(60 + Math.max(0, source.getKekuatan() / 2));
            }
        };

        Skill Swordman = new Skill() {
            @Override
            public void gunakanSkill(GameCharacter source, GameCharacter target) {
                if (source.getCurrentMp() < 30) {
                    System.out.println("Mana tidak cukup");
                    return;
                }
                source.setCurrentMp(source.getCurrentMp() - 30);
                target.terimaDamage(150 + Math.max(0, source.getKekuatan() / 2));
            }
        };

        Skill Berseker = new Skill() {
            @Override
            public void gunakanSkill(GameCharacter source, GameCharacter target) {
                if (source.getCurrentMp() < 20) {
                    System.out.println("Mana tidak cukup");
                    return;
                }
                source.setCurrentMp(source.getCurrentMp() - 20);
                source.setCurrentHp(source.getCurrentHp() - 10);
                target.terimaDamage(200 + Math.max(0, source.getKekuatan() / 2));
            }
        };

        Skill Archer = new Skill() {
            @Override
            public void gunakanSkill(GameCharacter source, GameCharacter target) {
                if (source.getCurrentMp() < 15) {
                    System.out.println("Mana tidak cukup");
                    return;
                }
                source.setCurrentMp(source.getCurrentMp() - 15);
                target.terimaDamage(40 + Math.max(0, source.getKekuatan() / 2));
            }
        };

        Skill Scout = new Skill() {
            @Override
            public void gunakanSkill(GameCharacter source, GameCharacter target) {
                if (source.getCurrentMp() < 10) {
                    System.out.println("Mana tidak cukup");
                    return;
                }
                source.setCurrentMp(source.getCurrentMp() - 10);
                target.terimaDamage(35 + Math.max(0, source.getKekuatan() / 2));
            }
        };

        Skill Ranger = new Skill() {
            @Override
            public void gunakanSkill(GameCharacter source, GameCharacter target) {
                if (source.getCurrentMp() < 25) {
                    System.out.println("Mana tidak cukup");
                    return;
                }
                source.setCurrentMp(source.getCurrentMp() - 25);
                target.terimaDamage(55 + Math.max(0, source.getKekuatan() / 2));
            }
        };

        Skill Marksman = new Skill() {
            @Override
            public void gunakanSkill(GameCharacter source, GameCharacter target) {
                if (source.getCurrentMp() < 40) {
                    System.out.println("Mana tidak cukup");
                    return;
                }
                source.setCurrentMp(source.getCurrentMp() - 40);
                target.terimaDamage(180 + Math.max(0, source.getKekuatan() / 2));
            }
        };

        Skill Mage = new Skill() {
            @Override
            public void gunakanSkill(GameCharacter source, GameCharacter target) {
                if (source.getCurrentMp() < 15) {
                    System.out.println("Mana tidak cukup");
                    return;
                }
                source.setCurrentMp(source.getCurrentMp() - 15);
                target.terimaDamage(40 + Math.max(0, source.getKekuatan() / 2));
            }
        };

        Skill Wizard = new Skill() {
            @Override
            public void gunakanSkill(GameCharacter source, GameCharacter target) {
                if (source.getCurrentMp() < 40) {
                    System.out.println("Mana tidak cukup");
                    return;
                }
                source.setCurrentMp(source.getCurrentMp() - 40);
                target.terimaDamage(80 + Math.max(0, source.getKekuatan() / 2));
            }
        };

        Skill Archmage = new Skill() {
            @Override
            public void gunakanSkill(GameCharacter source, GameCharacter target) {
                if (source.getCurrentMp() < 65) {
                    System.out.println("Mana tidak cukup");
                    return;
                }
                source.setCurrentMp(source.getCurrentMp() - 65);
                target.terimaDamage(250 + Math.max(0, source.getKekuatan() / 2));
            }
        };

        Skill Support = new Skill() {
            @Override
            public void gunakanSkill(GameCharacter source, GameCharacter target) {
                if (source.getCurrentMp() < 20) {
                    System.out.println("Mana tidak cukup");
                    return;
                }
                source.setCurrentMp(source.getCurrentMp() - 20);
                target.setCurrentHp(Math.min(target.getMaxHp(), target.getCurrentHp() + 30));
            }
        };

        Skill Shieldman = new Skill() {
            @Override
            public void gunakanSkill(GameCharacter source, GameCharacter target) {
                if (source.getCurrentMp() < 15) {
                    System.out.println("Mana tidak cukup");
                    return;
                }
                source.setCurrentMp(source.getCurrentMp() - 15);
                source.setCurrentHp(source.getCurrentHp() + 10);
                target.setCurrentHp(Math.min(target.getMaxHp(), target.getCurrentHp() + 30));
            }
        };

        Skill Angel = new Skill() {
            @Override
            public void gunakanSkill(GameCharacter source, GameCharacter target) {
                if (source.getCurrentMp() < 25) {
                    System.out.println("Mana tidak cukup");
                    return;
                }
                source.setCurrentMp(source.getCurrentMp() - 25);
                target.setCurrentHp(Math.min(target.getMaxHp(), target.getCurrentHp() + 50));
            }
        };

        Skill Paladin = new Skill() {
            @Override
            public void gunakanSkill(GameCharacter source, GameCharacter target) {
                if (source.getCurrentMp() < 30) {
                    System.out.println("Mana tidak cukup");
                    return;
                }
                source.setCurrentMp(source.getCurrentMp() - 30);
                source.setCurrentHp(source.getCurrentHp() + 25);
                target.setCurrentHp(Math.min(target.getMaxHp(), target.getCurrentHp() + 30));
            }
        };

        Skill Archangel = new Skill() {
            @Override
            public void gunakanSkill(GameCharacter source, GameCharacter target) {
                if (source.getCurrentMp() < 60) {
                    System.out.println("Mana tidak cukup");
                    return;
                }
                source.setCurrentMp(source.getCurrentMp() - 60);
                target.setCurrentHp(Math.min(target.getMaxHp(), target.getCurrentHp() + 80));
                target.setCurrentMp(Math.min(target.getMaxMp(), target.getCurrentMp() + 30));
            }
        };

        classSkills.put("Warrior", Warrior);
        classSkills.put("Knight", Knight);
        classSkills.put("Swordsman", Swordman);
        classSkills.put("Berserker", Berseker);
        classSkills.put("Archer", Archer);
        classSkills.put("Scout", Archer);
        classSkills.put("Ranger", Archer);
        classSkills.put("Marksman", Archer);
        classSkills.put("Mage", Mage);
        classSkills.put("Wizard", Mage);
        classSkills.put("Archmage", Mage);
        classSkills.put("Sorcerer", Mage);
        classSkills.put("Support", Support);
        classSkills.put("Shieldman", Shieldman);
        classSkills.put("Angel", Angel);
        classSkills.put("Paladin", Paladin);
        classSkills.put("Archangel", Archangel);
    }

    //minigame
    QuizGame QuizGame = new QuizGame();
    GiziGame GiziGame = new GiziGame();

    //GACHA
    GachaSystem gachaSystem = new GachaSystem();

    //utk nyimpan akun
    String ACCOUNT_FILE = "src/main/accounts.txt";
    String DELIMITER = ":";
    SaveLoadSystem saveload = new SaveLoadSystem();
    String usernameLogin = "";

    //vault
    private final Vault vault = new Vault();

    //music player
    private final MusicPlayer musicPlayer = new MusicPlayer();

    // traversal map
    private MapTraversal mapTraversal;

    //waypoint system
    private WaypointSystem waypointSystem;

    public void startMenu() {
        while (true) {
            System.out.println();
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╔════════════════════════════════════════════════════════════════════════════════════╗" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "       ███╗   ██╗██╗   ██╗████████╗██████╗ ██╗████████╗ █████╗ ██╗     ███████╗     " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "       ████╗  ██║██║   ██║╚══██╔══╝██╔══██╗██║╚══██╔══╝██╔══██╗██║     ██╔════╝     " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "       ██╔██╗ ██║██║   ██║   ██║   ██████╔╝██║   ██║   ███████║██║     █████╗       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "       ██║╚██╗██║██║   ██║   ██║   ██╔══██╗██║   ██║   ██╔══██║██║     ██╔══╝       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "       ██║ ╚████║╚██████╔╝   ██║   ██║  ██║██║   ██║   ██║  ██║███████╗███████╗     " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "       ╚═╝  ╚═══╝ ╚═════╝    ╚═╝   ╚═╝  ╚═╝╚═╝   ╚═╝   ╚═╝  ╚═╝╚══════╝╚══════╝     " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + "                  *  Learn Nutrition. Grow Strong. End Hunger.  *                   " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "                          -  S E L A M A T  D A T A N G  -                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [1] Login                                                                     " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + " ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [2] Register                                                                  " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + " ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + "  >  [3] Keluar                                                                    " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + " ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + "                                     Choose an option :                             " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╚════════════════════════════════════════════════════════════════════════════════════╝" + AnsiColors.RESET);
            System.out.print(AnsiColors.SOFT_WHITE + "  >> " + AnsiColors.RESET);

            int choice = 0;
            try {
                choice = inpInt.nextInt();

                if (choice == 1) {
                    login();
                } else if (choice == 2) {
                    register();
                } else if (choice == 3) {
                    System.out.println("Thank you for playing our game.");
                    System.exit(0);
                } else {
                    System.out.println("Pilihan tidak valid. Silakan pilih 1, 2, atau 3.");
                    System.out.println();
                    continue;
                }
            } catch (Exception e) {
                System.out.println("Input tidak valid. Silakan masukkan yang sesuai.");
                System.out.println();
                inpInt.nextLine();
                startMenu();
            }
        }
    }

    public void register() {
        while (true) {
            System.out.println();
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╔════════════════════════════════════════════════════════════════════════════╗" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "     ██████╗ ███████╗ ██████╗ ██╗███████╗████████╗███████╗██████╗           " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "     ██╔══██╗██╔════╝██╔════╝ ██║██╔════╝╚══██╔══╝██╔════╝██╔══██╗          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "     ██████╔╝█████╗  ██║  ███╗██║███████╗   ██║   █████╗  ██████╔╝          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "     ██╔══██╗██╔══╝  ██║   ██║██║╚════██║   ██║   ██╔══╝  ██╔══██╗          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "     ██║  ██║███████╗╚██████╔╝██║███████║   ██║   ███████╗██║  ██║          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "     ╚═╝  ╚═╝╚══════╝ ╚═════╝ ╚═╝╚══════╝   ╚═╝   ╚══════╝╚═╝  ╚═╝          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╚════════════════════════════════════════════════════════════════════════════╝" + AnsiColors.RESET);

            System.out.println();
            System.out.print(AnsiColors.SOFT_WHITE + "Username : " + AnsiColors.RESET);
            String username = inpStr.nextLine();

            if (username.isEmpty()) {
                System.out.println("Username tidak boleh kosong");
                return;
            }

            System.out.print("Password : ");
            String password = inpStr.nextLine();

            if (password.isEmpty()) {
                System.out.println("Password tidak boleh kosong");
                return;
            }

            if (checkUsername(username)) {
                System.out.println("Username sudah terdaftar, silakan pilih username lain");
                return;
            }

            saveAcc(username, password);
            System.out.println("Registration successful.");
            System.out.println();
            return;
        }
    }

    public void login() {
        while (true) {
            System.out.println();
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╔════════════════════════════════════════════════════════════════════════════╗" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "                  ██╗      ██████╗  ██████╗ ██╗███╗   ██╗                   " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "                  ██║     ██╔═══██╗██╔════╝ ██║████╗  ██║                   " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "                  ██║     ██║   ██║██║  ███╗██║██╔██╗ ██║                   " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "                  ██║     ██║   ██║██║   ██║██║██║╚██╗██║                   " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "                  ███████╗╚██████╔╝╚██████╔╝██║██║ ╚████║                   " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "                  ╚══════╝ ╚═════╝  ╚═════╝ ╚═╝╚═╝  ╚═══╝                   " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╚════════════════════════════════════════════════════════════════════════════╝" + AnsiColors.RESET);
            System.out.println();
            System.out.print(AnsiColors.SOFT_WHITE + "Username : " + AnsiColors.RESET);
            usernameLogin = inpStr.nextLine();

            if (usernameLogin.isEmpty()) {
                System.out.println("Username tidak boleh kosong");
                return;
            }

            System.out.print("Password : ");
            String password = inpStr.nextLine();

            if (password.isEmpty()) {
                System.out.println("Password tidak boleh kosong");
                return;
            }

            if (verifyLogin(usernameLogin, password)) {
                System.out.println("Login successful. Welcome, " + usernameLogin + "!");

                AccountProfile loadedAccount = saveload.load(usernameLogin);
                if (loadedAccount != null) {
                    loadedAccount.setPassword(password);
                    ensureQuestTrackerCatalog(loadedAccount);
                    this.currentAccount = loadedAccount;
                    this.craftingSystem = null;
                    System.out.println("Save ditemukan. Data akun berhasil di-load otomatis.");
                } else {
                    PlayerCharacter[] newParty = new PlayerCharacter[4];
                    List<String> namePool = new ArrayList<>();
                    File namesFile = new File("src/main/charaNames.txt");
                    if (namesFile.exists()) {
                        try (BufferedReader brNames = new BufferedReader(new FileReader(namesFile))) {
                            String n;
                            while ((n = brNames.readLine()) != null) {
                                n = n.trim();
                                if (!n.isEmpty()) namePool.add(n);
                            }
                        } catch (IOException ex) {
                            System.out.println("Gagal membaca charaNames.txt: " + ex.getMessage());
                        }
                    }
                    Random rand = new Random();
                    for (int i = 0; i < 4; i++) {
                        String pick;
                        if (!namePool.isEmpty()) {
                            int idRandomChara = rand.nextInt(namePool.size());
                            pick = namePool.remove(idRandomChara);
                        } else {
                            pick = "Hero" + (i + 1);
                        }
                        newParty[i] = new PlayerCharacter(pick, 100, 100, 50, 50, 10, 5, 1, 0, 100, "CLASSLESS");
                    }
                    this.currentAccount = new AccountProfile(usernameLogin, password, 0, newParty, new LinkedList<>(), null);
                    ensureQuestTrackerCatalog(this.currentAccount);
                    this.craftingSystem = null;
                    try {
                        saveload.save(currentAccount);
                    } catch (Exception ex) {
                        System.out.println("Belum ada file save. 4 karakter CLASSLESS baru telah dibuat (gagal autosave: " + ex.getMessage() + ")");
                    }

                    if (ingredientAlamCatalog.isEmpty() && ingredientMonsterCatalog.isEmpty() && ingredientConsumablesCatalog.isEmpty()) {
                        System.out.println("Peringatan: data dummy ingredients gagal dimuat.");
                    }
                }

                party = (currentAccount != null && currentAccount.getParty() != null)
                        ? currentAccount.getParty()
                        : new PlayerCharacter[0];
                syncPartySkills();

                if (forgeSystem == null) {
                    forgeSystem = new ForgeSystem(currentAccount);
                } else {
                    forgeSystem.setCurrentAccount(currentAccount);
                }

                if (currentAccount != null) {
                    String savedArea = currentAccount.getAreaName();
                    if (savedArea != null && !savedArea.isEmpty()) {
                        mapTraversal = new MapTraversal(savedArea);
                    } else {
                        mapTraversal = new MapTraversal();
                    }
                    if (mapTraversal.areaSaatIni() != null) {
                        currentAccount.setAreaName(mapTraversal.areaSaatIni().getNamaLokasi());
                        currentAccount.kunjungiLokasi(mapTraversal.areaSaatIni().getNamaLokasi());
                    }

                    waypointSystem = new WaypointSystem();
                    Location currentLoc = mapTraversal.areaSaatIni();
                    if (currentLoc != null) {
                        waypointSystem.tambahLokasi(currentLoc);
                        waypointSystem.setLokasiSaatIni(currentLoc);
                    }
                    for (String locName : currentAccount.getVisitedLocationNames()) {
                        Location loc = findLocationByName(locName);
                        if (loc != null) {
                            waypointSystem.tambahLokasi(loc);
                        }
                    }
                }

                mainMenu();
                return;
            } else {
                System.out.println("Login failed. Incorrect username or password.");
                return;
            }
        }
    }

    public boolean checkUsername(String username) {
        File accFile = new File(ACCOUNT_FILE);

        if (!accFile.exists()) {
            return false;
        }

        try (BufferedReader bufferedReader = new BufferedReader(new FileReader(accFile))) {
            String line;

            while ((line = bufferedReader.readLine()) != null) {
                String[] array = line.split(DELIMITER, 2);
                if (array.length >= 1 && array[0].equals(username)) {
                    return true;
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading file");
        }

        return false;
    }

    public boolean saveAcc(String username, String password) {
        try (BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(ACCOUNT_FILE, true))) {
            bufferedWriter.write(username + DELIMITER + PasswordHasher.hash(password));
            bufferedWriter.newLine();
            return true;
        } catch (IOException e) {
            System.out.println("Error writing to file");
            return false;
        }
    }

    public boolean verifyLogin(String username, String password) {
        File accFile = new File(ACCOUNT_FILE);
        if (!accFile.exists()) return false;

        try {
            List<String> lines = Files.readAllLines(accFile.toPath());
            for (int i = 0; i < lines.size(); i++) {
                String[] parts = lines.get(i).split(DELIMITER, 2);
                if (parts.length != 2 || !parts[0].equals(username)) continue;

                if (PasswordHasher.isHashed(parts[1])) {
                    return PasswordHasher.verify(password, parts[1]);
                }
                // akun lama masih teks biasa: ubah ke hash saat login berhasil
                if (!parts[1].equals(password)) return false;
                lines.set(i, username + DELIMITER + PasswordHasher.hash(password));
                Files.write(accFile.toPath(), lines);
                return true;
            }
        } catch (IOException e) {
            System.out.println("Error reading file");
        }

        return false;
    }

    public boolean changeUsername(String oldUsername, String newUsername) {
        File accFile = new File(ACCOUNT_FILE);
        if (!accFile.exists()) return false;

        List<String> lines = new ArrayList<>();
        boolean found = false;
        try (BufferedReader br = new BufferedReader(new FileReader(accFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(DELIMITER, 2);
                if (parts.length == 2 && oldUsername != null && parts[0].trim().equals(oldUsername.trim())) {
                    lines.add(newUsername + DELIMITER + parts[1]);
                    found = true;
                } else {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            return false;
        }

        if (!found) return false;

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(accFile, false))) {
            for (String l : lines) {
                bw.write(l);
                bw.newLine();
            }
        } catch (IOException e) {
            return false;
        }

        File oldSaveFile = new File(saveload.SAVE_FOLDER + oldUsername + saveload.extension);
        if (oldSaveFile.exists()) {
            File newSaveFile = new File(saveload.SAVE_FOLDER + newUsername + saveload.extension);
            try (BufferedReader brSave = new BufferedReader(new FileReader(oldSaveFile));
                 BufferedWriter bwSave = new BufferedWriter(new FileWriter(newSaveFile))) {
                String saveLine;
                while ((saveLine = brSave.readLine()) != null) {
                    if (saveLine.startsWith("username=")) {
                        bwSave.write("username=" + newUsername);
                    } else {
                        bwSave.write(saveLine);
                    }
                    bwSave.newLine();

                }
            } catch (IOException e) {
                return false;
            }
            try {
                Files.deleteIfExists(oldSaveFile.toPath());
            } catch (IOException ex) {
                System.err.println("Warning: failed to delete old save file: " + ex.getMessage());
            }
        }

        return true;
    }

    // MAIN MENU NUTRITALE
    public void displayMainMenuValerion() {
        System.out.println();
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╔════════════════════════════════════════════════════════════════════════════════════╗" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "     ███╗   ██╗██╗   ██╗████████╗██████╗ ██╗████████╗ █████╗ ██╗     ███████╗       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "     ████╗  ██║██║   ██║╚══██╔══╝██╔══██╗██║╚══██╔══╝██╔══██╗██║     ██╔════╝       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "     ██╔██╗ ██║██║   ██║   ██║   ██████╔╝██║   ██║   ███████║██║     █████╗         " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "     ██║╚██╗██║██║   ██║   ██║   ██╔══██╗██║   ██║   ██╔══██║██║     ██╔══╝         " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "     ██║ ╚████║╚██████╔╝   ██║   ██║  ██║██║   ██║   ██║  ██║███████╗███████╗       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "     ╚═╝  ╚═══╝ ╚═════╝    ╚═╝   ╚═╝  ╚═╝╚═╝   ╚═╝   ╚═╝  ╚═╝╚══════╝╚══════╝       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + "                  *  Learn Nutrition. Grow Strong. End Hunger.  *                   " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.GREEN + AnsiColors.BOLD + "                              -  V A L E R I O N  -                               " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "  ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠═════════════════════════════════════════╦══════════════════════════════════════════╣" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 1] Play                           " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 2] Quest Tracker                   " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 3] Inventory                      " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 4] Shop                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 5] Crafting                       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 6] Forge                           " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 7] Quest Board                    " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 8] Mini Game                       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 9] Encyclopedia                   " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [10] Skill Tree                      " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [11] Class Tree                     " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [12] Gacha                           " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [13] Waypoint                       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [14] Profil Akun                     " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [15] Vault                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [16] Music Player                    " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠═════════════════════════════════════════╩══════════════════════════════════════════╣" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + "                         [17] Save Game        [18] Logout                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╚════════════════════════════════════════════════════════════════════════════════════╝" + AnsiColors.RESET);
        System.out.println();
    }

    //class tree menu
    public void classTreeMenu() {
        if (currentAccount == null) {
            System.out.println("Belum login.");
            return;
        }

        PlayerCharacter[] party = currentAccount.getParty();
        if (party == null || party.length == 0) {
            System.out.println("Tidak ada karakter pada party.");
            return;
        }

        ClassNode root = ClassSystem.getClassTreeRoot();

        while (true) {
            System.out.println();
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╔════════════════════════════════════════════════════════════════════════════════════╗" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "    ██████╗ ██╗      █████╗ ███████╗███████╗   ████████╗██████╗ ███████╗███████╗    " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "    ██╔════╝██║     ██╔══██╗██╔════╝██╔════╝   ╚══██╔══╝██╔══██╗██╔════╝██╔════╝    " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "    ██║     ██║     ███████║███████╗███████╗      ██║   ██████╔╝█████╗  █████╗      " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "    ██║     ██║     ██╔══██║╚════██║╚════██║      ██║   ██╔══██╗██╔══╝  ██╔══╝      " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "    ╚██████╗███████╗██║  ██║███████║███████║      ██║   ██║  ██║███████╗███████╗    " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "     ╚═════╝╚══════╝╚═╝  ╚═╝╚══════╝╚══════╝      ╚═╝   ╚═╝  ╚═╝╚══════╝╚══════╝    " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╚════════════════════════════════════════════════════════════════════════════════════╝" + AnsiColors.RESET);
            System.out.println();
            System.out.println("Pilih karakter (0 untuk kembali):");
            for (int i = 0; i < party.length; i++) {
                PlayerCharacter pc = party[i];
                System.out.println((i + 1) + ". " + (pc == null ? "(empty)" : pc.getNama() + " - Lvl " + pc.getLevel() + " - Class: " + pc.getNamaClass()));
            }
            System.out.print("Nomor karakter: ");

            try {
                int pick = Integer.parseInt(inpStr.nextLine().trim());
                if (pick == 0) return;
                if (pick < 1 || pick > party.length) {
                    System.out.println("Pilihan tidak valid.");
                    continue;
                }

                PlayerCharacter chosen = party[pick - 1];
                if (chosen == null) {
                    System.out.println("Slot kosong.");
                    continue;
                }

                List<ClassNode> options = ClassSystem.getAvailableClassOptions(root, chosen);
                if (options.isEmpty()) {
                    System.out.println("Tidak ada class yang tersedia saat ini.");
                    continue;
                }

                System.out.println("Available class choices for " + chosen.getNama() + ":");
                for (int j = 0; j < options.size(); j++) {
                    ClassNode c = options.get(j);
                    System.out.println((j + 1) + ". " + c.getNamaClass() + " - " + c.getDeskripsi() + " (requires lvl " + c.getSyaratLevel() + ")");
                }

                System.out.print("Pilih class (0 batal): ");
                int pickClass = Integer.parseInt(inpStr.nextLine().trim());
                if (pickClass == 0) continue;
                if (pickClass < 1 || pickClass > options.size()) {
                    System.out.println("Pilihan tidak valid.");
                    continue;
                }

                ClassNode chosenClass = options.get(pickClass - 1);
                if (chosen.getLevel() < chosenClass.getSyaratLevel()) {
                    System.out.println("Level tidak cukup.");
                    continue;
                }

                ClassSystem.applyClassToCharacter(chosenClass, chosen);
                chosen.setSkill(classSkills.get(chosenClass.getNamaClass()));
                System.out.println(chosen.getNama() + " sekarang menjadi class: " + chosenClass.getNamaClass());
            } catch (Exception e) {
                System.out.println("Input tidak valid.");
            }
        }
    }

    private void syncPartySkills() {
        if (currentAccount == null) return;
        PlayerCharacter[] p = currentAccount.getParty();
        if (p == null) return;
        for (PlayerCharacter pc : p) {
            if (pc == null) continue;
            Skill s = classSkills.get(pc.getNamaClass());
            if (s != null) pc.setSkill(s);
        }
    }

    //skill tree menu
    public void skillTreeMenu() {
        if (currentAccount == null) {
            System.out.println("Belum login.");
            return;
        }

        List<SkillNode> skills = SkillSystem.getSkillTree();
        if (skills.isEmpty()) {
            System.out.println("Tidak ada skill tree.");
            return;
        }

        if (currentAccount.getUnlockedSkillNames() != null && !currentAccount.getUnlockedSkillNames().isEmpty()) {
            SkillSystem.applySavedUnlocks(skills, currentAccount.getUnlockedSkillNames());
        }

        while (true) {
            System.out.println();
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╔════════════════════════════════════════════════════════════════════════════════════╗" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "      ███████╗██╗  ██╗██╗██╗     ██╗        ████████╗██████╗ ███████╗███████╗       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "      ██╔════╝██║ ██╔╝██║██║     ██║        ╚══██╔══╝██╔══██╗██╔════╝██╔════╝       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "      ███████╗█████╔╝ ██║██║     ██║           ██║   ██████╔╝█████╗  █████╗         " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "      ╚════██║██╔═██╗ ██║██║     ██║           ██║   ██╔══██╗██╔══╝  ██╔══╝         " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "      ███████║██║  ██╗██║███████╗███████╗      ██║   ██║  ██║███████╗███████╗       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "      ╚══════╝╚═╝  ╚═╝╚═╝╚══════╝╚══════╝      ╚═╝   ╚═╝  ╚═╝╚══════╝╚══════╝       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╚════════════════════════════════════════════════════════════════════════════════════╝" + AnsiColors.RESET);
            System.out.println();
            List<SkillNode> purchasable = SkillSystem.getAvailableSkills(skills);
            int i = 1;
            for (SkillNode s : skills) {
                if (s == null) continue;
                String status = s.isUnlocked() ? "[UNLOCKED]" : (s.isAvailable() ? "[AVAILABLE]" : "[LOCKED]");
                System.out.printf("%d. %s %s - %s (%dG)%n", i, s.getNamaSkill(), status, s.getDeskripsi(), s.getBiayaGold());
                i++;
            }

            System.out.println();
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╔════════════════════════════════════════════════════════════════════════════════════╗" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                                    " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "   ██████╗ ██╗   ██╗██████╗  ██████╗██╗  ██╗ █████╗ ███████╗███████╗                " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "   ██╔══██╗██║   ██║██╔══██╗██╔════╝██║  ██║██╔══██╗██╔════╝██╔════╝                " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "   ██████╔╝██║   ██║██████╔╝██║     ███████║███████║███████╗█████╗                  " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "   ██╔═══╝ ██║   ██║██╔══██╗██║     ██╔══██║██╔══██║╚════██║██╔══╝                  " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "   ██║     ╚██████╔╝██║  ██║╚██████╗██║  ██║██║  ██║███████║███████╗                " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "   ╚═╝      ╚═════╝ ╚═╝  ╚═╝ ╚═════╝╚═╝  ╚═╝╚═╝  ╚═╝╚══════╝╚══════╝                " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                                    " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                                    " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [1] Purchase / Unlock                                                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                                    " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + "  >  [2] Back to Main Menu                                                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                                    " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + "                              Choose an option :                                    " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╚════════════════════════════════════════════════════════════════════════════════════╝" + AnsiColors.RESET);
            System.out.print(AnsiColors.SOFT_WHITE + "  >> " + AnsiColors.RESET);
            int choice = 0;

            try {
                choice = inpInt.nextInt();
                if (choice == 1) {
                    if (purchasable.isEmpty()) {
                        System.out.println("Tidak ada skill yang tersedia untuk dibeli.");
                        continue;
                    }

                    System.out.println("Pilih skill untuk dibeli:");
                    for (int j = 0; j < purchasable.size(); j++) {
                        SkillNode s = purchasable.get(j);
                        System.out.printf("%d. %s - %s (%dG)%n", j + 1, s.getNamaSkill(), s.getDeskripsi(), s.getBiayaGold());
                    }
                    System.out.print("Nomor (0 batal): ");

                    try {
                        int pick = Integer.parseInt(inpStr.nextLine().trim());
                        if (pick == 0) continue;
                        if (pick < 1 || pick > purchasable.size()) {
                            System.out.println("Pilihan tidak valid.");
                            continue;
                        }

                        SkillNode chosen = purchasable.get(pick - 1);
                        if (currentAccount.getTotalGold() < chosen.getBiayaGold()) {
                            System.out.println("Gold tidak mencukupi.");
                            continue;
                        }

                        SkillSystem.unlockSkill(currentAccount, chosen);
                        System.out.println("Skill " + chosen.getNamaSkill() + " berhasil di-unlock!");
                    } catch (Exception e) {
                        System.out.println("Input tidak valid.");
                    }
                } else if (choice == 2) {
                    return;
                } else {
                    System.out.println(INVALID_INPUT_BOX);

                }
            } catch (Exception e) {
                inpInt.nextLine();
                System.out.println(INVALID_INPUT_BOX);
            }
        }
    }

    public void displayMenuAsgard() {
        System.out.println();
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╔════════════════════════════════════════════════════════════════════════════════════╗" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "     ███╗   ██╗██╗   ██╗████████╗██████╗ ██╗████████╗ █████╗ ██╗     ███████╗       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "     ████╗  ██║██║   ██║╚══██╔══╝██╔══██╗██║╚══██╔══╝██╔══██╗██║     ██╔════╝       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "     ██╔██╗ ██║██║   ██║   ██║   ██████╔╝██║   ██║   ███████║██║     █████╗         " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "     ██║╚██╗██║██║   ██║   ██║   ██╔══██╗██║   ██║   ██╔══██║██║     ██╔══╝         " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "     ██║ ╚████║╚██████╔╝   ██║   ██║  ██║██║   ██║   ██║  ██║███████╗███████╗       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "     ╚═╝  ╚═══╝ ╚═════╝    ╚═╝   ╚═╝  ╚═╝╚═╝   ╚═╝   ╚═╝  ╚═╝╚══════╝╚══════╝       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + "                  *  Learn Nutrition. Grow Strong. End Hunger.  *                   " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.RED + AnsiColors.BOLD + "                              -  A S G A R D  -                               " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "  ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠═════════════════════════════════════════╦══════════════════════════════════════════╣" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 1] Play                           " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 2] Quest Tracker                   " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 3] Inventory                      " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 4] Shop                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 5] Crafting                       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 6] Forge                           " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 7] Quest Board                    " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 8] Mini Game                       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 9] Encyclopedia                   " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [10] Skill Tree                      " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [11] Class Tree                     " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [12] Gacha                           " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [13] Waypoint                       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [14] Profil Akun                     " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠═════════════════════════════════════════╦══════════════════════════════════════════╣" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [15] Vault                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [16] Music Player                    " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠═════════════════════════════════════════╩══════════════════════════════════════════╣" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + "                         [17] Save Game        [18] Logout                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╚════════════════════════════════════════════════════════════════════════════════════╝" + AnsiColors.RESET);
        System.out.println();
    }

    public void displayMenuGrandis() {
        System.out.println();
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╔════════════════════════════════════════════════════════════════════════════════════╗" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "  ███╗   ██╗██╗   ██╗████████╗██████╗ ██╗████████╗ █████╗ ██╗     ███████╗          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "  ████╗  ██║██║   ██║╚══██╔══╝██╔══██╗██║╚══██╔══╝██╔══██╗██║     ██╔════╝          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "  ██╔██╗ ██║██║   ██║   ██║   ██████╔╝██║   ██║   ███████║██║     █████╗            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "  ██║╚██╗██║██║   ██║   ██║   ██╔══██╗██║   ██║   ██╔══██║██║     ██╔══╝            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "  ██║ ╚████║╚██████╔╝   ██║   ██║  ██║██║   ██║   ██║  ██║███████╗███████╗          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "  ╚═╝  ╚═══╝ ╚═════╝    ╚═╝   ╚═╝  ╚═╝╚═╝   ╚═╝   ╚═╝  ╚═╝╚══════╝╚══════╝          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + "                  *  Learn Nutrition. Grow Strong. End Hunger.  *                   " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.YELLOW + AnsiColors.BOLD + "                              -  G R A N D I S  -                               " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "  ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠═════════════════════════════════════════╦══════════════════════════════════════════╣" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 1] Play                           " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 2] Quest Tracker                   " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 3] Inventory                      " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 4] Shop                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 5] Crafting                       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 6] Forge                           " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 7] Quest Board                    " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 8] Mini Game                       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 9] Encyclopedia                   " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [10] Skill Tree                      " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [11] Class Tree                     " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [12] Gacha                           " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [13] Waypoint                       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [14] Profil Akun                     " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠═════════════════════════════════════════╦══════════════════════════════════════════╣" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [15] Vault                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [16] Music Player                    " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠═════════════════════════════════════════╩══════════════════════════════════════════╣" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + "                         [17] Save Game        [18] Logout                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╚════════════════════════════════════════════════════════════════════════════════════╝" + AnsiColors.RESET);
        System.out.println();
    }

    public void displayMenuLumina() {
        System.out.println();
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╔════════════════════════════════════════════════════════════════════════════════════╗" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "  ███╗   ██╗██╗   ██╗████████╗██████╗ ██╗████████╗ █████╗ ██╗     ███████╗          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "  ████╗  ██║██║   ██║╚══██╔══╝██╔══██╗██║╚══██╔══╝██╔══██╗██║     ██╔════╝          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "  ██╔██╗ ██║██║   ██║   ██║   ██████╔╝██║   ██║   ███████║██║     █████╗            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "  ██║╚██╗██║██║   ██║   ██║   ██╔══██╗██║   ██║   ██╔══██║██║     ██╔══╝            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "  ██║ ╚████║╚██████╔╝   ██║   ██║  ██║██║   ██║   ██║  ██║███████╗███████╗          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "  ╚═╝  ╚═══╝ ╚═════╝    ╚═╝   ╚═╝  ╚═╝╚═╝   ╚═╝   ╚═╝  ╚═╝╚══════╝╚══════╝          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + "                  *  Learn Nutrition. Grow Strong. End Hunger.  *                   " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.CYAN + AnsiColors.BOLD + "                              -  L U M I N A  -                               " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "  ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠═════════════════════════════════════════╦══════════════════════════════════════════╣" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 1] Play                           " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 2] Quest Tracker                   " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 3] Inventory                      " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 4] Shop                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 5] Crafting                       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 6] Forge                           " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 7] Quest Board                    " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 8] Mini Game                       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 9] Encyclopedia                   " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [10] Skill Tree                      " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [11] Class Tree                     " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [12] Gacha                           " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [13] Waypoint                       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [14] Profil Akun                     " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠═════════════════════════════════════════╦══════════════════════════════════════════╣" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [15] Vault                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [16] Music Player                    " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠═════════════════════════════════════════╩══════════════════════════════════════════╣" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + "                         [17] Save Game        [18] Logout                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╚════════════════════════════════════════════════════════════════════════════════════╝" + AnsiColors.RESET);
        System.out.println();
    }

    public void displayMenuAldoria() {
        System.out.println();
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╔════════════════════════════════════════════════════════════════════════════════════╗" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "  ███╗   ██╗██╗   ██╗████████╗██████╗ ██╗████████╗ █████╗ ██╗     ███████╗          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "  ████╗  ██║██║   ██║╚══██╔══╝██╔══██╗██║╚══██╔══╝██╔══██╗██║     ██╔════╝          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "  ██╔██╗ ██║██║   ██║   ██║   ██████╔╝██║   ██║   ███████║██║     █████╗            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "  ██║╚██╗██║██║   ██║   ██║   ██╔══██╗██║   ██║   ██╔══██║██║     ██╔══╝            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "  ██║ ╚████║╚██████╔╝   ██║   ██║  ██║██║   ██║   ██║  ██║███████╗███████╗          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "  ╚═╝  ╚═══╝ ╚═════╝    ╚═╝   ╚═╝  ╚═╝╚═╝   ╚═╝   ╚═╝  ╚═╝╚══════╝╚══════╝          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + "                  *  Learn Nutrition. Grow Strong. End Hunger.  *                   " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "                              -  A L D O R I A  -                               " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "  ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠═════════════════════════════════════════╦══════════════════════════════════════════╣" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 1] Play                           " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 2] Quest Tracker                   " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 3] Inventory                      " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 4] Shop                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 5] Crafting                       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 6] Forge                           " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 7] Quest Board                    " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 8] Mini Game                       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [ 9] Encyclopedia                   " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [10] Skill Tree                      " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [11] Class Tree                     " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [12] Gacha                           " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [13] Waypoint                       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [14] Profil Akun                     " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠═════════════════════════════════════════╦══════════════════════════════════════════╣" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [15] Vault                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [16] Music Player                    " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                         ║                                          ║" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠═════════════════════════════════════════╩══════════════════════════════════════════╣" + AnsiColors.RESET);
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + "                         [17] Save Game        [18] Logout                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
        ;
        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╚════════════════════════════════════════════════════════════════════════════════════╝" + AnsiColors.RESET);
        System.out.println();
    }

    private String getActiveAreaName() {
        if (mapTraversal != null && mapTraversal.areaSaatIni() != null) {
            return mapTraversal.areaSaatIni().getNamaLokasi();
        }

        if (currentAccount != null && currentAccount.getAreaName() != null && !currentAccount.getAreaName().isEmpty()) {
            return currentAccount.getAreaName();
        }

        return "Valerion";
    }

    private void displayMainMenuForCurrentArea() {
        String areaName = getActiveAreaName();

        if (areaName.equalsIgnoreCase("Asgard")) {
            displayMenuAsgard();
        } else if (areaName.equalsIgnoreCase("Grandis")) {
            displayMenuGrandis();
        } else if (areaName.equalsIgnoreCase("Lumina")) {
            displayMenuLumina();
        } else if (areaName.equalsIgnoreCase("Aldoria")) {
            displayMenuAldoria();
        } else {
            displayMainMenuValerion();
        }
    }

    public static final String INVALID_INPUT_BOX =
            "\n" +
                    AnsiColors.RED + AnsiColors.BOLD + "╔══════════════════════════════════════════════════════════════════════════╗" + AnsiColors.RESET + "\n" +
                    AnsiColors.RED + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                          " + AnsiColors.RED + AnsiColors.BOLD + "║" + AnsiColors.RESET + "\n" +
                    AnsiColors.RED + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.RED + AnsiColors.BOLD + "            ██╗███╗   ██╗██╗   ██╗ █████╗ ██╗     ██╗██████╗              " + AnsiColors.RED + AnsiColors.BOLD + "║" + AnsiColors.RESET + "\n" +
                    AnsiColors.RED + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.RED + AnsiColors.BOLD + "            ██║████╗  ██║██║   ██║██╔══██╗██║     ██║██╔══██╗             " + AnsiColors.RED + AnsiColors.BOLD + "║" + AnsiColors.RESET + "\n" +
                    AnsiColors.RED + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.RED + AnsiColors.BOLD + "            ██║██╔██╗ ██║██║   ██║███████║██║     ██║██║  ██║             " + AnsiColors.RED + AnsiColors.BOLD + "║" + AnsiColors.RESET + "\n" +
                    AnsiColors.RED + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.RED + AnsiColors.BOLD + "            ██║██║╚██╗██║╚██╗ ██╔╝██╔══██║██║     ██║██║  ██║             " + AnsiColors.RED + AnsiColors.BOLD + "║" + AnsiColors.RESET + "\n" +
                    AnsiColors.RED + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.RED + AnsiColors.BOLD + "            ██║██║ ╚████║ ╚████╔╝ ██║  ██║███████╗██║██████╔╝             " + AnsiColors.RED + AnsiColors.BOLD + "║" + AnsiColors.RESET + "\n" +
                    AnsiColors.RED + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.RED + AnsiColors.BOLD + "            ╚═╝╚═╝  ╚═══╝  ╚═══╝  ╚═╝  ╚═╝╚══════╝╚═╝╚═════╝              " + AnsiColors.RED + AnsiColors.BOLD + "║" + AnsiColors.RESET + "\n" +
                    AnsiColors.RED + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                          " + AnsiColors.RED + AnsiColors.BOLD + "║" + AnsiColors.RESET + "\n" +
                    AnsiColors.RED + AnsiColors.BOLD + "╠══════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET + "\n" +
                    AnsiColors.RED + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.RED + "               Masukkan input yang tersedia pada menu!                    " + AnsiColors.RED + AnsiColors.BOLD + "║" + AnsiColors.RESET + "\n" +
                    AnsiColors.RED + AnsiColors.BOLD + "╚══════════════════════════════════════════════════════════════════════════╝" + AnsiColors.RESET + "\n";

    public void mainMenu() {
        while (true) {
            displayMainMenuForCurrentArea();
            System.out.print("Choose an option: ");
            int choice;

            try {
                choice = inpInt.nextInt();

                if (choice == 1) {
                    mapTraversalMenu();
                } else if (choice == 2) {
                    MainQuest.displayQuestTracker(currentAccount.getQuestTracker());
                    SubQuest.displayQuestTracker(currentAccount.getQuestTracker());
                    MainQuest.displayCompletedQuests(currentAccount.getQuestTracker());
                } else if (choice == 3) {
                    inventoryMenu();
                } else if (choice == 4) {
                    shop1();
                } else if (choice == 5) {
                    craftingMenu();
                } else if (choice == 6) {
                    forgeMenu();
                } else if (choice == 7) {
                    questBoardMenu();
                } else if (choice == 8) {
                    miniGameMenu();
                } else if (choice == 9) {
                    ensiklopediaMenu();
                } else if (choice == 10) {
                    skillTreeMenu();
                } else if (choice == 11) {
                    classTreeMenu();
                } else if (choice == 12) {
                    gachaMenu();
                } else if (choice == 13) {
                    waypointMenu();
                } else if (choice == 14) {
                    accProfileMenu();
                } else if (choice == 15) {
                    vaultMenu();
                } else if (choice == 16) {
                    musicPlayerMenu();
                } else if (choice == 17) {
                    if (currentAccount != null) {
                        ;
                        saveload.save(currentAccount);
                        System.out.println("Game saved successfully.");
                    } else {
                        System.out.println("No account loaded to save.");
                    }
                } else if (choice == 18) {
                    if (currentAccount != null) {
                        saveload.save(currentAccount);
                        System.out.println("Logging out...");
                    } else {
                        System.out.println("Logging out...");
                    }
                    currentAccount = null;
                    usernameLogin = "";
                    craftingSystem = null;
                    party = new PlayerCharacter[0];
                    if (forgeSystem != null) forgeSystem.setCurrentAccount(null);
                    startMenu();
                } else {
                    System.out.println("Pilihan tidak valid. Silakan pilih sesuai dengan index yang tersedia.");
                    continue;
                }
            } catch (Exception e) {
                inpInt.nextLine();
                System.out.println("Invalid Input");
                continue;
            }
        }
    }

    //ensiklopedia
    private Encyclopedia ensiklopediaInstance;

    public void ensiklopediaInit() {
        if (ensiklopediaInstance == null) {
            ensiklopediaInstance = new Encyclopedia();

            for (Map.Entry<Integer, Monster> entry : monster.entrySet()) {
                String k = entry.getValue().getNama();
                Object v = entry.getValue();
                ensiklopediaInstance.getIndexMonster().put(k, v);
                ensiklopediaInstance.getIndexUtama().put(k, v);
            }
            for (Map.Entry<Integer, Item> entry : ingredientAlamCatalog.entrySet()) {
                String k = entry.getValue().getNamaItem();
                Object v = entry.getValue();
                ensiklopediaInstance.getIndexIngredientAlam().put(k, v);
                ensiklopediaInstance.getIndexUtama().put(k, v);
            }
            for (Map.Entry<Integer, Item> entry : ingredientMonsterCatalog.entrySet()) {
                String k = entry.getValue().getNamaItem();
                Object v = entry.getValue();
                ensiklopediaInstance.getIndexIngredientMonster().put(k, v);
                ensiklopediaInstance.getIndexUtama().put(k, v);
            }
            for (Map.Entry<Integer, Item> entry : ingredientConsumablesCatalog.entrySet()) {
                String k = entry.getValue().getNamaItem();
                Object v = entry.getValue();
                ensiklopediaInstance.getIndexIngredientConsumables().put(k, v);
                ensiklopediaInstance.getIndexUtama().put(k, v);
            }
            for (Map.Entry<Integer, Item> entry : consumables.entrySet()) {
                String k = entry.getValue().getNamaItem();
                Object v = entry.getValue();
                ensiklopediaInstance.getIndexConsumables().put(k, v);
                ensiklopediaInstance.getIndexUtama().put(k, v);
            }
            for (Map.Entry<Integer, Item> entry : weaponCatalog.entrySet()) {
                String k = entry.getValue().getNamaItem();
                Object v = entry.getValue();
                ensiklopediaInstance.getIndexWeapon().put(k, v);
                ensiklopediaInstance.getIndexUtama().put(k, v);
            }
            for (Map.Entry<Integer, Item> entry : armorCatalog.entrySet()) {
                String k = entry.getValue().getNamaItem();
                Object v = entry.getValue();
                ensiklopediaInstance.getIndexArmor().put(k, v);
                ensiklopediaInstance.getIndexUtama().put(k, v);
            }
            for (Map.Entry<Integer, Item> entry : accessoryCatalog.entrySet()) {
                String k = entry.getValue().getNamaItem();
                Object v = entry.getValue();
                ensiklopediaInstance.getIndexAccessory().put(k, v);
                ensiklopediaInstance.getIndexUtama().put(k, v);
            }
            for (Map.Entry<Integer, Location> entry : kotaMap.entrySet()) {
                String k = entry.getValue().getNamaLokasi();
                Object v = entry.getValue();
                ensiklopediaInstance.getIndexLokasi().put(k, v);
                ensiklopediaInstance.getIndexUtama().put(k, v);
            }
            for (Map.Entry<Integer, systems.craft.craftingRecipe> entry : craftingRecipes.entrySet()) {
                String k = entry.getValue().getRecipeName();
                Object v = entry.getValue();
                ensiklopediaInstance.getIndexResep().put(k, v);
                ensiklopediaInstance.getIndexUtama().put(k, v);
            }
            ClassNode classTreeRoot = DummyData.classtree.generateClassTree();
            ensiklopediaInstance.setClassTreeRoot(classTreeRoot);
            for (Map.Entry<String, Object> entry : ensiklopediaInstance.getIndexClassTree().entrySet()) {
                ensiklopediaInstance.getIndexUtama().put(entry.getKey(), entry.getValue());
            }
            List<SkillNode> skillTreeNodes = DummyData.skilltree.generateSkillTree();
            ensiklopediaInstance.setSkillTreeList(skillTreeNodes);
            for (Map.Entry<String, Object> entry : ensiklopediaInstance.getIndexSkillTree().entrySet()) {
                ensiklopediaInstance.getIndexUtama().put(entry.getKey(), entry.getValue());
            }
            ensiklopedia.put(1, ensiklopediaInstance);
        }
    }

    public void ensiklopediaMenu() {
        ensiklopediaInit();
        Encyclopedia e = ensiklopediaInstance;

        while (true) {
            System.out.println();
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╔══════════════════════════════════════════════════════════════════════════════════════════════════╗" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                                                  " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "  ███████╗███╗   ██╗ ██████╗██╗   ██╗ ██████╗██╗      ██████╗ ██████╗ ███████╗██████╗ ██╗ █████╗  " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "  ██╔════╝████╗  ██║██╔════╝╚██╗ ██╔╝██╔════╝██║     ██╔═══██╗██╔══██╗██╔════╝██╔══██╗██║██╔══██╗ " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "  █████╗  ██╔██╗ ██║██║      ╚████╔╝ ██║     ██║     ██║   ██║██████╔╝█████╗  ██║  ██║██║███████║ " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "  ██╔══╝  ██║╚██╗██║██║       ╚██╔╝  ██║     ██║     ██║   ██║██╔═══╝ ██╔══╝  ██║  ██║██║██╔══██║ " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "  ███████╗██║ ╚████║╚██████╗   ██║   ╚██████╗███████╗╚██████╔╝██║     ███████╗██████╔╝██║██║  ██║ " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "  ╚══════╝╚═╝  ╚═══╝ ╚═════╝   ╚═╝    ╚═════╝╚══════╝ ╚═════╝ ╚═╝     ╚══════╝╚═════╝ ╚═╝╚═╝  ╚═╝ " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                                                  " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠══════════════════════════════════════════════╦═══════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [1]  Monster                             " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [2]  Ingredient Alam                        " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "  ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + " ".repeat(46) + "║" + " ".repeat(49) + "  ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [3]  Ingredient Monster                  " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [4]  Ingredient Consumables                 " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "  ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + " ".repeat(46) + "║" + " ".repeat(49) + "  ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [5]  Consumables                         " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [6]  Weapon                                 " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "  ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + " ".repeat(46) + "║" + " ".repeat(49) + "  ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [7]  Armor                               " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [8]  Accessory                              " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "  ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + " ".repeat(46) + "║" + " ".repeat(49) + "  ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [9]  Location                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [10] Crafting Recipes                       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "  ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + " ".repeat(46) + "║" + " ".repeat(49) + "  ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [11] Class Tree                      " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "    ║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [12] Skill Tree                      " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "         ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + " ".repeat(46) + "║" + " ".repeat(49) + "  ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [13] Search Keyword                      " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + "  >  [14] Back to Main Menu                      " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "  ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╚══════════════════════════════════════════════╩═══════════════════════════════════════════════════╝" + AnsiColors.RESET);
            System.out.println();
            System.out.print(AnsiColors.SOFT_WHITE + "Choose an option: " + AnsiColors.RESET);

            try {
                int choice = inpInt.nextInt();
                if (choice == 1) {
                    e.displayMonsterSector();
                    encyclopediaSubMenu(e, e.getIndexMonster());
                } else if (choice == 2) {
                    e.displayIngredientAlamSector();
                    encyclopediaSubMenu(e, e.getIndexIngredientAlam());
                } else if (choice == 3) {
                    e.displayIngredientMonsterSector();
                    encyclopediaSubMenu(e, e.getIndexIngredientMonster());
                } else if (choice == 4) {
                    e.displayIngredientConsumablesSector();
                    encyclopediaSubMenu(e, e.getIndexIngredientConsumables());
                } else if (choice == 5) {
                    e.displayConsumablesSector();
                    encyclopediaSubMenu(e, e.getIndexConsumables());
                } else if (choice == 6) {
                    e.displayWeaponSector();
                    encyclopediaSubMenu(e, e.getIndexWeapon());
                } else if (choice == 7) {
                    e.displayArmorSector();
                    encyclopediaSubMenu(e, e.getIndexArmor());
                } else if (choice == 8) {
                    e.displayAccessorySector();
                    encyclopediaSubMenu(e, e.getIndexAccessory());
                } else if (choice == 9) {
                    e.displayLocationSector();
                    encyclopediaSubMenu(e, e.getIndexLokasi());
                } else if (choice == 10) {
                    e.displayRecipeSector();
                    encyclopediaSubMenu(e, e.getIndexResep());
                } else if (choice == 11) {
                    e.displayClassTreeSector();
                    encyclopediaSubMenu(e, e.getIndexClassTree());
                } else if (choice == 12) {
                    e.displaySkillTreeSector();
                    encyclopediaSubMenu(e, e.getIndexSkillTree());
                } else if (choice == 13) {
                    e.searchEncyclopedia(inpStr);
                } else if (choice == 14) {
                    return;
                } else {
                    System.out.println(INVALID_INPUT_BOX);
                }
            } catch (Exception ex) {
                inpInt.nextLine();
                System.out.println(INVALID_INPUT_BOX);
            }
        }
    }

    private HashMap<Integer, Object> convertToIntegerKeyedMap(HashMap<String, Object> stringKeyedMap) {
        HashMap<Integer, Object> integerKeyedMap = new HashMap<>();
        int index = 1;
        for (Map.Entry<String, Object> entry : stringKeyedMap.entrySet()) {
            integerKeyedMap.put(index, entry.getValue());
            index++;
        }
        return integerKeyedMap;
    }

    public void encyclopediaSubMenu(Encyclopedia e, HashMap<String, Object> sectorIndex) {
        HashMap<Integer, Object> indexedMap = convertToIntegerKeyedMap(sectorIndex);

        while (true) {
            System.out.println();
            System.out.println(AnsiColors.CYAN + AnsiColors.BOLD + "╔════════════════════════════════════════════════════════════════╗" + AnsiColors.RESET);
            System.out.println(AnsiColors.CYAN + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.YELLOW + "                      DETAIL ITEM MENU                          " + AnsiColors.CYAN + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.CYAN + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.CYAN + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.GREEN + "  [1] Check Details                                             " + AnsiColors.CYAN + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.CYAN + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.GREEN + "  [2] Back to Encyclopedia                                      " + AnsiColors.CYAN + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.CYAN + AnsiColors.BOLD + "╚════════════════════════════════════════════════════════════════╝" + AnsiColors.RESET);
            System.out.print("Pilih: ");

            try {
                int pilih = inpInt.nextInt();

                if (pilih == 1) {
                    System.out.print("Masukkan Nomor: ");
                    int itemIndex = inpInt.nextInt();

                    Object found = indexedMap.get(itemIndex);

                    if (found != null) {
                        System.out.println();
                        e.displayDetail(found);
                        System.out.println();
                    } else {
                        System.out.println(INVALID_INPUT_BOX);
                    }
                } else if (pilih == 2) {
                    return;
                } else {
                    System.out.println(INVALID_INPUT_BOX);
                }
            } catch (Exception ex) {
                inpInt.nextLine();
                System.out.println(INVALID_INPUT_BOX);
            }
        }
    }

    //GACHA MENU
    public void gachaMenu() {
        while (true) {
            System.out.println();
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╔════════════════════════════════════════════════════════════════════════════╗" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "                    ██████╗  █████╗  ██████╗██╗  ██╗ █████╗                 " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "                   ██╔════╝ ██╔══██╗██╔════╝██║  ██║██╔══██╗                " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "                   ██║  ███╗███████║██║     ███████║███████║                " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "                   ██║   ██║██╔══██║██║     ██╔══██║██╔══██║                " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "                   ╚██████╔╝██║  ██║╚██████╗██║  ██║██║  ██║                " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "                    ╚═════╝ ╚═╝  ╚═╝ ╚═════╝╚═╝  ╚═╝╚═╝  ╚═╝                " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + "                  - - -  S E L A M A T  D A T A N G  - - -                  " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "                       >  [ 1] Cek Daftar Hadiah                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "                       >  [ 2] Pull 1x   (50 Gold)                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "                       >  [ 3] Pull 10x  (500 Gold)                         " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + "                       >  [ 4] Back to Main Menu                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + "                          Choose an option :                                " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╚════════════════════════════════════════════════════════════════════════════╝" + AnsiColors.RESET);
            System.out.print(AnsiColors.SOFT_WHITE + "  >> " + AnsiColors.RESET);
            System.out.println();

            try {
                int choice = inpInt.nextInt();

                if (choice == 1) {
                    gachaSystem.tampilkanDaftarHadiah();
                } else if (choice == 2) {
                    Item hasil = gachaSystem.pull(currentAccount);
                    if (hasil != null) {
                        System.out.println(AnsiColors.GREEN + "Kamu mendapatkan: " + hasil.getNamaItem() + AnsiColors.RESET);
                    } else {
                        System.out.println(AnsiColors.RED_BRIGHT + "Gacha gagal. Gold tidak cukup, inventory penuh, atau data hadiah kosong." + AnsiColors.RESET);
                    }
                } else if (choice == 3) {
                    Item[] hasil = gachaSystem.pullTen(currentAccount);
                    if (hasil != null) {
                        System.out.println(AnsiColors.GREEN + "Hasil Pull 10x:");
                        for (int i = 0; i < hasil.length; i++) {
                            System.out.println((i + 1) + ". " + (hasil[i] == null ? "-" : hasil[i].getNamaItem()));
                        }
                    } else {
                        System.out.println(AnsiColors.RED_BRIGHT + "Gacha gagal. Gold tidak cukup, inventory penuh, atau data hadiah kosong." + AnsiColors.RESET);
                    }
                } else if (choice == 4) {
                    mainMenu();
                }
            } catch (Exception e) {
                inpInt.nextLine();
                System.out.print(INVALID_INPUT_BOX);
            }
        }
    }

    //MINI GAME MENU
    public void miniGameMenu() {
        while (true) {
            System.out.println();
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╔════════════════════════════════════════════════════════════════════════════════════╗" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "         ███╗   ███╗██╗███╗   ██╗██╗    ██████╗  █████╗  ███╗   ███╗███████╗        " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "         ████╗ ████║██║████╗  ██║██║    ██╔════╝ ██╔══██╗████╗ ████║██╔════╝        " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "         ██╔████╔██║██║██╔██╗ ██║██║    ██║  ███╗███████║██╔████╔██║█████╗          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "         ██║╚██╔╝██║██║██║╚██╗██║██║    ██║   ██║██╔══██║██║╚██╔╝██║██╔══╝          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "         ██║ ╚═╝ ██║██║██║ ╚████║██║    ╚██████╔╝██║  ██║██║ ╚═╝ ██║███████╗        " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "         ╚═╝     ╚═╝╚═╝╚═╝  ╚═══╝╚═╝     ╚═════╝ ╚═╝  ╚═╝╚═╝     ╚═╝╚══════╝        " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "                              - M I N I   G A M E S -                               " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [1] Quiz Game                                                                 " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + " ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [2] Gizi Game                                                                 " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + " ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + "  >  [3] Back to Main Menu                                                         " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + " ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + "                                 Choose an option :                                 " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╚════════════════════════════════════════════════════════════════════════════════════╝" + AnsiColors.RESET);
            System.out.print(AnsiColors.SOFT_WHITE + "  >> " + AnsiColors.RESET);

            try {
                int choice = inpInt.nextInt();

                if (choice == 1) {
                    inpInt.nextLine();
                    QuizGame.startGame(currentAccount);
                } else if (choice == 2) {
                    inpInt.nextLine();
                    GiziGame.startGame(currentAccount);
                } else if (choice == 3) {
                    return;
                } else {
                    System.out.println(INVALID_INPUT_BOX);
                    continue;
                }
            } catch (Exception e) {
                inpInt.nextLine();
                System.out.println(INVALID_INPUT_BOX);
                continue;
            }
        }

    }

    // map traversal
    public void mapTraversalMenu() {
        if (mapTraversal == null) {
            if (currentAccount != null && currentAccount.getAreaName() != null && !currentAccount.getAreaName().isEmpty()) {
                mapTraversal = new MapTraversal(currentAccount.getAreaName());
            } else {
                mapTraversal = new MapTraversal();
            }
            if (currentAccount != null && mapTraversal.areaSaatIni() != null) {
                currentAccount.setAreaName(mapTraversal.areaSaatIni().getNamaLokasi());
            }
        }

        if (waypointSystem == null) {
            waypointSystem = new WaypointSystem();
            Location currentLocWP = mapTraversal.areaSaatIni();
            if (currentLocWP != null) {
                waypointSystem.tambahLokasi(currentLocWP);
                waypointSystem.setLokasiSaatIni(currentLocWP);
            }
            if (currentAccount != null) {
                for (String locName : currentAccount.getVisitedLocationNames()) {
                    Location loc = findLocationByName(locName);
                    if (loc != null) waypointSystem.tambahLokasi(loc);
                }
            }
        }

        Location currentLoc = mapTraversal.areaSaatIni();
        if (currentLoc != null) {
            waypointSystem.tambahLokasi(currentLoc);
            waypointSystem.setLokasiSaatIni(currentLoc);
        }

        while (true) {
            System.out.println();
            currentLoc = mapTraversal.areaSaatIni();
            System.out.println("Current area: " + (currentLoc == null ? "Unknown" : currentLoc.getNamaLokasi()));
            if (currentLoc != null && currentLoc.getDeskripsiLokasi() != null && !currentLoc.getDeskripsiLokasi().isEmpty()) {
                System.out.println(currentLoc.getDeskripsiLokasi());
            }
            System.out.println();
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╔════════════════════════════════════════════════════════════════════════════════════╗" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "                         ██████╗ ██╗      █████╗ ██╗   ██╗                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "                         ██╔══██╗██║     ██╔══██╗╚██╗ ██╔╝                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "                         ██████╔╝██║     ███████║ ╚████╔╝                           " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "                         ██╔═══╝ ██║     ██╔══██║  ╚██╔╝                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "                         ██║     ███████╗██║  ██║   ██║                             " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "                         ╚═╝     ╚══════╝╚═╝  ╚═╝   ╚═╝                             " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.ITALIC + "                            -  E X P L O R E   M E N U  -                           " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [1] Go to Next Area                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [2] Go back to previous area                                                   " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [3] Explore Current Area                                                       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [4] Show Visited Path                                                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + "  >  [5] Back to Main Menu                                                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + "                                 Choose an option :                                 " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╚════════════════════════════════════════════════════════════════════════════════════╝" + AnsiColors.RESET);
            System.out.print(AnsiColors.SOFT_WHITE + "  >> " + AnsiColors.RESET);

            try {
                int choice = inpInt.nextInt();
                inpInt.nextLine();

                if (choice == 1) {
                    if (currentAccount != null && currentAccount.getQuestTracker() != null) {
                        QuestTracker qt = currentAccount.getQuestTracker();
                        ArrayList<Quest> completed = qt.getRiwayatMisiSelesai();
                        int[] range = mapTraversal.getQuestIdRangeForCurrentArea();

                        if (range != null && !MapTraversal.areAllQuestsInRangeCompleted(completed, range[0], range[1])) {
                            int done = MapTraversal.countCompletedQuestsInRange(completed, range[0], range[1]);
                            System.out.println("Selesaikan semua main quest di " + currentLoc.getNamaLokasi() + " sebelum lanjut.");
                            System.out.println("Main quest selesai: " + done + "/5");
                            continue;
                        }
                    }

                    boolean moved = mapTraversal.goToNext();
                    if (moved) {
                        Location nextArea = mapTraversal.areaSaatIni();
                        String now = nextArea.getNamaLokasi();
                        if (currentAccount != null) {
                            currentAccount.setAreaName(now);
                            currentAccount.kunjungiLokasi(now);
                        }

                        if (nextArea != null) {
                            waypointSystem.tambahLokasi(nextArea);
                            waypointSystem.setLokasiSaatIni(nextArea);
                        }

                        System.out.println("Moving to: " + now);
                    } else {
                        System.out.println("Cannot move forward. No next area.");
                    }

                } else if (choice == 2) {
                    if (currentLoc != null && currentLoc.getNamaLokasi().equalsIgnoreCase("Valerion")) {
                        System.out.println("Tidak bisa kembali ke area sebelumnya.");
                    } else {
                        Location prevArea = mapTraversal.kembali();
                        if (prevArea != null) {
                            String prevName = prevArea.getNamaLokasi();
                            if (currentAccount != null) {
                                currentAccount.setAreaName(prevName);
                                currentAccount.kunjungiLokasi(prevName);
                            }

                            if (waypointSystem != null) {
                                waypointSystem.setLokasiSaatIni(prevArea);
                            }

                            System.out.println("Moved back to: " + prevName);
                        } else {
                            System.out.println("Tidak ada area sebelumnya untuk kembali.");
                        }
                    }

                } else if (choice == 3) {
                    if (currentAccount == null) {
                        System.out.println("Belum ada akun aktif.");
                    } else {
                        Location curLoc = mapTraversal.areaSaatIni();
                        if (curLoc != null) {
                            List<Monster> allMonsters = DummyData.monster.getDummyMonsters();
                            MainQuest.tampilkanMusuhWilayah(curLoc.getNamaLokasi(), allMonsters);
                        }
                        System.out.println();
                        System.out.println("Mulai menjelajah...");
                        AdventureSystem adventureSystem = new AdventureSystem();
                        boolean lanjutExplore = adventureSystem.jalankanEksplorasi(currentAccount, mapTraversal, inpInt);
                        if (!lanjutExplore) {
                            return;
                        }
                    }

                } else if (choice == 4) {
                    Stack<Location> history = mapTraversal.getRiwayatArea();
                    System.out.println("Visited path (oldest -> newest):");
                    for (int i = 0; i < history.size(); i++) {
                        System.out.println((i + 1) + ". " + history.get(i).getNamaLokasi());
                    }

                } else if (choice == 5) {
                    return;

                } else {
                    System.out.println(INVALID_INPUT_BOX);
                }
            } catch (Exception e) {
                System.out.println(INVALID_INPUT_BOX);
                inpInt.nextLine();
            }
        }
    }


    // WAYPOINT MENU
    public void waypointMenu() {
        if (waypointSystem == null) {
            waypointSystem = new WaypointSystem();
            if (mapTraversal != null && mapTraversal.areaSaatIni() != null) {
                Location currentLoc = mapTraversal.areaSaatIni();
                waypointSystem.tambahLokasi(currentLoc);
                waypointSystem.setLokasiSaatIni(currentLoc);
            }
        }

        while (true) {
            System.out.println();
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╔════════════════════════════════════════════════════════════════════════════════════╗" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "         ██╗    ██╗ █████╗ ██╗   ██╗██████╗  ██████╗ ██╗███╗   ██╗████████╗         " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "         ██║    ██║██╔══██╗╚██╗ ██╔╝██╔══██╗██╔═══██╗██║████╗  ██║╚══██╔══╝         " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "         ██║ █╗ ██║███████║ ╚████╔╝ ██████╔╝██║   ██║██║██╔██╗ ██║   ██║            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "         ██║███╗██║██╔══██║  ╚██╔╝  ██╔═══╝ ██║   ██║██║██║╚██╗██║   ██║            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "         ╚███╔███╔╝██║  ██║   ██║   ██║     ╚██████╔╝██║██║ ╚████║   ██║            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "          ╚══╝╚══╝ ╚═╝  ╚═╝   ╚═╝   ╚═╝      ╚═════╝ ╚═╝╚═╝  ╚═══╝   ╚═╝            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "                           -  W A Y P O I N T   M E N U  -                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [1] Lihat daftar waypoint                                                     " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + " ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [2] Teleport                                                                  " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + " ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + "  >  [3] Back to Main Menu                                                         " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + " ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + "                                     Choose an option :                             " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╚════════════════════════════════════════════════════════════════════════════════════╝" + AnsiColors.RESET);
            System.out.print(AnsiColors.SOFT_WHITE + "  >> " + AnsiColors.RESET);

            try {
                int choice = inpInt.nextInt();

                if (choice == 1) {
                    waypointSystem.tampilkanDaftar();

                } else if (choice == 2) {
                    if (waypointSystem.getLokasiTerbuka().isEmpty()) {
                        System.out.println("Belum ada area yang dapat di-teleport.");
                        continue;
                    }

                    waypointSystem.tampilkanDaftar();
                    System.out.print("Masukkan nomor area untuk di-teleport (0 untuk batal): ");

                    try {
                        int pilihan = inpInt.nextInt();
                        inpInt.nextLine();

                        if (pilihan == 0) {
                            System.out.println("Pembatalan waypoint.");
                            continue;
                        }

                        if (pilihan < 1 || pilihan > waypointSystem.getLokasiTerbuka().size()) {
                            System.out.println("Pilihan tidak valid!");
                            continue;
                        }

                        Location tujuan = waypointSystem.getLokasiTerbuka().get(pilihan - 1);
                        if (tujuan != null) {
                            boolean canTeleport = false;
                            for (Location wp : waypointSystem.getLokasiTerbuka()) {
                                if (wp != null && wp.getNamaLokasi().equalsIgnoreCase(tujuan.getNamaLokasi())) {
                                    canTeleport = true;
                                    break;
                                }
                            }

                            if (canTeleport) {
                                waypointSystem.setLokasiSaatIni(tujuan);
                                System.out.println("Teleport berhasil! Anda sekarang berada di " + tujuan.getNamaLokasi());

                                if (mapTraversal != null) {
                                    mapTraversal.goTo(tujuan.getNamaLokasi());
                                }
                                if (currentAccount != null) {
                                    currentAccount.setAreaName(tujuan.getNamaLokasi());
                                    currentAccount.kunjungiLokasi(tujuan.getNamaLokasi());
                                }
                            } else {
                                System.out.println("✗ Area tidak tersedia di waypoint Anda.");
                            }
                        }
                    } catch (NumberFormatException | InputMismatchException e) {
                        System.out.println("Input tidak valid!");
                        inpInt.nextLine();
                    }

                } else if (choice == 3) {
                    mainMenu();

                } else {
                    System.out.println("Pilihan tidak valid. Silakan pilih 1-3.");
                }
            } catch (NumberFormatException | InputMismatchException e) {
                System.out.println("Input tidak valid!");
                inpInt.nextLine();
            }
        }
    }


    //FITUR CRAFTING
    public void craftingMenu() {
        if (craftingSystem == null) {
            craftingSystem = new CraftingSystem(new ArrayList<>(Arrays.asList(DummyData.craftingRecipe.getDummyRecipesArray())));
        }

        currentAccount.addItemToInventory(getIngredientById(30));
        currentAccount.addItemToInventory(getIngredientById(30));
        currentAccount.addItemToInventory(getIngredientById(32));
        currentAccount.addItemToInventory(getIngredientById(32));
        currentAccount.addItemToInventory(getIngredientById(201));
        currentAccount.addItemToInventory(getIngredientById(202));
        currentAccount.addItemToInventory(getIngredientById(203));
        currentAccount.addItemToInventory(getIngredientById(204));
        currentAccount.addItemToInventory(getIngredientById(205));
        currentAccount.addItemToInventory(getIngredientById(206));
        currentAccount.addItemToInventory(getIngredientById(206));
        currentAccount.addItemToInventory(getIngredientById(207));
        currentAccount.addItemToInventory(getIngredientById(208));
        currentAccount.addItemToInventory(getIngredientById(209));
        currentAccount.addItemToInventory(getIngredientById(209));
        currentAccount.addItemToInventory(getIngredientById(210));
        currentAccount.addItemToInventory(getIngredientById(210));
        currentAccount.addItemToInventory(getIngredientById(211));
        currentAccount.addItemToInventory(getIngredientById(212));
        currentAccount.addItemToInventory(getIngredientById(213));
        currentAccount.addItemToInventory(getIngredientById(213));
        currentAccount.addItemToInventory(getIngredientById(214));
        currentAccount.addItemToInventory(getIngredientById(215));
        currentAccount.addItemToInventory(getIngredientById(215));

        while (true) {
            System.out.println();
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╔════════════════════════════════════════════════════════════════════════════╗" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "              ██████╗ ██████╗  █████╗ ███████╗████████╗                     " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "              ██╔════╝██╔══██╗██╔══██╗██╔════╝╚══██╔══╝                     " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "              ██║     ██████╔╝███████║█████╗     ██║                        " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "              ██║     ██╔══██╗██╔══██║██╔══╝     ██║                        " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "              ╚██████╗██║  ██║██║  ██║██║        ██║                        " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "               ╚═════╝╚═╝  ╚═╝╚═╝  ╚═╝╚═╝        ╚═╝                        " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            craftingSystem.tampilkanResep();
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + "   [1]" + AnsiColors.RESET + "  Craft Item                                                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + "   [2]" + AnsiColors.RESET + "  Back to Main Menu                                                   " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╚════════════════════════════════════════════════════════════════════════════╝" + AnsiColors.RESET);
            System.out.println();
            System.out.print(AnsiColors.SOFT_WHITE + "   Choose an option: " + AnsiColors.RESET);

            try {
                int choice = inpInt.nextInt();

                if (choice == 1) {
                    System.out.print("Masukkan index resep yang mau dicraft: ");
                    int index = inpInt.nextInt();
                    craftingSystem.craft(index, currentAccount);
                } else if (choice == 2) {
                    return;
                } else {
                    System.out.println("Pilihan tidak valid. Silakan pilih sesuai dengan index yang tersedia.");
                }
            } catch (Exception e) {
                inpInt.nextLine();
                System.out.println("Invalid Input");
            }

        }
    }

    //FITUR FORGE
    public void forgeMenu() {
        if (forgeSystem == null) {
            forgeSystem = new ForgeSystem(currentAccount);
        } else {
            forgeSystem.setCurrentAccount(currentAccount);
        }

        currentAccount.addItemToInventory(weaponCatalog.get(1));
        currentAccount.addItemToInventory(getIngredientById(1));
        currentAccount.addItemToInventory(getIngredientById(1));
        currentAccount.addItemToInventory(getIngredientById(1));

        while (true) {
            System.out.println();
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╔════════════════════════════════════════════════════════════════════════════════════╗" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "                     ███████╗ ██████╗ ██████╗  ██████╗ ███████╗                     " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "                     ██╔════╝██╔═══██╗██╔══██╗██╔════╝ ██╔════╝                     " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "                     █████╗  ██║   ██║██████╔╝██║  ███╗█████╗                       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "                     ██╔══╝  ██║   ██║██╔══██╗██║   ██║██╔══╝                       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "                     ██║     ╚██████╔╝██║  ██║╚██████╔╝███████╗                     " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "                     ╚═╝      ╚═════╝ ╚═╝  ╚═╝ ╚═════╝ ╚══════╝                     " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "                           -  F O R G E   M E N U  -                             " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "   ║" + AnsiColors.RESET);
            forgeSystem.tampilkanEquipment(currentAccount);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [1] Upgrade Equipment                                                         " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + " ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + "  >  [2] Back to Main Menu                                                        " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "  ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + "                                     Choose an option :                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + " ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╚════════════════════════════════════════════════════════════════════════════════════╝" + AnsiColors.RESET);
            System.out.print(AnsiColors.SOFT_WHITE + "  >> " + AnsiColors.RESET);

            try {
                int choice = inpInt.nextInt();

                if (choice == 1) {
                    System.out.print("Masukkan index equipment yang mau diupgrade: ");
                    int index = inpInt.nextInt();
                    forgeSystem.upgrade(index, currentAccount);
                } else if (choice == 2) {
                    return;
                } else {
                    System.out.println("Pilihan tidak valid.");
                }
            } catch (Exception e) {
                inpInt.nextLine();
                System.out.println("Input tidak valid.");
            }
        }
    }

    //FITUR SHOP
    private Shop shop1;
    private Shop consumablesShop;
    private Shop forgeShop;
    private Shop equipmentShop;
    private ArrayList<Item> consumablesShopItems;
    private ArrayList<Item> forgeShopItems;
    private ArrayList<Item> equipmentShopItems;
    private ArrayList<Item> shop1Items;
    private Shop armorShop;
    private Shop accessoryShop;
    private Shop weaponShop;
    private ArrayList<Item> armorShopItems;
    private ArrayList<Item> accessoryShopItems;
    private ArrayList<Item> weaponShopItems;

    private void shop1() {
        if (consumablesShop == null) {
            consumablesShopItems = new ArrayList<>(ingredientConsumablesCatalog.values());
            consumablesShop = new Shop(consumablesShopItems, "Consumables Ingredients Shop", currentAccount);
        }
        consumablesShop.setCurrentAccount(currentAccount);

        if (forgeShop == null) {
            forgeShopItems = new ArrayList<>();
            for (int i = 1; i <= 10; i++) {
                Item item = ingredientAlamCatalog.get(i);
                if (item != null) forgeShopItems.add(item);
            }
            forgeShop = new Shop(forgeShopItems, "Forge Materials Shop", currentAccount);
        }
        forgeShop.setCurrentAccount(currentAccount);

        if (weaponShop == null) {
            weaponShopItems = new ArrayList<>(weaponCatalog.values());
            weaponShop = new Shop(weaponShopItems, "Weapon Shop", currentAccount);
        }
        weaponShop.setCurrentAccount(currentAccount);

        if (armorShop == null) {
            armorShopItems = new ArrayList<>(armorCatalog.values());
            armorShop = new Shop(armorShopItems, "Armor Shop", currentAccount);
        }
        armorShop.setCurrentAccount(currentAccount);

        if (accessoryShop == null) {
            accessoryShopItems = new ArrayList<>(accessoryCatalog.values());
            accessoryShop = new Shop(accessoryShopItems, "Accessory Shop", currentAccount);
        }
        accessoryShop.setCurrentAccount(currentAccount);

        shopMenu1();
    }

    private Location findLocationByName(String name) {
        if (name == null) return null;
        for (Location loc : kotaMap.values()) {
            if (loc != null && loc.getNamaLokasi().equalsIgnoreCase(name)) {
                return loc;
            }
        }
        return null;
    }

    private Item getIngredientById(int id) {
        if (id <= 100) {
            return ingredientAlamCatalog.get(id);
        }
        if (id <= 200) {
            return ingredientMonsterCatalog.get(id);
        }
        return ingredientConsumablesCatalog.get(id);
    }

    public void shopMenu1() {
        while (true) {
            System.out.println();
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╔════════════════════════════════════════════════════════════════════════════════════╗" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "                         ███████╗██╗  ██╗ ██████╗ ██████╗                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + " ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "                         ██╔════╝██║  ██║██╔═══██╗██╔══██╗                         " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + " ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD +  "                         ███████╗███████║██║   ██║██████╔╝                         " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + " ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD +  "                         ╚════██║██╔══██║██║   ██║██╔═══╝                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + " ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "                         ███████║██║  ██║╚██████╔╝██║                              " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + " ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "                         ╚══════╝╚═╝  ╚═╝ ╚═════╝ ╚═╝                              " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + " ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "                      -  Selamat datang di Toko! Pilih Tipe  -                      " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [1] Consumables Ingredients Shop                                               " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [2] Forge Materials Shop                                                       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [3] Equipment Shop                                                             " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + "  >  [4] Back to Main Menu                                                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + "                                     Choose an option :                             " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╚════════════════════════════════════════════════════════════════════════════════════╝" + AnsiColors.RESET);
            System.out.print(AnsiColors.SOFT_WHITE + "  >> " + AnsiColors.RESET);

            try {
                int choice = inpInt.nextInt();
                if (choice == 1) {
                    consumableShopMenu();
                }
                else if (choice == 2) {
                    forgeShopMenu();
                }
                else if (choice == 3) {
                    equipmentShopMenu();
                }
                else if (choice == 4) {
                    mainMenu();
                }
                else {
                    System.out.println(INVALID_INPUT_BOX);
                }
            } catch (Exception e) {
                inpInt.nextLine();
                System.out.println(INVALID_INPUT_BOX);
            }
        }
    }

    private void equipmentShopMenu() {
        while (true) {
            System.out.println();
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╔════════════════════════════════════════════════════════════════════════════════════╗" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "  ███████╗ ██████╗  ██╗   ██╗ ██╗ ██████╗  ███╗   ███╗ ███████╗ ███╗   ██╗ ████████╗" + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "  ██╔════╝ ██╔═══██╗██║   ██║ ██║ ██╔══██╗ ████╗ ████║ ██╔════╝ ████╗  ██║ ╚══██╔══╝" + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "  █████╗   ██║   ██║██║   ██║ ██║ ██████╔╝ ██╔████╔██║ █████╗   ██╔██╗ ██║    ██║   " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "  ██╔══╝   ██║   ██║██║   ██║ ██║ ██╔═══╝  ██║╚██╔╝██║ ██╔══╝   ██║╚██╗██║    ██║   " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "  ███████╗ ╚██████╔╝╚██████╔╝ ██║ ██║      ██║ ╚═╝ ██║ ███████╗ ██║ ╚████║    ██║   " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "  ╚══════╝  ╚═════╝  ╚═════╝  ╚═╝ ╚═╝      ╚═╝     ╚═╝ ╚══════╝ ╚═╝  ╚═══╝    ╚═╝   " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "                     -  Pilih Tipe Equipment yang Diinginkan  -                     " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [1] Weapon Shop                                                                " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [2] Armor Shop                                                                 " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [3] Accessory Shop                                                             " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + "  >  [4] Back to Shop Menu                                                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + "                                     Choose an option :                             " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╚════════════════════════════════════════════════════════════════════════════════════╝" + AnsiColors.RESET);
            System.out.print(AnsiColors.SOFT_WHITE + "  >> " + AnsiColors.RESET);

            try {
                int choice = inpInt.nextInt();
                if (choice == 1) {
                    weaponShopMenu();
                }
                else if (choice == 2) {
                    armorShopMenu();
                }
                else if (choice == 3) {
                    accessoryShopMenu();
                }
                else if (choice == 4) {
                    shopMenu1();
                }
                else {
                    System.out.println(INVALID_INPUT_BOX);
                }
            } catch (Exception e) {
                inpInt.nextLine();
                System.out.println(INVALID_INPUT_BOX);
            }
        }
    }

    private void displayShopMenu(Shop shop, String errorPrefix) {
        while (true) {
            System.out.println();
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╔════════════════════════════════════════════════════════════════════════════╗" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "                     ███████╗██╗  ██╗ ██████╗ ██████╗                       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "                     ██╔════╝██║  ██║██╔═══██╗██╔══██╗                      " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "                     ███████╗███████║██║   ██║██████╔╝                      " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "                     ╚════██║██╔══██║██║   ██║██╔═══╝                       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "                     ███████║██║  ██║╚██████╔╝██║                           " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "                     ╚══════╝╚═╝  ╚═╝ ╚═════╝ ╚═╝                           " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            shop.tampilkanItem();
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + "   [1]" + AnsiColors.RESET + "  Buy Items                                                           " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + "   [2]" + AnsiColors.RESET + "  Sell Items                                                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + "   [3]" + AnsiColors.RESET + "  Display Item Details                                                " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + "   [4]" + AnsiColors.RESET + "  Back to Shop Menu                                                   " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╚════════════════════════════════════════════════════════════════════════════╝" + AnsiColors.RESET);
            System.out.println();
            System.out.print(AnsiColors.SOFT_WHITE + "Choose an option: " + AnsiColors.RESET);

            try {
                int choice = inpInt.nextInt();

                if (choice == 1) {
                    System.out.print("Enter the index of the item you want to buy: ");
                    int itemIndex = inpInt.nextInt();
                    System.out.print("Enter the amount: ");
                    int itemAmount = inpInt.nextInt();
                    shop.beliItem(itemIndex, itemAmount, currentAccount);
                } else if (choice == 2) {
                    try {
                        if (currentAccount == null) {
                            System.out.println("Error: Account tidak tersedia.");
                            continue;
                        }
                        LinkedList<Item> inventory = currentAccount.getInventory();
                        if (inventory == null || inventory.isEmpty()) {
                            System.out.println("Inventory Anda kosong! Tidak ada item untuk dijual.");
                            continue;
                        }
                        Inventory inventoryPlayer = new Inventory(currentAccount);
                        inventoryPlayer.displayInventory();
                        System.out.println();
                        System.out.print("Enter the index of the item you want to sell: ");
                        if (!inpInt.hasNextInt()) {
                            System.out.println("Input tidak valid. Masukkan angka!");
                            inpInt.nextLine();
                            continue;
                        }
                        int itemIndex = inpInt.nextInt();
                        inpInt.nextLine();
                        if (itemIndex < 1 || itemIndex > inventory.size()) {
                            System.out.println("Index tidak valid! (Valid: 1 - " + inventory.size() + ")");
                            continue;
                        }
                        shop.sellItem(itemIndex, currentAccount);
                    } catch (NullPointerException e) {
                        System.err.println("[App." + errorPrefix + ".jual] Data null saat jual item: " + e.getMessage());
                        System.out.println("Error: Data tidak tersedia untuk penjualan!");
                    } catch (Exception e) {
                        System.err.println("[App." + errorPrefix + ".jual] Gagal menjual item: " + e.getClass().getSimpleName() + " - " + e.getMessage());
                        System.out.println("Error saat menjual item: " + e.getMessage());
                    }
                } else if (choice == 3) {
                    System.out.print("Enter the index of the item you want to see the details of: ");
                    int itemIndex = inpInt.nextInt();
                    shop.displayItemDetail(itemIndex);
                } else if (choice == 4) {
                    shopMenu1();
                } else {
                    System.out.println("Invalid Input. Please pick according to the index");
                }
            } catch (Exception e) {
                inpInt.nextLine();
                System.err.println("[App." + errorPrefix + "] Input error: " + e.getClass().getSimpleName() + " - " + e.getMessage());
                System.out.println("Invalid Input");
            }
        }
    }

    private void consumableShopMenu() {
        displayShopMenu(consumablesShop, "consumablesShop");
    }

    private void forgeShopMenu() {
        displayShopMenu(forgeShop, "forgeShop");
    }

    private void weaponShopMenu() {
        displayShopMenu(weaponShop, "weaponShop");
    }

    private void armorShopMenu() {
        displayShopMenu(armorShop, "armorShop");
    }

    private void accessoryShopMenu() {
        displayShopMenu(accessoryShop, "accessoryShop");
    }

    //FITUR INVENTORY
    public void inventoryMenu() {
        currentAccount.addItemToInventory(getIngredientById(10));
        currentAccount.addItemToInventory(getIngredientById(100));
        currentAccount.addItemToInventory(consumables.get(44));
        currentAccount.addItemToInventory(armorCatalog.get(25));

        while (true) {
            Inventory inventoryView = new Inventory(currentAccount);
            inventoryView.displayInventory();
            System.out.println();
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╔════════════════════════════════════════════════════════════════════════════════╗" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "   ██╗███╗   ██╗██╗   ██╗███████╗███╗   ██╗████████╗ ██████╗ ██████╗ ██╗   ██╗" + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "  ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "   ██║████╗  ██║██║   ██║██╔════╝████╗  ██║╚══██╔══╝██╔═══██╗██╔══██╗╚██╗ ██╔╝" + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "  ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "   ██║██╔██╗ ██║██║   ██║█████╗  ██╔██╗ ██║   ██║   ██║   ██║██████╔╝ ╚████╔╝ " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "  ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "   ██║██║╚██╗██║╚██╗ ██╔╝██╔══╝  ██║╚██╗██║   ██║   ██║   ██║██╔══██╗  ╚██╔╝  " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "  ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "   ██║██║ ╚████║ ╚████╔╝ ███████╗██║ ╚████║   ██║   ╚██████╔╝██║  ██║   ██║   " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "  ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "   ╚═╝╚═╝  ╚═══╝  ╚═══╝  ╚══════╝╚═╝  ╚═══╝   ╚═╝    ╚═════╝ ╚═╝  ╚═╝   ╚═╝   " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "  ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠═══════════════════════════════════════╦════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [1] Search Item                   " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [2] View Item Details              " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + " ".repeat(39) + "║" + " ".repeat(36) + "    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [3] Use Items                     " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [4] Filter by Category             " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + " ".repeat(39) + "║" + " ".repeat(36) + "    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [5] Equip Equipment               " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + "  >  [6] Back to Main Menu              " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╚═══════════════════════════════════════╩════════════════════════════════════════╝" + AnsiColors.RESET);
            System.out.println();
            System.out.print(AnsiColors.SOFT_WHITE + "Choose an option: " + AnsiColors.RESET);
            try {
                int invChoice = inpInt.nextInt();

                if (invChoice == 1) {
                    System.out.print("Masukkan kata kunci untuk mencari item: ");
                    String keyword = inpStr.nextLine();
                    inventoryView.cariItem(keyword);
                } else if (invChoice == 2) {
                    System.out.print("Masukkan index item: ");
                    int index = inpInt.nextInt();

                    inventoryView.displayItemDetail(currentAccount.getInventory().get(index - 1).getNamaItem());
                } else if (invChoice == 3) {
                    System.out.print("Masukkan index item yang ingin dipakai: ");
                    String itemLine = inpStr.nextLine();
                    int itemIndex;
                    try {
                        itemIndex = Integer.parseInt(itemLine.trim());
                    } catch (Exception ex) {
                        System.out.println("Input tidak valid. Kembali ke menu inventory.");
                        continue;
                    }

                    System.out.println("Pilih member yang ingin digunakan itemnya:");
                    PlayerCharacter[] acctParty = currentAccount == null ? null : currentAccount.getParty();
                    if (acctParty == null || acctParty.length == 0) {
                        System.out.println("Party kosong.");
                    } else {
                        for (int i = 0; i < acctParty.length; i++) {
                            PlayerCharacter pc = acctParty[i];
                            if (pc == null) continue;
                            System.out.println((i + 1) + ". " + pc.getNama() +
                                    " | Class: " + pc.getNamaClass() +
                                    " | Level: " + pc.getLevel() +
                                    " | HP: " + pc.getCurrentHp() + "/" + pc.getMaxHp() +
                                    " | MP: " + pc.getCurrentMp() + "/" + pc.getMaxMp() +
                                    " | STR: " + pc.getKekuatan() +
                                    " | DEF: " + pc.getDefense() +
                                    " | EXP: " + pc.getCurrentExp() + "/" + pc.getMaxExp() +
                                    " | Weapon: " + (pc.getCurrentWeapon() == null ? "None" : pc.getCurrentWeapon().getNamaItem()) +
                                    " | Armor: " + (pc.getCurrentArmor() == null ? "None" : pc.getCurrentArmor().getNamaItem()) +
                                    " | Accessory: " + (pc.getCurrentAccessory() == null ? "None" : pc.getCurrentAccessory().getNamaItem()));
                        }
                    }

                    int targetIndex = -1;
                    while (true) {
                        System.out.print("Masukkan index member (0 untuk batal): ");
                        String targetLine = inpStr.nextLine();
                        if (targetLine == null || targetLine.trim().isEmpty()) {
                            System.out.println("Input tidak valid.");
                            continue;
                        }
                        try {
                            targetIndex = Integer.parseInt(targetLine.trim());
                        } catch (NumberFormatException nfe) {
                            System.out.println("Input tidak valid.");
                            continue;
                        }
                        if (targetIndex == 0) {
                            System.out.println("Batal menggunakan item.");
                            break;
                        }
                        if (targetIndex < 1 || targetIndex > acctParty.length || acctParty[targetIndex - 1] == null) {
                            System.out.println("Pilihan tidak valid.");
                            continue;
                        }
                        break;
                    }

                    if (targetIndex == 0) continue;
                    inventoryView.useItem(itemIndex, targetIndex);
                } else if (invChoice == 4) {
                    System.out.println("Pilih kategori (ingredient/consumable/equipment): ");
                    String category = inpStr.nextLine().trim();
                    inventoryView.displayInventoryByCategory(category);
                } else if (invChoice == 5) {
                    System.out.print("Masukkan index equipment yang ingin di-equip: ");
                    String equipLine = inpStr.nextLine();
                    int equipItemIndex;
                    try {
                        equipItemIndex = Integer.parseInt(equipLine.trim());
                    } catch (Exception ex) {
                        System.out.println("Input tidak valid. Kembali ke menu inventory.");
                        continue;
                    }

                    PlayerCharacter[] acctParty = currentAccount == null ? null : currentAccount.getParty();
                    if (acctParty == null || acctParty.length == 0) {
                        System.out.println("Party kosong.");
                        continue;
                    }

                    System.out.println("Pilih karakter untuk di-equip:");
                    for (int i = 0; i < acctParty.length; i++) {
                        PlayerCharacter pc = acctParty[i];
                        if (pc == null) continue;
                        System.out.println((i + 1) + ". " + pc.getNama() +
                                " | Class: " + pc.getNamaClass() +
                                " | Level: " + pc.getLevel() +
                                " | HP: " + pc.getCurrentHp() + "/" + pc.getMaxHp() +
                                " | STR: " + pc.getKekuatan() +
                                " | DEF: " + pc.getDefense() +
                                " | Weapon: " + (pc.getCurrentWeapon() == null ? "None" : pc.getCurrentWeapon().getNamaItem()) +
                                " | Armor: " + (pc.getCurrentArmor() == null ? "None" : pc.getCurrentArmor().getNamaItem()) +
                                " | Accessory: " + (pc.getCurrentAccessory() == null ? "None" : pc.getCurrentAccessory().getNamaItem()));
                    }

                    int targetIndex = -1;
                    while (true) {
                        System.out.print("Masukkan nomor karakter (0 untuk batal): ");
                        String targetLine = inpStr.nextLine();
                        if (targetLine == null || targetLine.trim().isEmpty()) {
                            System.out.println("Input tidak valid.");
                            continue;
                        }
                        try {
                            targetIndex = Integer.parseInt(targetLine.trim());
                        } catch (NumberFormatException nfe) {
                            System.out.println("Input tidak valid.");
                            continue;
                        }
                        if (targetIndex == 0) {
                            System.out.println("Batal equip.");
                            break;
                        }
                        if (targetIndex < 1 || targetIndex > acctParty.length || acctParty[targetIndex - 1] == null) {
                            System.out.println("Pilihan tidak valid.");
                            continue;
                        }
                        break;
                    }

                    if (targetIndex == 0) continue;
                    inventoryView.equipItem(equipItemIndex, targetIndex);
                } else if (invChoice == 6) {
                    mainMenu();
                } else {
                    System.out.println("Pilihan tidak valid. Silakan pilih sesuai dengan index yang tersedia.");
                }
            } catch (Exception e) {
                inpInt.nextLine();
                System.out.println("Invalid input");
            }
        }
    }

    private void questBoardMenu() {
        if (currentAccount == null) {
            System.out.println("Belum login.");
            return;
        }

        String areaNow = mapTraversal != null && mapTraversal.areaSaatIni() != null ? mapTraversal.areaSaatIni().getNamaLokasi() : "";
        QuestTracker qt = currentAccount.getQuestTracker();

        while (true) {
            System.out.println();
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╔════════════════════════════════════════════════════════════════════════════════════╗" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "                    ██████╗  ██╗   ██╗███████╗███████╗████████╗                     " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "                   ██╔═══██╗ ██║   ██║██╔════╝██╔════╝╚══██╔══╝                     " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "                   ██║   ██║ ██║   ██║█████╗  ███████╗   ██║                        " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "                   ██║▄▄ ██║ ██║   ██║██╔══╝  ╚════██║   ██║                        " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "                   ╚██████╔╝ ╚██████╔╝███████╗███████║   ██║                        " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "                    ╚══▀▀═╝   ╚═════╝ ╚══════╝╚══════╝   ╚═╝                        " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "                            -  Q U E S T    B O A R D  -                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [1] Main Quest Available                                                       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [2] Sub Quest Available                                                        " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [3] Accept Reward                                                              " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║                                                                                    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + "  >  [4] Back to Main Menu                                                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + "                                 Choose an option :                                 " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╚════════════════════════════════════════════════════════════════════════════════════╝" + AnsiColors.RESET);
            System.out.print(AnsiColors.SOFT_WHITE + "  >> " + AnsiColors.RESET);

            try {
                int choice = inpInt.nextInt();

                if (choice == 1) {
                    MainQuest.displayQuestBoardForArea(qt, areaNow, inpStr);
                } else if (choice == 2) {
                    SubQuest.displayQuestBoardForArea(qt, areaNow, inpStr);
                } else if (choice == 3) {
                    acceptQuestRewards();
                } else if (choice == 4) {
                    break;
                } else {
                    System.out.println("Pilihan tidak valid.");
                }
            } catch (Exception e) {
                inpInt.nextLine();
                System.out.println("Input tidak valid.");
            }
        }
    }

    private void acceptQuestRewards() {
        if (currentAccount == null) {
            System.out.println("Belum login.");
            return;
        }

        QuestTracker qt = currentAccount.getQuestTracker();
        if (qt == null) {
            System.out.println("\u001B[33mBelum ada quest tracker.\u001B[0m");
            return;
        }

        ArrayList<Quest> riwayat = qt.getRiwayatMisiSelesai();
        if (riwayat == null) {
            System.out.println("\u001B[33mTidak ada quest yang selesai.\u001B[0m");
            return;
        }

        // Find completed quests that haven't been rewarded yet
        ArrayList<Quest> completedQuests = new ArrayList<>();
        for (Quest q : riwayat) {
            if (q != null && q.getStatusQuest() == enums.StatusQuest.COMPLETED) {
                completedQuests.add(q);
            }
        }

        if (completedQuests.isEmpty()) {
            System.out.println("\u001B[33mTidak ada hadiah yang siap diambil.\u001B[0m");
            return;
        }

        System.out.println("\u001B[36m\u001B[1m\n╔═══════════════════════════════════════╗\u001B[0m");
        System.out.println("\u001B[36m\u001B[1m║\u001B[0m         QUEST REWARDS AVAILABLE         \u001B[36m\u001B[1m    ║\u001B[0m");
        System.out.println("\u001B[36m\u001B[1m╚═══════════════════════════════════════╝\u001B[0m");

        for (int i = 0; i < completedQuests.size(); i++) {
            Quest q = completedQuests.get(i);
            System.out.println((i + 1) + ". " + q.getNamaQuest() + " - Status: " + q.getStatusQuest());
        }

        System.out.print("Pilih quest yang ingin ambil hadiahnya (0 untuk batal): ");
        try {
            int choice = inpInt.nextInt();
            if (choice < 1 || choice > completedQuests.size()) {
                System.out.println("Pembatalan.");
                return;
            }

            Quest picked = completedQuests.get(choice - 1);

            if (picked instanceof MainQuest) {
                MainQuest mq = (MainQuest) picked;
                MainQuest.berikanHadiah(mq, currentAccount, ingredientAlamCatalog, ingredientMonsterCatalog, consumables);
            } else if (picked instanceof SubQuest) {
                SubQuest sq = (SubQuest) picked;
                sq.setStatusQuest(enums.StatusQuest.REWARDED);
                int gold = sq.getHadiahKoin();
                if (gold > 0) {
                    currentAccount.setTotalGold(currentAccount.getTotalGold() + gold);
                }
                System.out.println("\u001B[32m\u001B[1m╔══════════════════════════════════════╗\u001B[0m");
                System.out.println("\u001B[32m\u001B[1m║\u001B[0m\u001B[33m\u001B[1m         QUEST SELESAI! MENDAPATKAN:      \u001B[32m\u001B[1m║\u001B[0m");
                System.out.println("\u001B[32m\u001B[1m╚══════════════════════════════════════╝\u001B[0m");
                if (gold > 0) {
                    System.out.println("  \u001B[33m" + gold + " Gold\u001B[0m");
                }
                int expReward = 30;
                PlayerCharacter[] party = currentAccount.getParty();
                if (party != null) {
                    for (PlayerCharacter pc : party) {
                        if (pc != null) pc.tambahExp(expReward);
                    }
                    System.out.println("  \u001B[35m" + expReward + " EXP (setiap anggota party)\u001B[0m");
                }
            }
        } catch (Exception e) {
            inpInt.nextLine();
        }
    }

    private void ensureQuestTrackerCatalog(AccountProfile account) {
        if (account == null) {
            return;
        }

        QuestTracker qt = account.getQuestTracker();
        if (qt == null) {
            // For new accounts: do NOT pre-populate subquests. Players must take subquests from the Quest Board.
            qt = new QuestTracker(new ArrayList<>(mainquest.getDummyMainQuest()), new ArrayList<SubQuest>(), new ArrayList<Quest>());
            account.setQuestTracker(qt);
            return;
        }

        if (qt.getDaftarMainQuestAktif() == null || qt.getDaftarMainQuestAktif().isEmpty()) {
            qt.setDaftarMainQuestAktif(new ArrayList<>(mainquest.getDummyMainQuest()));
        }
        // Ensure subquest list exists but do not populate it automatically. Leave empty until player accepts from Quest Board.
        if (qt.getDaftarSubQuestAktif() == null) {
            qt.setDaftarSubQuestAktif(new ArrayList<SubQuest>());
        }
        if (qt.getRiwayatMisiSelesai() == null) {
            qt.setRiwayatMisiSelesai(new ArrayList<Quest>());
        }

        // Sinkronisasi riwayatMisiSelesai dengan main quest yang sudah COMPLETED/REWARDED di daftar aktif.
        // Hal ini menjamin save lama (yang belum punya questHistory) tetap bisa progress ke area berikutnya
        // dan referensi MainQuest yang benar terpakai saat klaim hadiah.
        ArrayList<Quest> riwayat = qt.getRiwayatMisiSelesai();
        ArrayList<MainQuest> aktif = qt.getDaftarMainQuestAktif();
        if (aktif != null) {
            for (MainQuest mq : aktif) {
                if (mq == null) continue;
                if (mq.getStatusQuest() != enums.StatusQuest.COMPLETED && mq.getStatusQuest() != enums.StatusQuest.REWARDED)
                    continue;
                int indeksDiRiwayat = -1;
                for (int i = 0; i < riwayat.size(); i++) {
                    Quest q = riwayat.get(i);
                    if (q != null && q.getIdQuest() == mq.getIdQuest()) {
                        indeksDiRiwayat = i;
                        break;
                    }
                }
                if (indeksDiRiwayat < 0) {
                    riwayat.add(mq);
                } else if (!(riwayat.get(indeksDiRiwayat) instanceof MainQuest)) {
                    riwayat.set(indeksDiRiwayat, mq);
                }
            }
        }
    }

    private int countQuestsByStatus(ArrayList<? extends Quest> quests, enums.StatusQuest targetStatus) {
        if (quests == null || targetStatus == null) {
            return 0;
        }

        int count = 0;
        for (Quest quest : quests) {
            if (quest != null && quest.getStatusQuest() == targetStatus) {
                count++;
            }
        }
        return count;
    }

    //Fitur 3.2.5 Profil Akun
    public void accProfileMenu() {
        while (true) {
            party = (currentAccount != null && currentAccount.getParty() != null) ? currentAccount.getParty() : new PlayerCharacter[0];
            System.out.println();
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╔════════════════════════════════════════════════════════════════════════════╗" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "                ██████╗ ██████╗  ██████╗ ███████╗██╗██╗                     " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "                ██╔══██╗██╔══██╗██╔═══██╗██╔════╝██║██║                     " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "                ██████╔╝██████╔╝██║   ██║█████╗  ██║██║                     " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "                ██╔═══╝ ██╔══██╗██║   ██║██╔══╝  ██║██║                     " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "                ██║     ██║  ██║╚██████╔╝██║     ██║███████╗                " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "                ╚═╝     ╚═╝  ╚═╝ ╚═════╝ ╚═╝     ╚═╝╚══════╝                " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + "   Username      : " + AnsiColors.WARM_GOLD + currentAccount.getUsername() + AnsiColors.RESET + "                                                         ".substring(currentAccount.getUsername().length()) + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + "   Total Gold    : " + AnsiColors.WARM_GOLD + currentAccount.getTotalGold() + AnsiColors.RESET + "                                                         ".substring(String.valueOf(currentAccount.getTotalGold()).length()) + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + "   Area Name     : " + AnsiColors.WARM_GOLD + (currentAccount.getAreaName() == null || currentAccount.getAreaName().isEmpty() ? "Belum menjelajah" : currentAccount.getAreaName()) + AnsiColors.RESET + "                                                 " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╚════════════════════════════════════════════════════════════════════════════╝" + AnsiColors.RESET);
            System.out.println();

            System.out.println("--- PARTY ---");
            if (currentAccount == null || party == null || party.length == 0) {
                System.out.println("Party is empty.");
            } else {
                for (int i = 0; i < party.length; i++) {
                    PlayerCharacter pc = party[i];
                    if (pc == null) {
                        continue;
                    }
                    System.out.println((i + 1) + ". " + pc.getNama() +
                            " | Class: " + pc.getNamaClass() +
                            " | Level: " + pc.getLevel() +
                            " | HP: " + pc.getCurrentHp() + "/" + pc.getMaxHp() +
                            " | MP: " + pc.getCurrentMp() + "/" + pc.getMaxMp() +
                            " | STR: " + pc.getKekuatan() +
                            " | DEF: " + pc.getDefense() +
                            " | EXP: " + pc.getCurrentExp() + "/" + pc.getMaxExp() +
                            " | Weapon: " + (pc.getCurrentWeapon() == null ? "None" : pc.getCurrentWeapon().getNamaItem()) +
                            " | Armor: " + (pc.getCurrentArmor() == null ? "None" : pc.getCurrentArmor().getNamaItem()) +
                            " | Accessory: " + (pc.getCurrentAccessory() == null ? "None" : pc.getCurrentAccessory().getNamaItem()));
                }
            }

            System.out.println();
            System.out.println("--- INVENTORY ---");
            LinkedList<Item> inventory = currentAccount.getInventory();
            if (inventory == null || inventory.isEmpty()) {
                System.out.println("Inventory kosong.");
            } else {
                for (int i = 0; i < inventory.size(); i++) {
                    Item item = inventory.get(i);
                    System.out.println((i + 1) + ". " + item.getNamaItem() +
                            " | ID: " + item.getIdItem() +
                            " | Harga Jual: " + item.getHargaJual() +
                            " | Deskripsi: " + item.getDeskripsi());
                }
            }

            System.out.println();
            System.out.println("--- QUEST TRACKER ---");
            QuestTracker qt = currentAccount.getQuestTracker();
            if (qt == null) {
                System.out.println("Belum ada quest tracker.");
            } else {
                System.out.println("Main Quest Aktif : " + countQuestsByStatus(qt.getDaftarMainQuestAktif(), enums.StatusQuest.ONGOING));
                System.out.println("Sub Quest Aktif  : " + countQuestsByStatus(qt.getDaftarSubQuestAktif(), enums.StatusQuest.ONGOING));
                System.out.println("Riwayat Quest    : " + (qt.getRiwayatMisiSelesai() == null ? 0 : qt.getRiwayatMisiSelesai().size()));
            }

            System.out.println();
            System.out.println("[1] Edit username");
            System.out.println("[2] Lihat detail karakter");
            System.out.println("[3] Edit nama karakter");
            System.out.println("[4] Kembali");
            System.out.print("Pilihan: ");
            try {
                int choice = inpInt.nextInt();

                if (choice == 1) {
                    System.out.print("Masukkan username baru: ");
                    String usernameBaru = inpStr.nextLine();
                    usernameBaru = usernameBaru == null ? "" : usernameBaru.trim();
                    if (usernameBaru.isEmpty()) {
                        System.out.println("Username tidak boleh kosong");
                        continue;
                    }

                    if (checkUsername(usernameBaru)) {
                        System.out.println("Username sudah terdaftar, silakan pilih username lain");
                        continue;
                    }

                    String usernameOld = currentAccount != null ? currentAccount.getUsername() : usernameLogin;

                    if (changeUsername(usernameOld, usernameBaru)) {
                        currentAccount.setUsername(usernameBaru);
                        usernameLogin = usernameBaru;
                        System.out.println("Username berhasil diubah menjadi '" + usernameBaru + "'");
                    } else {
                        System.out.println("Gagal mengubah username.");
                    }
                } else if (choice == 2) {
                    if (party == null || party.length == 0) {
                        System.out.println("Party is empty.");
                    } else {
                        for (int i = 0; i < party.length; i++) {
                            if (party[i] == null) continue;
                            System.out.println((i + 1) + ". " + party[i].getNama() + " | Class: " + party[i].getNamaClass());
                        }
                        System.out.print("Pilihan: ");
                        try {
                            int choiceDetail = inpInt.nextInt();

                            if (choiceDetail < 1 || choiceDetail > party.length) {
                                System.out.println("Pilihan tidak valid.");
                                continue;
                            } else {
                                PlayerCharacter pc = party[choiceDetail - 1];
                                if (pc == null) {
                                    System.out.println("Pilihan tidak valid.");
                                    continue;
                                }
                                System.out.println("\n--- Detail Karakter ---");
                                System.out.println("Nama       : " + pc.getNama());
                                System.out.println("Class      : " + pc.getNamaClass());
                                System.out.println("Level      : " + pc.getLevel());
                                System.out.println("HP         : " + pc.getCurrentHp() + "/" + pc.getMaxHp());
                                System.out.println("MP         : " + pc.getCurrentMp() + "/" + pc.getMaxMp());
                                System.out.println("STR        : " + pc.getKekuatan());
                                System.out.println("DEF        : " + pc.getDefense());
                                System.out.println("EXP        : " + pc.getCurrentExp() + "/" + pc.getMaxExp());
                                Equipment weapon = pc.getCurrentWeapon();
                                Equipment armor = pc.getCurrentArmor();
                                Equipment accessory = pc.getCurrentAccessory();
                                System.out.println("Weapon     : " + (weapon == null ? "Tidak ada" : weapon.getNamaItem() + " (ID: " + weapon.getIdItem() + ")"));
                                System.out.println("Armor      : " + (armor == null ? "Tidak ada" : armor.getNamaItem() + " (ID: " + armor.getIdItem() + ")"));
                                System.out.println("Accessory  : " + (accessory == null ? "Tidak ada" : accessory.getNamaItem() + " (ID: " + accessory.getIdItem() + ")"));
                            }
                        } catch (Exception e) {
                            inpInt.nextLine();
                            System.out.println("Input tidak valid.");
                            continue;
                        }
                    }
                } else if (choice == 3) {
                    if (party == null || party.length == 0) {
                        System.out.println("Party is empty.");
                    } else {
                        for (int i = 0; i < party.length; i++) {
                            if (party[i] == null) continue;
                            System.out.println((i + 1) + ". " + party[i].getNama() + " | Class: " + party[i].getNamaClass());
                        }
                        System.out.print("Pilihan: ");
                        try {
                            int choiceEditNamaChara = inpInt.nextInt();

                            if (choiceEditNamaChara < 1 || choiceEditNamaChara > party.length) {
                                System.out.println("Pilihan tidak valid.");
                                continue;
                            } else {
                                PlayerCharacter pc = party[choiceEditNamaChara - 1];
                                if (pc == null) {
                                    System.out.println("Pilihan tidak valid.");
                                    continue;
                                }
                                System.out.print("Masukkan nama baru untuk " + pc.getNama() + ": ");
                                String namaBaru = inpStr.nextLine();
                                namaBaru = namaBaru == null ? "" : namaBaru.trim();
                                if (namaBaru.isEmpty()) {
                                    System.out.println("Nama karakter tidak boleh kosong");
                                    continue;
                                }
                                pc.setNama(namaBaru);
                                System.out.println("Nama karakter berhasil diubah menjadi '" + namaBaru + "'");
                            }
                        } catch (Exception e) {
                            inpInt.nextLine();
                            System.out.println("Input tidak valid.");
                            continue;
                        }
                    }
                } else if (choice == 4) {
                    System.out.println();
                    return;
                } else {
                    System.out.println("Pilihan tidak valid.");
                    continue;
                }
            } catch (Exception e) {
                inpInt.nextLine();
                System.out.println("Input tidak valid.");
                continue;
            }
        }
    }

    public void vaultMenu() {
        if (currentAccount == null) {
            System.out.println("Belum login.");
            return;
        }

        while (true) {
            System.out.println();
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╔════════════════════════════════════════════════════════════════════════════════════╗" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                                    " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "                     ██╗   ██╗ █████╗ ██╗   ██╗██╗  ████████╗                       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "                     ██║   ██║██╔══██╗██║   ██║██║  ╚══██╔══╝                       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "                     ██║   ██║███████║██║   ██║██║     ██║                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "                     ╚██╗ ██╔╝██╔══██║██║   ██║██║     ██║                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "                      ╚████╔╝ ██║  ██║╚██████╔╝███████╗██║                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "                       ╚═══╝  ╚═╝  ╚═╝ ╚═════╝ ╚══════╝╚═╝                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                                    " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + "                *  Brankas Aman untuk Item Berharga Pemain  *                       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                                    " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════╦═══════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_TEAL + "                                        ║                                           " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [1] Deposit   " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "                     ║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [2] Withdraw  " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "                        ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + " ".repeat(40) + "║" + " ".repeat(42) + " ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [3] Lihat Isi Vault                " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + "  >  [4] Kembali ke Main Menu          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "    ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╚════════════════════════════════════════╩═══════════════════════════════════════════╝" + AnsiColors.RESET);
            System.out.println();
            System.out.print(AnsiColors.SOFT_WHITE + "Choose an option: " + AnsiColors.RESET);

            try {
                int pick = inpInt.nextInt();
                if (pick == 1) {
                    System.out.println();
                    System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╔════════════════════════════════════════════════════════════════════════════════════╗" + AnsiColors.RESET);
                    System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "                              D A F T A R   I N V E N T O R Y                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
                    System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
                    LinkedList<Item> inv = currentAccount.getInventory();
                    if (inv == null || inv.isEmpty()) {
                        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + "                       Inventory kosong, tidak ada yang bisa di-deposit.            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
                    } else {
                        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + " " + AnsiColors.SOFT_GREEN + String.format("%-4s %-32s %-15s %s", "No.", "Nama Item", "Tipe", "Harga") + "                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
                        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + " " + AnsiColors.DIM_GRAY + "-".repeat(76) + "  " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
                        for (int i = 0; i < inv.size(); i++) {
                            Item it = inv.get(i);
                            String line = String.format("%-4s %-32.32s %-15s %sG", (i + 1) + ".", it.getNamaItem(), it.getItemType(), it.getHargaJual());
                            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + " " + AnsiColors.SOFT_WHITE + line + "  " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
                        }
                    }
                    System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╚════════════════════════════════════════════════════════════════════════════════════╝" + AnsiColors.RESET);
                    System.out.print("Masukkan index item yang ingin di-deposit (0 batal): ");
                    int idx = inpInt.nextInt();
                    if (idx == 0) continue;
                    if (inv == null || idx < 1 || idx > inv.size()) {
                        System.out.println(AnsiColors.RED + "Index tidak valid." + AnsiColors.RESET);
                        continue;
                    }
                    Item chosen = inv.get(idx - 1);
                    if (vault.deposit(currentAccount, chosen)) {
                        System.out.println(AnsiColors.SOFT_GREEN + "Berhasil deposit \"" + chosen.getNamaItem() + "\" ke Vault." + AnsiColors.RESET);
                    } else {
                        System.out.println(AnsiColors.RED + "Gagal deposit. Vault mungkin sudah penuh atau item tidak ditemukan." + AnsiColors.RESET);
                    }
                } else if (pick == 2) {
                    System.out.println();
                    System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╔════════════════════════════════════════════════════════════════════════════════════╗" + AnsiColors.RESET);
                    System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "                              D A F T A R   V A U L T                                " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
                    System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
                    ArrayList<Item> vItems = vault.getItems();
                    if (vItems.isEmpty()) {
                        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + "                          Vault kosong, tidak ada yang bisa di-withdraw.            " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
                    } else {
                        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + " " + AnsiColors.SOFT_GREEN + String.format("%-4s %-32s %-15s %s", "No.", "Nama Item", "Tipe", "Harga") + "                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
                        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + " " + AnsiColors.DIM_GRAY + "-".repeat(76) + "  " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
                        for (int i = 0; i < vItems.size(); i++) {
                            Item it = vItems.get(i);
                            String line = String.format("%-4s %-32.32s %-15s %sG", (i + 1) + ".", it.getNamaItem(), it.getItemType(), it.getHargaJual());
                            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + " " + AnsiColors.SOFT_WHITE + line + "  " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
                        }
                    }
                    System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╚════════════════════════════════════════════════════════════════════════════════════╝" + AnsiColors.RESET);
                    System.out.print("Masukkan index item yang ingin di-withdraw (0 batal): ");
                    int idx = inpInt.nextInt();
                    if (idx == 0) continue;
                    if (idx < 1 || idx > vItems.size()) {
                        System.out.println(AnsiColors.RED + "Index tidak valid." + AnsiColors.RESET);
                        continue;
                    }
                    Item chosen = vItems.get(idx - 1);
                    if (vault.withdraw(currentAccount, chosen)) {
                        System.out.println(AnsiColors.SOFT_GREEN + "Berhasil withdraw \"" + chosen.getNamaItem() + "\" ke Inventory." + AnsiColors.RESET);
                    } else {
                        System.out.println(AnsiColors.RED + "Gagal withdraw. Inventory sudah penuh, tidak bisa menarik item." + AnsiColors.RESET);
                    }
                } else if (pick == 3) {
                    System.out.println();
                    System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╔════════════════════════════════════════════════════════════════════════════════════╗" + AnsiColors.RESET);
                    System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "                              I S I   V A U L T                                      " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
                    System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
                    ArrayList<Item> vItems = vault.getItems();
                    if (vItems.isEmpty()) {
                        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + "                                  Vault masih kosong.                                " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
                    } else {
                        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + " " + AnsiColors.SOFT_GREEN + String.format("%-4s %-32s %-15s %s", "No.", "Nama Item", "Tipe", "Harga") + "                          " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
                        System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + " " + AnsiColors.DIM_GRAY + "-".repeat(76) + "  " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
                        for (int i = 0; i < vItems.size(); i++) {
                            Item it = vItems.get(i);
                            String line = String.format("%-4s %-32.32s %-15s %sG", (i + 1) + ".", it.getNamaItem(), it.getItemType(), it.getHargaJual());
                            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + " " + AnsiColors.SOFT_WHITE + line + "  " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
                        }
                    }
                    System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╚════════════════════════════════════════════════════════════════════════════════════╝" + AnsiColors.RESET);
                } else if (pick == 4) {
                    return;
                } else {
                    System.out.println("Pilihan tidak valid.");
                }
            } catch (Exception e) {
                inpInt.nextLine();
                System.out.println(AnsiColors.RED + "Input tidak valid." + AnsiColors.RESET);
            }
        }
    }

    public void musicPlayerMenu() {
        while (true) {
            System.out.println();
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╔════════════════════════════════════════════════════════════════════════════════════╗" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                                    " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "   ███╗   ███╗██╗   ██╗███████╗██╗ ██████╗    ██████╗ ██╗      █████╗ ██╗   ██╗     " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + AnsiColors.BOLD + "   ████╗ ████║██║   ██║██╔════╝██║██╔════╝    ██╔══██╗██║     ██╔══██╗╚██╗ ██╔╝     " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "   ██╔████╔██║██║   ██║███████╗██║██║         ██████╔╝██║     ███████║ ╚████╔╝      " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + AnsiColors.BOLD + "   ██║╚██╔╝██║██║   ██║╚════██║██║██║         ██╔═══╝ ██║     ██╔══██║  ╚██╔╝       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "   ██║ ╚═╝ ██║╚██████╔╝███████║██║╚██████╗    ██║     ███████╗██║  ██║   ██║        " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + AnsiColors.BOLD + "   ╚═╝     ╚═╝ ╚═════╝ ╚══════╝╚═╝ ╚═════╝    ╚═╝     ╚══════╝╚═╝  ╚═╝   ╚═╝        " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                                    " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + "                       *  Atur Suasana Permainan dengan Musik  *                    " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + "                                                                                    " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + "   Status   : " + (musicPlayer.isPlaying() ? (AnsiColors.SOFT_GREEN + "▶ Playing") : (AnsiColors.DIM_GRAY + "■ Stopped")) + "                                                             " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_WHITE + "   Now Play : " + AnsiColors.WARM_GOLD + (musicPlayer.getCurrentSong() == null ? "-" : musicPlayer.getCurrentSong()) + "                                                                     ".substring(Math.max(0, (musicPlayer.getCurrentSong() == null ? 1 : musicPlayer.getCurrentSong().length()) - 1)) + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + " " + AnsiColors.SOFT_GREEN + String.format("%-4s %-50s %-20s", "No.", "Judul Lagu", "Status") + "       " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + " " + AnsiColors.DIM_GRAY + "-".repeat(76) + "  " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "     ║" + AnsiColors.RESET);
            ArrayList<String> pl = musicPlayer.getPlaylist();
            for (int i = 0; i < pl.size(); i++) {
                String status;
                if (musicPlayer.isPlaying() && i == musicPlayer.getCurrentIndex()) {
                    status = AnsiColors.SOFT_GREEN + "▶ Now Playing";
                } else {
                    status = AnsiColors.DIM_GRAY + "○ Idle";
                }
                String line = String.format("%-4s %-50.50s", (i + 1) + ".", pl.get(i));
                System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + " " + AnsiColors.SOFT_WHITE + line + " " + status + " ".repeat(0) + " " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "                    ║" + AnsiColors.RESET);
            }
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╠════════════════════════════════════════════════════════════════════════════════════╣" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [1] Play   (pilih nomor lagu)      " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [2] Shuffle (acak playlist)           " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + " ".repeat(40) + "║" + " ".repeat(42) + " ║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.SOFT_GREEN + "  >  [3] Stop  (hentikan pemutaran)     " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET + AnsiColors.WARM_GOLD + "  >  [4] Kembali ke Main Menu              " + AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "║" + AnsiColors.RESET);
            System.out.println(AnsiColors.SOFT_TEAL + AnsiColors.BOLD + "╚════════════════════════════════════════════════════════════════════════════════════╝" + AnsiColors.RESET);
            System.out.println();
            System.out.print(AnsiColors.SOFT_WHITE + "Choose an option: " + AnsiColors.RESET);

            try {
                int pick = inpInt.nextInt();
                if (pick == 1) {
                    System.out.print("Masukkan nomor lagu yang ingin diputar: ");
                    int idx = inpInt.nextInt();
                    if (musicPlayer.play(idx)) {
                        System.out.println(AnsiColors.SOFT_GREEN + "▶ Sekarang memutar: \"" + musicPlayer.getCurrentSong() + "\"" + AnsiColors.RESET);
                    } else {
                        System.out.println(AnsiColors.RED + "Nomor lagu tidak valid." + AnsiColors.RESET);
                    }
                } else if (pick == 2) {
                    if (musicPlayer.shuffle()) {
                        System.out.println(AnsiColors.SOFT_GREEN + "Playlist diacak! Memutar: \"" + musicPlayer.getCurrentSong() + "\"" + AnsiColors.RESET);
                    } else {
                        System.out.println(AnsiColors.RED + "Playlist kosong, tidak bisa shuffle." + AnsiColors.RESET);
                    }
                } else if (pick == 3) {
                    musicPlayer.stop();
                    System.out.println(AnsiColors.DIM_GRAY + "Musik dihentikan." + AnsiColors.RESET);
                } else if (pick == 4) {
                    return;
                } else {
                    System.out.println("Pilihan tidak valid.");
                }
            } catch (Exception e) {
                inpInt.nextLine();
                System.out.println(AnsiColors.RED + "Input tidak valid." + AnsiColors.RESET);
            }
        }
    }
}

