package com.planetrealms.toolkit.task.tick;

import com.planetrealms.toolkit.task.AbstractTaskScheduler;
import com.planetrealms.toolkit.task.Task;
import com.planetrealms.toolkit.task.TaskContext;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Range;

@RequiredArgsConstructor
public class TickBalancedScheduler extends AbstractTaskScheduler {
    private final @NotNull TickLoadDistributor tickLoadDistributor;
    private final int minTick;
    private final int maxTick;

    public @NotNull TaskContext schedule(@NotNull Task task, @Range(from = 1, to = 10) int intensity) {
        final int initialTick = tickLoadDistributor.getBestTick(minTick, maxTick, intensity);
        final TickBalancedTask balancedTask = new TickBalancedTask(tickLoadDistributor, task, intensity, initialTick);
        tickLoadDistributor.registerTask(initialTick, intensity);

        return super.schedule(balancedTask);
    }
}
