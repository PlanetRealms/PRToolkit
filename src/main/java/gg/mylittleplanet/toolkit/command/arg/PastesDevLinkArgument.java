package gg.mylittleplanet.toolkit.command.arg;

import dev.jorel.commandapi.arguments.CustomArgument;
import dev.jorel.commandapi.arguments.TextArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.commons.utils.PastesDevUtil;
import org.jetbrains.annotations.NotNull;

import java.util.regex.Pattern;

/**
 * Custom argument that accepts a pastes.dev URL and resolves it to a list of UUIDs.
 * Expects the paste content to be one UUID per line, as uploaded by AdminPlanetTagBlockCmdExecutor.
 */
public class PastesDevLinkArgument extends CustomArgument<String, String> {
    private static final Pattern PASTES_DEV_URL = Pattern.compile(
            "^https://pastes\\.dev/[a-zA-Z0-9]+$"
    );

    public PastesDevLinkArgument(@NotNull String nodeName) {
        super(new TextArgument(nodeName), info -> {
            final String input = info.currentInput().trim();

            if (!PASTES_DEV_URL.matcher(input).matches())
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        "<red>Invalid Pastes Dev URL: " + input + "</red>"
                ));

            try {
                return PastesDevUtil.fetchAsync(input).get();
            } catch (Exception ex) {
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        "<red>Failed to fetch Pastes Dev URL: " + input + "</red>"
                ));
            }
        });
    }
}