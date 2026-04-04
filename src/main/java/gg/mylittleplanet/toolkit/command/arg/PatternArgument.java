package gg.mylittleplanet.toolkit.command.arg;

import dev.jorel.commandapi.arguments.ArgumentSuggestions;
import dev.jorel.commandapi.arguments.CustomArgument;
import dev.jorel.commandapi.arguments.TextArgument;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.regex.Pattern;

/**
 * A custom command argument that parses a regex pattern from the input string.
 */
@Getter
public class PatternArgument extends CustomArgument<Pattern, String> {

    public PatternArgument(@NotNull String nodeName, int flags) {
        super(new TextArgument(nodeName), info -> Pattern.compile(info.currentInput(), flags));
        this.replaceSuggestions(ArgumentSuggestions.empty());
    }

    public PatternArgument(@NotNull String nodeName) {
        this(nodeName, Pattern.CASE_INSENSITIVE);
    }
}
