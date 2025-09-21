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

import java.util.*;

// FIXME add javadocs and explanations
public class UsageCommandTree extends AbstractCommandTree<UsageCommandTree, Argument<?>, CommandSender> implements BukkitExecutable<UsageCommandTree> {
    public static @NotNull String INCORRECT_USAGE_MSG = "<red>Incorrect command usage. Correct usage: <usage>";
    public static @Nullable ConfigSound INCORRECT_USAGE_SOUND;

    private final List<AbstractArgumentTree<?, Argument<?>, CommandSender>[]> treeNodes = new ArrayList<>();

    public UsageCommandTree(@NotNull String commandName) {
        super(commandName);

        if (!this.getExecutor().hasAnyExecutors())
            this.executes((sender, args) -> {
                // FIXME does not print anything in this scenario. It should print possible usages
                return this.sendHelpUsage(sender, args, null);
            });
    }

    @SafeVarargs
    public final UsageCommandTree thenNestedWithUsage(AbstractArgumentTree<?, Argument<?>, CommandSender>... trees) {
        if (trees.length > 0) {
            treeNodes.add(trees);
            AbstractArgumentTree<?, Argument<?>, CommandSender> combined = trees[trees.length - 1];
            for (int i = trees.length - 2; i >= 0; --i) {
                combined = trees[i].then(combined);
            }
            this.setHelpExecutor(trees);
            return this.then(combined);
        }
        return this;
    }

    @Override
    public UsageCommandTree then(AbstractArgumentTree<?, Argument<?>, CommandSender> tree) {
        this.setHelpExecutor(tree);
        return super.then(tree);
    }

    @SafeVarargs
    private void setHelpExecutor(AbstractArgumentTree<?, Argument<?>, CommandSender>... trees) {
        System.out.println("TREES = " + Arrays.toString(trees));
        for (final AbstractArgumentTree<?, Argument<?>, CommandSender> tree : trees) {
            final AbstractArgument<?, ?, ?, ?>[] cmdArgs = Arrays.stream(trees)
                    .filter(t -> t instanceof AbstractArgument)
                    .map(t -> (AbstractArgument<?, ?, ?, ?>) t)
                    .toArray(AbstractArgument<?, ?, ?, ?>[]::new);
            if (tree instanceof Argument<?> arg && !arg.getExecutor().hasAnyExecutors()) {
                arg.executes((sender, args) -> {
                    return this.sendHelpUsage(sender, args, arg, cmdArgs);
                });
            }
        }
    }

    private int sendHelpUsage(CommandSender sender, CommandArguments args, Argument<?> arg, AbstractArgument<?, ?, ?, ?>... cmdArgs) {
        System.out.println("CMD ARGS = " + Arrays.toString(cmdArgs));
        System.out.println("ARG = " + arg);

        for (AbstractArgumentTree<?, Argument<?>, CommandSender>[] treeSet : treeNodes) {
            List<String> usageParts = new ArrayList<>();
            boolean diverged = false;

            for (int i = 0; i < treeSet.length; i++) {
                if (diverged) break;

                // Find all unique argument names at this position across all trees
                Set<String> options = new LinkedHashSet<>();
                for (AbstractArgumentTree<?, Argument<?>, CommandSender>[] otherTree : treeNodes) {
                    if (otherTree.length > i) {
                        AbstractArgumentTree<?, ?, ?> t = otherTree[i];
                        if (!t.equals(arg)) {
                            System.out.println("SKIPPING OPTION = " + t);
                            continue; // Skip the argument that triggered this help message and any preceding arguments
                        }

                        if (t instanceof AbstractArgument<?, ?, ?, ?> argTree) {
                            options.add(this.getUsageString(argTree));
                            System.out.println("HELP STRING = " + argTree.getHelpString());
                            System.out.println("ARG TREE = " + argTree);
                            System.out.println("ADDED OPTION = " + this.getUsageString(argTree));
                        }
                    }
                }

                if (options.size() > 1) {
                    usageParts.add(String.join("|", options));
                    diverged = true;
                } else if (options.size() == 1) {
                    usageParts.add(options.iterator().next());
                }
            }

            String usageString = this.getName() + (usageParts.isEmpty() ? "" : " " + String.join(" ", usageParts));
            sender.sendMessage(ColorUtils.color(
                    INCORRECT_USAGE_MSG,
                    Placeholder.parsed("usage", usageString)
            ));
        }

        if (sender instanceof Player player && INCORRECT_USAGE_SOUND != null)
            INCORRECT_USAGE_SOUND.play(player);
        return 1;
    }

    @Override
    public UsageCommandTree instance() {
        return this;
    }

    private String getUsageString(AbstractArgument<?, ?, ?, ?> arg) {
        if (arg.isOptional())
            return "[" + arg.getNodeName() + "]";
        else return arg.getHelpString();
    }
}
