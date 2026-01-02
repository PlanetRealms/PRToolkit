package gg.mylittleplanet.toolkit.command.arg;

import dev.jorel.commandapi.arguments.ArgumentSuggestions;
import dev.jorel.commandapi.arguments.CustomArgument;
import dev.jorel.commandapi.arguments.StringArgument;

public class RealTimeArgument extends CustomArgument<Long, String> {

    public RealTimeArgument(String nodeName) {
        super(new StringArgument(nodeName), (info) -> {
            String current = info.input();
            if (current.equals("-1")) return -1L;

            StringBuilder currentNumber = new StringBuilder();

            int totalSeconds = 0;
            for (int i = 0; i < current.length(); i++) {
                char c = current.charAt(i);

                if (Character.isDigit(c)) {
                    currentNumber.append(c);
                } else {
                    try {
                        int parsedNumber = Integer.parseInt(currentNumber.toString());
                        switch (c) {
                            case 's' -> totalSeconds += parsedNumber;
                            case 'm' -> totalSeconds += parsedNumber * 60;
                            case 'h' -> totalSeconds += parsedNumber * 60 * 60;
                            case 'd' -> totalSeconds += parsedNumber * 60 * 60 * 24;
                        }
                        currentNumber.setLength(0);
                    } catch (NumberFormatException ex) {
                        currentNumber.setLength(0);
                    }
                }
            }

            return totalSeconds * 1000L;
        });

        this.replaceSuggestions(ArgumentSuggestions.strings(info -> {
            String current = info.currentArg();
            if (current.isEmpty()) return new String[]{"s", "m", "h", "d"};
            for (char c : current.toCharArray()) {
                if (!Character.isDigit(c)) return new String[0];
            }
            return new String[]{
                    current + "s",
                    current + "m",
                    current + "h",
                    current + "d"
            };
        }));
    }
}