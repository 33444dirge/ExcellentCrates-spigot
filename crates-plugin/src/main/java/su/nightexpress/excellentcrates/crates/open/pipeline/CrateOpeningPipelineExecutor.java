package su.nightexpress.excellentcrates.crates.open.pipeline;

import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;

import su.nightexpress.excellentcrates.api.crate.Crate;
import su.nightexpress.excellentcrates.api.crate.component.CrateComponentKeys;
import su.nightexpress.excellentcrates.api.crate.open.OpenActionsComponent;
import su.nightexpress.excellentcrates.api.crate.pipeline.PipelineExecutor;
import su.nightexpress.excellentcrates.api.crate.pipeline.context.PipelineContext;
import su.nightexpress.excellentcrates.api.crate.placeholder.CratePlaceholders;
import su.nightexpress.nightcore.util.placeholder.CommonPlaceholders;
import su.nightexpress.nightcore.util.placeholder.PlaceholderContext;

@NullMarked
public class CrateOpeningPipelineExecutor implements PipelineExecutor {

    private final Plugin plugin;
    private final CratePlaceholders cratePlaceholders;

    public CrateOpeningPipelineExecutor(Plugin plugin, CratePlaceholders cratePlaceholders) {
        this.plugin = plugin;
        this.cratePlaceholders = cratePlaceholders;
    }

    private void dispatch(String command) {
        Runnable action = () -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
        if (Bukkit.isGlobalTickThread()) action.run();
        else Bukkit.getGlobalRegionScheduler().execute(this.plugin, action);
    }

    @Override
    public void execute(Player player, Crate crate, PipelineContext context) {
        OpenActionsComponent component = crate.getComponentOrNull(CrateComponentKeys.OPEN_ACTIONS);
        if (component == null || !component.isEnabled()) return;

        List<String> commands = component.getCommands();
        if (commands.isEmpty()) return;

        PlaceholderContext placeholders = PlaceholderContext.builder()
            .apply(this.cratePlaceholders.allPlaceholders(crate, player))
            .andThen(CommonPlaceholders.forPlaceholderAPI(player))
            .build();

        for (String command : commands) {
            String parsedCommand = placeholders.apply(command);
            this.dispatch(parsedCommand);
        }
    }
}
