package su.nightexpress.excellentcrates.animation.session;

import java.util.UUID;
import org.junit.Test;
import su.nightexpress.excellentcrates.api.animation.AnimationInstance;

import static org.junit.Assert.*;

public class AnimationSessionManagerTest {
    private final AnimationSessionManager manager = new AnimationSessionManager();
    private final UUID player = UUID.randomUUID();

    private static class Roll implements AnimationInstance {
        int stops;
        public boolean isRunning() { return stops == 0; }
        public void start() {}
        public boolean tick() { return isRunning(); }
        public void stop() { stops++; }
    }

    @Test public void staleRetirementCannotDeleteNextRoll() {
        Roll previous = new Roll();
        Roll next = new Roll();
        manager.registerSession(player, previous);
        assertTrue(manager.removeIfCurrent(player, previous));
        manager.registerSession(player, next);
        assertFalse(manager.removeIfCurrent(player, previous));
        assertSame(next, manager.getSession(player));
    }

    @Test public void quitAndWorldChangeCompleteOnlyOnce() {
        Roll roll = new Roll();
        manager.registerSession(player, roll);
        manager.stopSession(player);
        manager.stopSession(player);
        assertEquals(1, roll.stops);
        assertFalse(manager.hasSession(player));
    }

    @Test public void completionMayStartAnotherRoll() {
        Roll next = new Roll();
        manager.registerSession(player, new Roll() {
            public void stop() {
                super.stop();
                manager.registerSession(player, next);
            }
        });
        manager.stopSession(player);
        manager.purgeStoppedSessions();
        assertSame(next, manager.getSession(player));
    }
}
