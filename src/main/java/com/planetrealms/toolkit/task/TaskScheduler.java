package com.planetrealms.toolkit.task;

import com.planetrealms.toolkit.date.CustomTimeUnit;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Unmodifiable;

import java.util.HashSet;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import java.util.Set;

/**
 * Utility class responsible for scheduling tasks based on their configuration.
 * Supports asynchronous and synchronous task scheduling with configurable initial delay,
 * interval, duration, and repetition settings.
 *
 * <p>Schedules tasks within the Bukkit server, allowing for both one-time and repeating tasks.
 * Handles completion and cancellation conditions based on the task's configuration.</p>
 */
@NotNullByDefault
public class TaskScheduler {
    final Set<TaskContext> runningTasks = new HashSet<>();

    /**
     * Schedules the given {@link Task} according to its {@link TaskConfiguration}.
     * The task is executed either asynchronously or synchronously based on its configuration,
     * with optional initial delay, interval, and completion criteria.
     *
     * @param task the {@link Task} to be scheduled
     * @return a {@link TaskContext} providing runtime information and control over the task's execution
     */
    public TaskContext schedule(final Task task) {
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

        runningTasks.add(context);
        task.onStart(context); // Call onStart immediately after creation

        return context;
    }

    /**
     * Runs a supplier asynchronously using this scheduler and completes a future
     * with its result. Scheduling failures and exceptions thrown by the supplier
     * are propagated as exceptional future completions.
     *
     * <p>The supplier must not access Bukkit API methods that require the main
     * thread. Use a synchronous task for those operations.</p>
     *
     * @param plugin the plugin that owns the scheduled task
     * @param supplier the work to execute off the main thread
     * @param <R> the type of result supplied
     * @return a future completing with the result or exceptionally on failure
     */
    public <R> CompletableFuture<R> supplyAsync(
            JavaPlugin plugin,
            Supplier<R> supplier
    ) {
        final CompletableFuture<R> future = new CompletableFuture<>();
        try {
            this.schedule(Tasks.async(
                    plugin,
                    _ -> completeSupply(future, supplier)
            ));
        } catch (Throwable error) {
            future.completeExceptionally(error);
        }
        return future;
    }

    /**
     * Runs a supplier on the Bukkit main thread and completes a future with its
     * result. Runs immediately when already on the primary thread; otherwise
     * schedules a synchronous task. This allows callers to use the same
     * API from server threads and asynchronous RabbitMQ callbacks.
     *
     * <p>Both scheduling failures and supplier failures complete the future
     * exceptionally. This method never blocks the calling thread waiting for
     * the main thread.</p>
     *
     * @param plugin the plugin that owns the scheduled task
     * @param supplier the main-thread operation to execute
     * @param <R> the operation's result type
     * @return the operation's future result
     */
    public <R> CompletableFuture<R> supplySync(
            JavaPlugin plugin,
            Supplier<R> supplier
    ) {
        final CompletableFuture<R> future = new CompletableFuture<>();
        if (Bukkit.isPrimaryThread()) {
            completeSupply(future, supplier);
            return future;
        }

        try {
            this.schedule(Tasks.sync(
                    plugin,
                    _ -> completeSupply(future, supplier)
            ));
        } catch (Throwable error) {
            future.completeExceptionally(error);
        }
        return future;
    }

    private static <R> void completeSupply(
            CompletableFuture<R> future,
            Supplier<R> supplier
    ) {
        try {
            future.complete(supplier.get());
        } catch (Throwable error) {
            future.completeExceptionally(error);
        }
    }

    /**
     * Gets the set of currently running tasks.
     *
     * @return a set of running {@link TaskContext}s
     */
    @Unmodifiable
    public Set<TaskContext> getRunningTasks() {
        return Set.copyOf(runningTasks);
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