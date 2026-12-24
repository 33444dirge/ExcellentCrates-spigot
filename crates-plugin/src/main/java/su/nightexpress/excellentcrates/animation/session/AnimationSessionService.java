package su.nightexpress.excellentcrates.animation.session;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jspecify.annotations.NullMarked;

import su.nightexpress.engine1.action.ActionResult;
import su.nightexpress.excellentcrates.animation.lang.AnimationsLang;
import su.nightexpress.excellentcrates.api.animation.AnimationContext;
import su.nightexpress.excellentcrates.api.animation.AnimationInstance;
import su.nightexpress.excellentcrates.api.animation.AnimationProfile;

@NullMarked
public class AnimationSessionService {

    private final Plugin plugin;
    private final AnimationSessionManager sessionManager;

    public AnimationSessionService(Plugin plugin, AnimationSessionManager sessionManager) {
        this.plugin = plugin;
        this.sessionManager = sessionManager;
    }

    public ActionResult checkActiveSession(Player player) {
        if (this.sessionManager.hasSession(player.getUniqueId())) {
            return ActionResult.fail(AnimationsLang.GENERIC_ANIMATION_SESSION_ACTIVE);
        }
        return ActionResult.ok();
    }

    public ActionResult startSession(AnimationProfile profile, AnimationContext context, Runnable onComplete) {
        Player player = context.player();

        ActionResult result = this.checkActiveSession(player);
        if (!result.success()) {
            return result;
        }

        // The player may have changed worlds between consecutive rolls.
        if (!player.isOnline() || !this.plugin.isEnabled() || player.getWorld() != context.location().getWorld()
            || !Bukkit.isOwnedByCurrentRegion(context.location())) {
            onComplete.run();
            return ActionResult.ok();
        }

        AnimationInstance instance = profile.createInstance(context, onComplete);
        this.sessionManager.registerSession(player.getUniqueId(), instance);
        instance.start();

        // The task follows the player. Never touch the original display from another region.
        var id = player.getUniqueId();
        var task = player.getScheduler().runAtFixedRate(this.plugin, scheduled -> {
            if (this.sessionManager.getSession(id) != instance || !instance.isRunning()) {
                scheduled.cancel();
                return;
            }
            boolean keep = false;
            try {
                keep = Bukkit.isOwnedByCurrentRegion(context.location()) && instance.tick();
            }
            finally {
                if (!keep) {
                    scheduled.cancel();
                    if (this.sessionManager.removeIfCurrent(id, instance)) instance.stop();
                }
            }
        }, () -> this.sessionManager.removeIfCurrent(id, instance), 1L, 1L);
        if (task == null && this.sessionManager.removeIfCurrent(id, instance)) {
            instance.stop();
        }

        return ActionResult.ok();
    }
}
