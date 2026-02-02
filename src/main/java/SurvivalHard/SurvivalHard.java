// src/main/java/SurvivalHard/SurvivalHard.java
package SurvivalHard;

import SurvivalHard.commands.HardModeCommand;
import SurvivalHard.commands.DifficultyCommand;
import SurvivalHard.commands.GiveCommand;
import SurvivalHard.commands.EventCustomCommand;
import SurvivalHard.listeners.entitylisteners.MobAttackListener;
import SurvivalHard.listeners.entitylisteners.MobEnhancementListener;
import SurvivalHard.listeners.itemlisteners.ConsumableListener;
import SurvivalHard.listeners.menulisteners.SkillsMenuListener;
import SurvivalHard.listeners.playerlisteners.CraftingListener;
import SurvivalHard.listeners.playerlisteners.PlayerDamageListener;
import SurvivalHard.listeners.skilllisteners.BrewingSkillListener;
import SurvivalHard.listeners.skilllisteners.CombatSkillListener;
import SurvivalHard.listeners.skilllisteners.EnchantingSkillListener;
import SurvivalHard.listeners.skilllisteners.FishingSkillListener;
import SurvivalHard.listeners.skilllisteners.SkillXPListener;
import SurvivalHard.managers.DifficultyManager;
import SurvivalHard.managers.SkillManager;
import SurvivalHard.utils.InventoryUtils;
import SurvivalHard.utils.ChatUtils;
import SurvivalHard.constants.SkillXPMap;
import SurvivalHard.items.consumables.Consumables;
import SurvivalHard.items.tools.GrapplingHook;
import SurvivalHard.items.tools.Backpack;
import SurvivalHard.commands.SkillAdminCommand;
import SurvivalHard.constants.SkillBonuses;
import SurvivalHard.utils.ItemTypeUtils;
import SurvivalHard.listeners.abilitylisteners.RapidFireListener;
import SurvivalHard.listeners.abilitylisteners.ShockwaveListener;
import SurvivalHard.listeners.itemlisteners.toollisteners.GrapplingHookListener;
import SurvivalHard.listeners.itemlisteners.toollisteners.BackpackListener;
import SurvivalHard.listeners.itemlisteners.toollisteners.BoomerangListener;
import SurvivalHard.managers.ConsumableManager;
import SurvivalHard.managers.ManaManager;
import SurvivalHard.listeners.abilitylisteners.DoubleJumpListener;
import SurvivalHard.managers.StatManager;
import SurvivalHard.managers.CustomPlayerManager;
import org.bukkit.plugin.java.JavaPlugin;

import SurvivalHard.listeners.entitylisteners.CreeperTrailListener;
import SurvivalHard.listeners.playerlisteners.CustomDamageCalculationListener;

import SurvivalHard.managers.EventManager;
import SurvivalHard.managers.RecipeManager;

public class SurvivalHard extends JavaPlugin {
    private static SurvivalHard instance;
    private DifficultyManager difficultyManager;
    private SkillManager skillManager;
    private ManaManager manaManager;
    private HardModeCommand hardModeCommand;
    private InventoryUtils inventoryUtils;
    private ChatUtils chatUtils;
    private SkillXPMap skillXPMap;
    private SkillBonuses skillBonuses;
    private ItemTypeUtils itemTypeUtils;
    private Consumables consumables;
    private GrapplingHook grapplingHook;
    private ConsumableManager effectManager;
    private CustomPlayerManager customPlayerManager;
    private StatManager statManager;
    private CustomDamageCalculationListener customDamageCalculationListener;
    private EventManager eventManager;
    private RecipeManager recipeManager;

    public void onEnable() {
        instance = this;
        // Initialize utilities first
        consumables = new Consumables();
        grapplingHook = new GrapplingHook();
        Backpack backpack = new Backpack();
        chatUtils = new ChatUtils();
        itemTypeUtils = new ItemTypeUtils();
        // Initialize managers
        effectManager = new ConsumableManager(this);

        skillBonuses = new SkillBonuses();
        skillManager = new SkillManager(this, skillBonuses);

        statManager = new StatManager(skillManager, skillBonuses, effectManager);
        manaManager = new ManaManager(this, chatUtils);
        difficultyManager = new DifficultyManager(this, skillManager);
        customPlayerManager = new CustomPlayerManager(statManager);
        // Initialize EffectManager
        customDamageCalculationListener = new CustomDamageCalculationListener(customPlayerManager, skillManager,
                skillBonuses);
        // Update InventoryUtils initialization
        inventoryUtils = new InventoryUtils(this, chatUtils, skillManager, skillBonuses);

        // Create the HardModeCommand instance
        hardModeCommand = new HardModeCommand(this, inventoryUtils);

        skillXPMap = new SkillXPMap();

        // Initialize RecipeManager and register custom recipes
        recipeManager = new RecipeManager(this);
        recipeManager.registerCustomRecipes();

        // Register event listeners
        getServer().getPluginManager().registerEvents(new BrewingSkillListener(this, skillManager, skillBonuses), this);
        getServer().getPluginManager().registerEvents(new MobEnhancementListener(this, difficultyManager), this);
        getServer().getPluginManager().registerEvents(new MobAttackListener(effectManager), this);
        getServer().getPluginManager().registerEvents(new CreeperTrailListener(this), this);
        getServer().getPluginManager().registerEvents(new SkillXPListener(this, skillManager, skillXPMap, skillBonuses),
                this);
        getServer().getPluginManager()
                .registerEvents(new SkillsMenuListener(inventoryUtils), this);
        getServer().getPluginManager().registerEvents(new ConsumableListener(effectManager, consumables), this);
        getServer().getPluginManager().registerEvents(new GrapplingHookListener(grapplingHook), this);
        // Update CombatSkillListener registration
        getServer().getPluginManager().registerEvents(
                new CombatSkillListener(this, skillManager, skillBonuses, itemTypeUtils,
                        customDamageCalculationListener),
                this);

        getServer().getPluginManager().registerEvents(new EnchantingSkillListener(this, skillManager, skillBonuses),
                this);
        getServer().getPluginManager().registerEvents(new FishingSkillListener(this, skillManager, skillBonuses), this);
        getServer().getPluginManager()
                .registerEvents(new RapidFireListener(this, skillBonuses, skillManager, itemTypeUtils), this);
        getServer().getPluginManager()
                .registerEvents(new ShockwaveListener(this, skillBonuses, skillManager, itemTypeUtils), this);
        getServer().getPluginManager().registerEvents(new DoubleJumpListener(manaManager), this);
        getServer().getPluginManager().registerEvents(customPlayerManager, this);
        getServer().getPluginManager().registerEvents(new CraftingListener(), this);
        getServer().getPluginManager().registerEvents(new PlayerDamageListener(customPlayerManager), this);
        getServer().getPluginManager().registerEvents(customDamageCalculationListener, this);
        getServer().getPluginManager().registerEvents(new BackpackListener(new Backpack()), this);
        getServer().getPluginManager().registerEvents(new BoomerangListener(), this);

        // Existing command registration...
        getCommand("hardmode").setExecutor(hardModeCommand);

        // New: Register skill admin command
        SkillAdminCommand skillAdminCommand = new SkillAdminCommand(this, skillManager, chatUtils);
        getCommand("skillxp").setExecutor(skillAdminCommand);
        getCommand("skillxp").setTabCompleter(skillAdminCommand);

        // Register difficulty command
        DifficultyCommand difficultyCommand = new DifficultyCommand(this, chatUtils);
        getCommand("difficulty").setExecutor(difficultyCommand);
        getCommand("difficulty").setTabCompleter(difficultyCommand);

        // Register give command
        GiveCommand giveCommand = new GiveCommand(this, consumables, grapplingHook, backpack, chatUtils);
        getCommand("givecustom").setExecutor(giveCommand);
        getCommand("givecustom").setTabCompleter(giveCommand);

        // Register event custom command
        EventCustomCommand eventCustomCommand = new EventCustomCommand(this, chatUtils);
        getCommand("eventcustom").setExecutor(eventCustomCommand);
        getCommand("eventcustom").setTabCompleter(eventCustomCommand);

        // Initialize EventManager
        eventManager = new EventManager(this);

        getLogger().info("SurvivalHard plugin is enabled!");
    }

    @Override
    public void onDisable() {
        // Save all skill data when the server shuts down
        if (skillManager != null) {
            skillManager.saveAllData();
        }

        getLogger().info("SurvivalHard plugin is disabled!");
    }

    public DifficultyManager getDifficultyManager() {
        return difficultyManager;
    }

    public SkillManager getSkillManager() {
        return skillManager;
    }

    public ManaManager getManaManager() {
        return manaManager;
    }

    public ConsumableManager getEffectManager() {
        return effectManager;
    }

    public static SurvivalHard getInstance() {
        return instance;
    }

    public EventManager getEventManager() {
        return eventManager;
    }

    public RecipeManager getRecipeManager() {
        return recipeManager;
    }
}