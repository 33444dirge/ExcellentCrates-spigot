package su.nightexpress.excellentcrates.effect.instance;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.jspecify.annotations.NullMarked;

import su.nightexpress.engine.bukkit.particle.ParticleSpawner;
import su.nightexpress.excellentcrates.api.crate.block.position.CratePosition;
import su.nightexpress.excellentcrates.api.effect.EffectInstance;

@NullMarked
public class EffectInstanceService {

    private final ParticleSpawner particleSpawner;

    // Using ConcurrentHashMap ensures thread safety if positions are added/removed asymmetrically 
    private final Map<CratePosition, EffectInstance> activeEffects;

    public EffectInstanceService(ParticleSpawner particleSpawner) {
        this.particleSpawner = particleSpawner;
        this.activeEffects = new ConcurrentHashMap<>();
    }

    public void tick(su.nightexpress.nightcore.bridge.scheduler.AdaptedScheduler scheduler) {
        this.activeEffects.forEach((position, instance) -> {
            var world = org.bukkit.Bukkit.getWorld(position.worldKey().bukkit());
            if (world == null || !position.position().toChunkPos().isLoaded(world)) return;
            scheduler.runTask(position.position().toLocation(world), () -> {
                if (this.activeEffects.get(position) == instance) instance.tick(this.particleSpawner);
            });
        });
    }

    public void registerInstance(CratePosition position, EffectInstance instance) {
        this.activeEffects.put(position, instance);
    }

    public void unregisterInstance(CratePosition position) {
        this.activeEffects.remove(position);
    }

    public Set<EffectInstance> getActiveInstances() {
        return Set.copyOf(this.activeEffects.values());
    }
}
