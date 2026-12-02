package com.planetrealms.toolkit.task;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

/**
 * Utility class responsible for scheduling tasks based on their configuration.
 * Supports asynchronous and synchronous task scheduling with configurable initial delay,
 * interval, duration, and repetition settings.
 *
 * <p>Schedules tasks within the Bukkit server, allowing for both one-time and repeating tasks.
 * Handles completion and cancellation conditions based on the task's configuration.</p>
 */
@NotNullByDefault
public class TaskScheduler extends AbstractTaskScheduler {

    @Override
    public TaskContext schedule(final Task task) {
        return super.schedule(task);
    }

    /**
     * Ensures that an action runs off the Bukkit main thread.
     *
     * <p>Runs immediately on the calling thread when already off the primary thread;
     * otherwise schedules an asynchronous task using this scheduler.</p>
     *
     * <p>The action must not access Bukkit API methods that require the main thread.</p>
     *
     * @param plugin the plugin that owns the scheduled task if offloading is required
     * @param action the work to execute off the main thread
     */
    public void ensureAsync(
            JavaPlugin plugin,
            Runnable action
    ) {
        if (!Bukkit.isPrimaryThread()) {
            action.run();
            return;
        }

        this.schedule(Tasks.async(plugin, _ -> action.run()));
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
}