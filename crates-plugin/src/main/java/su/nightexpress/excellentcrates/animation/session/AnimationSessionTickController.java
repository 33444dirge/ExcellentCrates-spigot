package su.nightexpress.excellentcrates.animation.session;

import org.jspecify.annotations.NullMarked;

import su.nightexpress.engine.component.BaseTaskController;
import su.nightexpress.excellentcrates.api.animation.AnimationInstance;
import su.nightexpress.nightcore.NightCorePlugin;

@NullMarked
public class AnimationSessionTickController extends BaseTaskController {

    private final AnimationSessionManager sessionManager;

    public AnimationSessionTickController(NightCorePlugin plugin, AnimationSessionManager sessionManager) {
        super(plugin);
        this.sessionManager = sessionManager;
    }

    @Override
    protected void onControllerReload() {

    }

    @Override
    protected void onControllerShutdown() {
        this.stopAllSessions();
    }

    @Override
    protected void onControllerStart() {
        // Each session owns its repeating player task.
    }

    private void stopAllSessions() {
        for (AnimationInstance session : this.sessionManager.getSessions()) {
            session.stop();
        }

        this.sessionManager.purgeStoppedSessions();
    }
}
