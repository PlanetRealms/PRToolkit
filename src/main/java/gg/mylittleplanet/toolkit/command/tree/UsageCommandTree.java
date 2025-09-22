package gg.mylittleplanet.toolkit.command.tree;

import dev.jorel.commandapi.AbstractArgumentTree;
import dev.jorel.commandapi.AbstractCommandTree;
import dev.jorel.commandapi.BukkitExecutable;
import dev.jorel.commandapi.arguments.AbstractArgument;
import dev.jorel.commandapi.arguments.Argument;
import dev.jorel.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.toolkit.config.sound.ConfigSound;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Command tree that provides usage help and incorrect usage feedback.
 * Supports nested argument trees and dynamic usage string generation.
 */
public class UsageCommandTree extends AbstractCommandTree<UsageCommandTree, Argument<?>, CommandSender> implements BukkitExecutable<UsageCommandTree> {
    /**
     * Message shown on incorrect usage.
     */
    public static @NotNull String INCORRECT_USAGE_MSG = "<red>Incorrect command usage. Correct usage: <usage>";
    /**
     * Optional sound played on incorrect usage.
     */
    public static @Nullable ConfigSound INCORRECT_USAGE_SOUND;

    private final List<AbstractArgumentTree<?, Argument<?>, CommandSender>[]> treeNodes = new ArrayList<>();

    /**
     * Creates a new UsageCommandTree for the given command name.
     *
     * @param commandName the root command name
     */
    public UsageCommandTree(@NotNull String commandName) {
        super(commandName);
    }

    public void load() {
        // If no executor is set, print possible usages on execution
        if (!this.getExecutor().hasAnyExecutors())
            this.executes((sender, args) -> {
                return this.sendHelpUsage(sender, args, null);
            });
    }

    /**
     * Adds a nested argument tree with usage tracking.
     *
     * @param trees argument trees to nest
     * @return this tree for chaining
     */
    @SafeVarargs
    public final UsageCommandTree thenNestedWithUsage(AbstractArgumentTree<?, Argument<?>, CommandSender>... trees) {
        if (trees.length > 0) {
            treeNodes.add(trees);
            AbstractArgumentTree<?, Argument<?>, CommandSender> combined = trees[trees.length - 1];
            for (int i = trees.length - 2; i >= 0; --i)
                combined = trees[i].then(combined);

            this.setHelpExecutor(trees);
            return this.then(combined);
        }
        return this;
    }

    @Override
    public UsageCommandTree then(AbstractArgumentTree<?, Argument<?>, CommandSender> tree) {
        treeNodes.add(new AbstractArgumentTree[]{tree});
        this.setHelpExecutor(tree);
        return super.then(tree);
    }

    /**
     * Sets help executors for the given argument trees.
     *
     * @param trees argument trees
     */
    @SafeVarargs
    private void setHelpExecutor(AbstractArgumentTree<?, Argument<?>, CommandSender>... trees) {
        for (final AbstractArgumentTree<?, Argument<?>, CommandSender> tree : trees) {
            final AbstractArgument<?, ?, ?, ?>[] cmdArgs = Arrays.stream(trees)
                    .filter(t -> t instanceof AbstractArgument)
                    .map(t -> (AbstractArgument<?, ?, ?, ?>) t)
                    .toArray(AbstractArgument<?, ?, ?, ?>[]::new);
            if (tree instanceof Argument<?> arg && !arg.getExecutor().hasAnyExecutors()) {

                // FIXME the issue is that there might be a node which has an executor at the end and is a perfect match
                //  but then there is one more node which extends it and should have no help executor on the one same arg (which already had executor previously with the same exact usage till now)
                //  and should only have the help commands on the next args

                arg.executes((sender, args) -> {
                    return this.sendHelpUsage(sender, args, arg, cmdArgs);
                });
            }
        }
    }

    /**
     * Sends usage help to the sender, building the usage string from matching argument trees.
     * Handles divergence in argument trees by showing options in (option1|option2) format.
     */
    private int sendHelpUsage(CommandSender sender, CommandArguments args, Argument<?> arg, AbstractArgument<?, ?, ?, ?>... cmdArgs) {
        final List<AbstractArgument<?, ?, ?, ?>> usedArgs = new ArrayList<>();

        for (AbstractArgument<?, ?, ?, ?> cmdArg : cmdArgs) {
            usedArgs.add(cmdArg);
            if (cmdArg.equals(arg))
                break;
        }

        // Find all trees that match the used arguments
        final List<AbstractArgumentTree<?, Argument<?>, CommandSender>[]> matchingTrees = treeNodes.stream()
                .filter(treeSet -> {
                    if (treeSet.length < usedArgs.size()) return false;
                    for (int i = 0; i < usedArgs.size(); i++) {
                        final AbstractArgumentTree<?, ?, ?> t = treeSet[i];
                        final String usedHelpString = this.getUsageString(usedArgs.get(i));
                        final String treeHelpString = this.getUsageString((AbstractArgument<?, ?, ?, ?>) t);
                        if (!usedHelpString.equals(treeHelpString)) return false;
                    }
                    return true;
                })
                .toList();

        System.out.println("TREE NODES: " + treeNodes.stream()
                .map(arr -> Arrays.toString(Arrays.stream(arr)
                        .map(t -> this.getUsageString((AbstractArgument<?, ?, ?, ?>) t))
                        .toArray(String[]::new)))
                .toList()
        );
        System.out.println("MATCHING TREES: " + matchingTrees.stream()
                .map(arr -> Arrays.toString(Arrays.stream(arr)
                        .map(t -> this.getUsageString((AbstractArgument<?, ?, ?, ?>) t))
                        .toArray(String[]::new)))
                .toList()
        );


        // Build usage string
        final StringBuilder usageString = new StringBuilder(this.getName());
        if (!matchingTrees.isEmpty()) {
            final int minLength = matchingTrees.stream().mapToInt(arr -> arr.length).min().orElse(0);
            int divergeIndex = usedArgs.size();
            // Find divergence point
            for (int i = usedArgs.size(); i < minLength; i++) {
                final String first = this.getUsageString((AbstractArgument<?, ?, ?, ?>) matchingTrees.getFirst()[i]);
                final int finalI = i;
                final boolean allSame = matchingTrees.stream()
                        .allMatch(arr ->
                                this.getUsageString((AbstractArgument<?, ?, ?, ?>) arr[finalI]).equals(first)
                        );
                if (!allSame) {
                    divergeIndex = i;
                    break;
                }
            }
            // Build common part
            for (int i = 0; i < divergeIndex; i++)
                usageString.append(" ").append(this.getUsageString((AbstractArgument<?, ?, ?, ?>) matchingTrees.getFirst()[i]));

            // Build divergent part using getUsageString for each option
            if (matchingTrees.size() == 1) {
                // Only one tree, show full path
                final AbstractArgumentTree<?, Argument<?>, CommandSender>[] arr = matchingTrees.getFirst();
                for (int i = divergeIndex; i < arr.length; i++)
                    usageString.append(" ").append(this.getUsageString((AbstractArgument<?, ?, ?, ?>) arr[i]));
            } else if (divergeIndex < minLength) {
                // Multiple trees, show only the next argument at divergence
                final List<String> options = new ArrayList<>();
                for (AbstractArgumentTree<?, Argument<?>, CommandSender>[] arr : matchingTrees) {
                    if (arr.length > divergeIndex) {
                        options.add(this.getUsageString((AbstractArgument<?, ?, ?, ?>) arr[divergeIndex]));
                    }
                }
                final List<String> distinctOptions = options.stream().distinct().toList();
                if (distinctOptions.size() > 1)
                    usageString.append(" (").append(String.join(")(", distinctOptions)).append(")");
                else if (distinctOptions.size() == 1)
                    usageString.append(" ").append(distinctOptions.getFirst());
            }
        }

        sender.sendMessage(ColorUtils.color(
                INCORRECT_USAGE_MSG,
                Placeholder.parsed("usage", usageString.toString())
        ));

        if (sender instanceof Player player && INCORRECT_USAGE_SOUND != null)
            INCORRECT_USAGE_SOUND.play(player);
        return 1;
    }


    @Override
    public UsageCommandTree instance() {
        return this;
    }

    /**
     * Returns the usage string for the given argument.
     *
     * @param arg argument
     * @return usage string
     */
    private String getUsageString(AbstractArgument<?, ?, ?, ?> arg) {
        return arg.isOptional()
                ? "[" + arg.getNodeName() + "]"
                : arg.getHelpString();
    }
}
