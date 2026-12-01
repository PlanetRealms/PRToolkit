package com.planetrealms.toolkit.task;

import com.planetrealms.toolkit.date.CustomTimeUnit;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Unmodifiable;

import java.util.HashSet;
import java.util.Set;

/**
 * Base class for task schedulers that manage Bukkit task execution and lifecycle tracking.
 *
 * <p>Provides core scheduling mechanics via a protected {@link #schedule(Task)} method,
 * allowing concrete subclasses to expose only the scheduling entry points appropriate
 * for their semantics (e.g., standard scheduling, ID-keyed scheduling, or tick-balanced
 * scheduling).</p>
 */
@NotNullByDefault
public abstract class AbstractTaskScheduler {
    final Set<TaskContext> runningTasks = new HashSet<>();

    /**
     * Schedules the given {@link Task} according to its {@link TaskConfiguration}.
     * The task is executed either asynchronously or synchronously based on its configuration,
     * with optional initial delay, interval, and completion criteria.
     *
     * @param task the {@link Task} to be scheduled
     * @return a {@link TaskContext} providing runtime information and control over the task's execution
     */
    protected TaskContext schedule(final Task task) {
        final TaskConfiguration config = task.getConfiguration();
        final CustomTimeUnit timeUnit = config.getTimeUnit();
        final JavaPlugin plugin = task.getPlugin();

        final TaskContext[] taskContext = new TaskContext[1];

        final Runnable runnable = () -> {
            final TaskContext context = taskContext[0];
            if (context == null) return; // Safety check

            // Check continuation condition
            if (config.getContinueCondition() != null && !config.getContinueCondition().apply(context)) {
                context.cancelInternal();
                task.onComplete(context, Task.CompletionReason.CONDITION_FALSE);
                return;
            }

            // Execute the task
            task.execute(context);
            context.incrementExecutionCount();

            // If no interval is set, treat it as a one-shot task
            if (config.getInterval() == null && config.getDuration() == null && config.getRepetitions() == null) {
                context.cancelInternal();
                task.onComplete(context, Task.CompletionReason.COMPLETED);
                return;
            }

            // Check completion conditions
            final boolean repetitionsReached = config.getRepetitions() != null &&
                    context.getExecutionCount() >= config.getRepetitions();

            if (repetitionsReached) {
                context.cancelInternal();
                task.onComplete(context, Task.CompletionReason.REPETITIONS_REACHED);
            }
        };

        BukkitTask bukkitTask;
        // Schedule based on configuration and create BukkitTask
        if (config.getInterval() == null) {
            if (config.isAsync())
                bukkitTask = Bukkit.getScheduler().runTaskLaterAsynchronously(plugin, runnable, timeUnit.toTicks(config.getInitialDelay()));
            else
                bukkitTask = Bukkit.getScheduler().runTaskLater(plugin, runnable, timeUnit.toTicks(config.getInitialDelay()));
        } else {
            if (config.isAsync()) {
                bukkitTask = Bukkit.getScheduler().runTaskTimerAsynchronously(
                        plugin,
                        runnable,
                        timeUnit.toTicks(config.getInitialDelay()),
                        timeUnit.toTicks(config.getInterval())
                );
            } else {
                bukkitTask = Bukkit.getScheduler().runTaskTimer(
                        plugin,
                        runnable,
                        timeUnit.toTicks(config.getInitialDelay()),
                        timeUnit.toTicks(config.getInterval())
                );
            }
        }

        // Create TaskContext immediately
        final TaskContext context = new TaskContext(this, task, bukkitTask);
        taskContext[0] = context;

        // Schedule duration-based completion if needed
        if (config.getDuration() != null) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (context.isCancelled()) return;
                context.cancelInternal();
                task.onComplete(context, Task.CompletionReason.DURATION_REACHED);
            }, timeUnit.toTicks(config.getDuration()));
        }

        this.runningTasks.add(context);
        task.onStart(context); // Call onStart immediately after creation

        return context;
    }

    /**
     * Gets the set of currently running tasks.
     *
     * @return a set of running {@link TaskContext}s
     */
    @Unmodifiable
    public Set<TaskContext> getRunningTasks() {
        return Set.copyOf(this.runningTasks);
    }

    /**
     * Cancels all currently running tasks.
     */
    public void cancelAllTasks() {
        final var tasks = this.getRunningTasks();
        this.runningTasks.clear();
        for (TaskContext context : tasks) {
            context.cancelInternal();
            context.getTask().onComplete(context, Task.CompletionReason.CANCELLED);
        }
    }
}
