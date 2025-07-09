package gg.mylittleplanet.toolkit.utils;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import gg.mylittleplanet.toolkit.skin.Skin;
import lombok.experimental.UtilityClass;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * Utility class for handling player profile properties related to skins.
 */
@UtilityClass
public class SkinUtils {

    /**
     * Retrieves the skin properties from the player's profile.
     *
     * @param player the player whose profile properties are to be retrieved
     * @return the Skin object containing the texture and signature, or null if not found
     */
    public static @NotNull Skin getSkin(@NotNull OfflinePlayer player) {
        final PlayerProfile profile = player.getPlayerProfile();

        return profile.getProperties().stream()
                .filter(property -> property.getName().equals("textures"))
                .findFirst()
                .map(property -> new Skin(property.getValue(), property.getSignature()))
                .orElseThrow(() -> new IllegalStateException("Player does not have a skin"));
    }

    /**
     * Resets the player's skin to his default skin.
     *
     * @param player the player whose skin is to be reset
     */
    public static void resetSkin(@NotNull Player player) {
        final Skin skin = getSkin(player);

        PlayerProfile profile = player.getPlayerProfile();
        profile.setProperty(new ProfileProperty("textures", skin.texture(), skin.signature()));
        player.setPlayerProfile(profile);
    }

    /**
     * Sets the skin properties in the player's profile based on the provided Skin object.
     *
     * @param player the player whose profile properties are to be set
     * @param skin the Skin object containing the texture and signature to be set
     */
    public static void setSkin(@NotNull Player player, @NotNull Skin skin) {
        final PlayerProfile profile = player.getPlayerProfile();

        profile.setProperty(new ProfileProperty("textures", skin.texture(), skin.signature()));

        player.setPlayerProfile(profile);
    }
}