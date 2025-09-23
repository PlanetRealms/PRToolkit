package gg.mylittleplanet.toolkit.command.tree;

import dev.jorel.commandapi.AbstractArgumentTree;
import dev.jorel.commandapi.AbstractCommandTree;
import dev.jorel.commandapi.BukkitExecutable;
import dev.jorel.commandapi.arguments.AbstractArgument;
import dev.jorel.commandapi.arguments.Argument;
import dev.jorel.commandapi.arguments.MultiLiteralArgument;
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
import java.util.Comparator;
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
                // Find the current argument's position in the trees array
                int currentArgIndex = -1;
                for (int i = 0; i < trees.length; i++) {
                    if (trees[i].equals(tree)) {
                        currentArgIndex = i;
                        break;
                    }
                }

                // Check if there's another tree node with an executor at the same logical position
                boolean shouldSkipHelp = false;

                for (AbstractArgumentTree<?, Argument<?>, CommandSender>[] treeNode : treeNodes) {
                    // Skip if this is the same tree node we're currently processing
                    if (treeNode == trees) continue;

                    // Check if this tree node has the same path up to current argument
                    if (treeNode.length > currentArgIndex) {
                        boolean pathMatches = true;
                        for (int i = 0; i <= currentArgIndex; i++) {

                            // Compare by usage string instead of reference equality
                            String currentUsage = this.getUsageString((AbstractArgument<?, ?, ?, ?>) trees[i]);
                            String treeUsage = this.getUsageString((AbstractArgument<?, ?, ?, ?>) treeNode[i]);

                            if (!currentUsage.equals(treeUsage)) {
                                pathMatches = false;
                                break;
                            }
                        }


                        // If path matches and this tree node has an executor at the current position
                        if (pathMatches) {
                            if (treeNode[currentArgIndex] instanceof Argument<?> nodeArg && nodeArg.getExecutor().hasAnyExecutors()) {
                                 shouldSkipHelp = true;
                                break;
                            }
                        }
                    }
                }

                // Only set help executor if there's no executor at the same position in any matching tree
                if (!shouldSkipHelp) {
                    arg.executes((sender, args) -> {
                        return this.sendHelpUsage(sender, args, arg, cmdArgs);
                    });
                }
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

//        System.out.println("TREE NODES: " + treeNodes.stream()
//                .map(arr -> Arrays.toString(Arrays.stream(arr)
//                        .map(t -> this.getUsageString((AbstractArgument<?, ?, ?, ?>) t))
//                        .toArray(String[]::new)))
//                .toList()
//        );
//        System.out.println("MATCHING TREES: " + matchingTrees.stream()
//                .map(arr -> Arrays.toString(Arrays.stream(arr)
//                        .map(t -> this.getUsageString((AbstractArgument<?, ?, ?, ?>) t))
//                        .toArray(String[]::new)))
//                .toList()
//        );

        // Build usage string - prefer the longest matching tree for better help
        final StringBuilder usageString = new StringBuilder(this.getName());
        if (!matchingTrees.isEmpty()) {
            // Find the longest tree that matches our used arguments
            final AbstractArgumentTree<?, Argument<?>, CommandSender>[] longestTree = matchingTrees.stream()
                    .max(Comparator.comparingInt(arr -> arr.length))
                    .orElse(matchingTrees.getFirst());

            // If there are multiple trees, check for divergence
            if (matchingTrees.size() > 1) {
                // Find divergence point among all matching trees
                int divergeIndex = usedArgs.size();
                for (int i = usedArgs.size(); i < longestTree.length; i++) {
                    final String first = this.getUsageString((AbstractArgument<?, ?, ?, ?>) longestTree[i]);
                    final int finalI = i;
                    final boolean allSame = matchingTrees.stream()
                            .filter(arr -> arr.length > finalI) // Only check trees that have this index
                            .allMatch(arr -> this.getUsageString((AbstractArgument<?, ?, ?, ?>) arr[finalI]).equals(first));

                    // If not all trees have the same argument at this position, this is divergence
                    if (!allSame || matchingTrees.stream().anyMatch(arr -> arr.length <= finalI)) {
                        divergeIndex = i;
                        break;
                    }
                }

                // Build common part up to divergence
                for (int i = 0; i < divergeIndex; i++) {
                    usageString.append(" ").append(this.getUsageString((AbstractArgument<?, ?, ?, ?>) longestTree[i]));
                }

                // If there's divergence at a specific point, show options only for that point
                if (divergeIndex < longestTree.length) {
                    int finalDivergeIndex = divergeIndex;
                    final List<String> options = matchingTrees.stream()
                            .filter(arr -> arr.length > finalDivergeIndex) // Only trees that have this index
                            .map(arr -> this.getUsageString((AbstractArgument<?, ?, ?, ?>) arr[finalDivergeIndex]))
                            .distinct()
                            .toList();

                    if (options.size() > 1) {
                        usageString.append(" (").append(String.join(")(", options)).append(")");
                    } else if (!options.isEmpty()) {
                        // Only one option at divergence, continue with longest tree
                        for (int i = divergeIndex; i < longestTree.length; i++) {
                            usageString.append(" ").append(this.getUsageString((AbstractArgument<?, ?, ?, ?>) longestTree[i]));
                        }
                    }
                    // Stop here - don't continue after divergence when showing multiple options
                }
            } else {
                // Single tree, show the full path
                for (AbstractArgumentTree<?, Argument<?>, CommandSender> argumentCommandSenderAbstractArgumentTree : longestTree) {
                    usageString.append(" ").append(this.getUsageString((AbstractArgument<?, ?, ?, ?>) argumentCommandSenderAbstractArgumentTree));
                }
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
        if (arg.isOptional())
            return "[" + arg.getNodeName() + "]";

        if (arg instanceof MultiLiteralArgument multi)
            return String.join("|", multi.getLiterals());

        return arg.getHelpString();
    }
}
