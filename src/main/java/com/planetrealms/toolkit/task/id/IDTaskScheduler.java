package com.planetrealms.toolkit.task.id;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.toolkit.task.Task;
import com.planetrealms.toolkit.task.TaskContext;
import com.planetrealms.toolkit.task.TaskScheduler;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;

import static com.planetrealms.toolkit.PRToolkit.DEBUG_LOGGER;

@RequiredArgsConstructor
public class IDTaskScheduler extends TaskScheduler {
    private final @NotNull Map<@NotNull String, @NotNull TaskContext> idTasks = new ConcurrentHashMap<>();

    /**
     * Schedules a task with a unique ID. If a task with the same ID already exists, it will be canceled and replaced.
     *
     * @param taskId The unique ID for the task.
     * @param task   The task to be scheduled.
     * @return The TaskContext of the scheduled task.
     */
    public @NotNull TaskContext schedule(@NotNull String taskId,
                                         @NotNull Task task,
                                         @NotNull BiConsumer<@NotNull String, @NotNull TaskContext> onDuplicateRemove) {
        // this is done so the task removes itself from the map when it completes
        final IDTask idTask = new IDTask(this, taskId, task);

        final TaskContext context = this.scheduleInternal(idTask);

        if (idTasks.containsKey(taskId)) {
            final var existingContext = idTasks.get(taskId);
            onDuplicateRemove.accept(taskId, existingContext);
        }

        idTasks.put(taskId, context);

        return context;
    }

    public @NotNull TaskContext schedule(@NotNull String taskId,
                                         @NotNull Task task) {
        return this.schedule(taskId, task, (id, context) -> {
            DEBUG_LOGGER.error(DebugSourceImpl.TASK, "Task with ID " + id + " was already scheduled. Cancelling the existing task.");
            context.cancel();
        });
    }

    // FIXME we can make a change to make this method protected and override only in certain impls
    @Override
    public @NotNull TaskContext schedule(@NotNull Task task) {
        throw new UnsupportedOperationException("Use schedule(String taskId, Task task) instead.");
    }

    private @NotNull TaskContext scheduleInternal(@NotNull Task task) {
        return super.schedule(task);
    }

    /**
     * Cancels the task with the given ID if it exists.
     *
     * @param taskId The ID of the task to cancel.
     * @return true if the task was found and removed, false otherwise.
     */
    public boolean removeIdTask(@NotNull String taskId) {
        return idTasks.remove(taskId) != null;
    }

    public @Nullable TaskContext getIdTask(@NotNull String taskId) {
        return idTasks.get(taskId);
    }
}
