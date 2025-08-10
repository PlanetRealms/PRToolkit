package gg.mylittleplanet.toolkit.command.arg;

import dev.jorel.commandapi.arguments.ArgumentSuggestions;
import dev.jorel.commandapi.arguments.CustomArgument;
import dev.jorel.commandapi.arguments.StringArgument;
import org.jetbrains.annotations.NotNull;

public class FormattedLongArgument extends CustomArgument<Long, String> {

    public FormattedLongArgument(@NotNull String nodeName) {
        super(new StringArgument(nodeName), info -> {
            final String value = info.input();

            // try parsing it as a long first
            try {
                return Long.parseLong(value);
            } catch (Exception exception) {
                try {
                    long multiplier = 1L;
                    String lowerCaseValue = value.toLowerCase();

                    if (lowerCaseValue.endsWith("k")) multiplier = 1000L;
                    if (lowerCaseValue.endsWith("m")) multiplier = 1000000L;
                    if (lowerCaseValue.endsWith("b")) multiplier = 1000000000L;
                    if (lowerCaseValue.endsWith("t")) multiplier = 1000000000000L;
                    if (lowerCaseValue.endsWith("q")) multiplier = 1000000000000000L;

                    return (long)(Double.parseDouble(value.substring(0, value.length() - 1)) * multiplier);
                }catch (Exception e) {
                    throw CustomArgumentException.fromString("Invalid value! Please enter a valid number: " + info.input());
                }
            }
        });

        this.replaceSuggestions(ArgumentSuggestions.empty());
    }
}
