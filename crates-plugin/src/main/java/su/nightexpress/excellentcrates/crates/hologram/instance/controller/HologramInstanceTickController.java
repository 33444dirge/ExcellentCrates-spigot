package su.nightexpress.excellentcrates.crates.hologram.instance.controller;

import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;

import su.nightexpress.engine.component.BaseTaskController;
import su.nightexpress.engine1.settings.ReadOnlySettings;
import su.nightexpress.excellentcrates.api.CratesPlugin;
import su.nightexpress.excellentcrates.crates.hologram.instance.HologramInstanceManager;
import su.nightexpress.excellentcrates.crates.hologram.instance.HologramVisibilityCalculator;
import su.nightexpress.excellentcrates.crates.hologram.instance.HologramVisibilityCalculator.VisibilityDiff;
import su.nightexpress.excellentcrates.crates.hologram.settings.HologramModuleSettings;

@NullMarked
public class HologramInstanceTickController extends BaseTaskController {

    private final ReadOnlySettings<HologramModuleSettings> settings;
    private final HologramVisibilityCalculator             visibilityCalculator;
    private volatile long generation;
    private final HologramInstanceManager                  instanceManager;

    public HologramInstanceTickController(CratesPlugin plugin,
                                          ReadOnlySettings<HologramModuleSettings> settings,
                                          HologramVisibilityCalculator visibilityCalculator,
                                          HologramInstanceManager instanceManager) {
        super(plugin);
        this.settings = settings;
        this.visibilityCalculator = visibilityCalculator;
        this.instanceManager = instanceManager;
    }

    @Override
    protected void onControllerReload() {
        this.shutdown();
        this.start();
    }

    @Override
    protected void onControllerShutdown() {
        this.generation++;

    }

    @Override
    protected void onControllerStart() {
        long interval = this.settings.get().updateInterval();
        this.addTask(scheduler -> scheduler.runTaskTimer(this::tickShowcases, 0L, interval));
    }

    private void tickShowcases() {
        long generation = this.generation;
        for (Player player : this.plugin.getServer().getOnlinePlayers()) {
            this.scheduler.runTask(player, () -> {
                if (generation != this.generation || !player.isOnline()) return;
                VisibilityDiff diff = this.visibilityCalculator.calculateDiff(player);
                diff.toHide().forEach(instance -> this.instanceManager.unsubscribe(player, instance));
                this.instanceManager.getPlayerSubscriptions(player.getUniqueId())
                    .forEach(instance -> instance.tick(player));
                diff.toShow().forEach(instance -> this.instanceManager.subscribe(player, instance));
            });
        }
    }
}
