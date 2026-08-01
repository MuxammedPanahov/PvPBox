package com.pvpcabin;

import org.bukkit.plugin.java.JavaPlugin;

public class PvPCabinPlugin extends JavaPlugin {

    private static PvPCabinPlugin instance;
    private CabinManager cabinManager;
    private SelectionManager selectionManager;
    private BarrierManager barrierManager;
    private DuelManager duelManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        
        this.cabinManager = new CabinManager(this);
        this.selectionManager = new SelectionManager();
        this.barrierManager = new BarrierManager(this);
        this.duelManager = new DuelManager(this, cabinManager, barrierManager);
        
        PvPCabinCommand cmd = new PvPCabinCommand(this);
        getCommand("pvpcabin").setExecutor(cmd);
        getCommand("pvpcabin").setTabCompleter(cmd);
        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
        
        getLogger().info("PvPCabin enabled!");
    }

    @Override
    public void onDisable() {
        if (barrierManager != null) barrierManager.removeAllBarriers();
        getLogger().info("PvPCabin disabled!");
    }

    public static PvPCabinPlugin getInstance() { return instance; }
    public CabinManager getCabinManager() { return cabinManager; }
    public SelectionManager getSelectionManager() { return selectionManager; }
    public BarrierManager getBarrierManager() { return barrierManager; }
    public DuelManager getDuelManager() { return duelManager; }
}
