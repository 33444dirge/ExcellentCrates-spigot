package su.nightexpress.excellentcrates.core.animation;

import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;

import su.nightexpress.excellentcrates.api.animation.AnimationContext;
import su.nightexpress.excellentcrates.api.animation.AnimationInstance;
import su.nightexpress.excellentcrates.api.crate.Crate;
import su.nightexpress.excellentcrates.api.crate.pipeline.reward.PipelineReward;
import su.nightexpress.excellentcrates.api.reward.Reward;
import su.nightexpress.excellentcrates.api.reward.preview.RewardPreviewAPI;

@NullMarked
public abstract class BaseAnimationInstance implements AnimationInstance {

    protected final Player           player;
    protected final Location         location;
    protected final Crate            crate;
    protected final PipelineReward   reward;
    protected final List<Reward>     availableRewards;
    protected final RewardPreviewAPI rewardPreview;

    protected final Runnable onComplete;

    private volatile boolean running;

    public BaseAnimationInstance(AnimationContext context, Runnable onComplete) {
        this.player = context.player();
        this.location = context.location();
        this.crate = context.crate();
        this.reward = context.reward();
        this.availableRewards = context.availableRewards();
        this.rewardPreview = context.rewardPreview();

        this.onComplete = onComplete;
    }

    protected static void removeDisplay(Entity display) {
        if (Bukkit.isOwnedByCurrentRegion(display)) {
            display.remove();
            return;
        }
        var plugin = JavaPlugin.getProvidingPlugin(BaseAnimationInstance.class);
        if (plugin.isEnabled()) {
            display.getScheduler().run(plugin, task -> display.remove(), null);
        }
    }

    public void complete() {
        this.onComplete.run();
    }


    @Override
    public boolean isRunning() {
        return this.running;
    }

    @Override
    public void start() {
        this.running = true;
        this.onStart();
    }

    @Override
    public synchronized void stop() {
        if (!this.running) return;
        this.running = false;
        try {
            this.onStop();
        }
        finally {
            this.complete();
        }
    }

    @Override
    public boolean tick() {
        return this.running && this.onTick();
    }

    protected abstract void onStart();

    protected abstract void onStop();

    protected abstract boolean onTick();
}
