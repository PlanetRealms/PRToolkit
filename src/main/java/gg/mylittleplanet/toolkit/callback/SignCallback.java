package gg.mylittleplanet.toolkit.callback;

import de.rapha149.signgui.SignGUI;
import de.rapha149.signgui.SignGUIAction;
import de.rapha149.signgui.exception.SignGUIVersionException;
import gg.mylittleplanet.commons.utils.ColorUtils;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SignCallback<T> extends AbstractCallback<SignCallback<T>, T> {

    private @NotNull List<@NotNull String> signLines = new ArrayList<>();
    private @NotNull Material signMaterial = Material.OAK_SIGN;
    private int readIndex = 0;

    /**
     * Constructs a new SignCallback instance.
     *
     * @param parser The parser used to parse the sign input into a desired type.
     * @param player Player to request input from
     */
    public SignCallback(@NotNull IParser<T> parser, @NotNull Player player) {
        super(parser, player);
    }

    @Override
    protected void initialize(@NotNull Player player) {
        final List<Component> lines = ColorUtils.color(this.signLines);
        try {
            System.out.println("Initializing sign");
            SignGUI.builder()
                    .setAdventureLines(lines.toArray())
                    .setType(this.signMaterial)
                    .setHandler((newPlayer, result) -> {
                        final String text = result.getLine(this.readIndex);

                        if (!this.onCancel.isEmpty() && (text.equalsIgnoreCase("cancel") || text.isEmpty())) {
                            this.onCancel.forEach(Runnable::run);
                            this.cancel(player);
                            return Collections.emptyList();
                        }

                        final @Nullable T parsedValue = this.parser.parse(text);
                        if (parsedValue == null) {
                            this.onFail.forEach(consumer -> consumer.accept(text));
                            return List.of(
                                    SignGUIAction.displayNewAdventureLines(lines.toArray())
                            );
                        }

                        if (!this.onCondition.isEmpty() && this.onCondition.stream().anyMatch(condition -> !condition.test(parsedValue))) {
                            return List.of(
                                    SignGUIAction.displayNewAdventureLines(lines.toArray())
                            );
                        }

                        this.onSuccess.forEach(consumer -> consumer.accept(parsedValue));
                        this.cancel(player);

                        // Just close the sign by not returning any actions
                        return Collections.emptyList();
                    })
                    .build()
                    .open(player);
        } catch (SignGUIVersionException e) {
            // This error is thrown if SignGUI does not support this server version (yet).
            e.printStackTrace();
        }
    }

    @Override
    protected @NotNull CallbackType getCallbackType() {
        return CallbackType.SIGN;
    }

    public @NotNull SignCallback<T> withSignLines(@NotNull List<@NotNull String> lines) {
        this.signLines = lines;
        return this;
    }

    public @NotNull SignCallback<T> withSignMaterial(@NotNull Material material) {
        this.signMaterial = material;
        return this;
    }

    public @NotNull SignCallback<T> withReadIndex(int readIndex) {
        this.readIndex = readIndex;
        return this;
    }
}
