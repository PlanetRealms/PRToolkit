package gg.mylittleplanet.toolkit.command.arg;

import dev.jorel.commandapi.arguments.ArgumentSuggestions;
import dev.jorel.commandapi.arguments.CustomArgument;
import dev.jorel.commandapi.arguments.StringArgument;
import org.jetbrains.annotations.NotNull;

import java.text.NumberFormat;
import java.text.ParseException;

public class FormattedLongArgument extends CustomArgument<Long, String> {
    private static final NumberFormat NUMBER_FORMAT = NumberFormat.getCompactNumberInstance();

    public FormattedLongArgument(@NotNull String nodeName) {
        super(new StringArgument(nodeName), info -> {
            try {
                return NUMBER_FORMAT.parse(info.input().toUpperCase()).longValue();
            } catch (ParseException exception) {
                throw CustomArgumentException.fromString("Invalid value! Please enter a valid number: " + info.input());
            }
        });

        this.replaceSuggestions(ArgumentSuggestions.empty());
    }
}
