package com.planetrealms.toolkit.utils;

import org.bukkit.permissions.Permissible;
import org.bukkit.permissions.PermissionAttachmentInfo;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PermissionUtilsTest {

    @Test
    void getMaxAmountPicksHighestRegardlessOfOrder() {
        final Permissible player = PermissionUtilsTest.permissibleWith(
                Map.entry("pr.player.homes.3", true),
                Map.entry("pr.player.homes.10", true),
                Map.entry("pr.player.homes.5", true)
        );

        assertEquals(10, PermissionUtils.getMaxAmount(player, "pr.player.homes", 0));
    }

    @Test
    void getMinAmountPicksLowestRegardlessOfOrder() {
        final Permissible player = PermissionUtilsTest.permissibleWith(
                Map.entry("pr.command.repair.cooldown.60000", true),
                Map.entry("pr.command.repair.cooldown.10000", true),
                Map.entry("pr.command.repair.cooldown.30000", true)
        );

        assertEquals(10000, PermissionUtils.getMinAmount(player, "pr.command.repair.cooldown", 0));
    }

    @Test
    void getMinAmountSupportsZeroCooldown() {
        final Permissible player = PermissionUtilsTest.permissibleWith(
                Map.entry("pr.command.repair.cooldown.60000", true),
                Map.entry("pr.command.repair.cooldown.0", true)
        );

        assertEquals(0, PermissionUtils.getMinAmount(player, "pr.command.repair.cooldown", 5000));
    }

    @Test
    void ignoresNegatedPermissions() {
        final Permissible player = PermissionUtilsTest.permissibleWith(
                Map.entry("pr.player.homes.5", true),
                Map.entry("pr.player.homes.20", false),
                Map.entry("pr.command.feed.cooldown.30000", true),
                Map.entry("pr.command.feed.cooldown.5000", false)
        );

        assertEquals(5, PermissionUtils.getMaxAmount(player, "pr.player.homes", 0));
        assertEquals(30000, PermissionUtils.getMinAmount(player, "pr.command.feed.cooldown", 0));
    }

    @Test
    void skipsNonNumericPlaceholdersWithoutInjectingDefaultVal() {
        final Permissible player = PermissionUtilsTest.permissibleWith(
                Map.entry("pr.player.homes.N", true),
                Map.entry("pr.player.homes.*", true),
                Map.entry("pr.player.homes", true),
                Map.entry("pr.player.homes.3", true),
                Map.entry("pr.command.repair.cooldown.N", true),
                Map.entry("pr.command.repair.cooldown.30000", true)
        );

        assertEquals(3, PermissionUtils.getMaxAmount(player, "pr.player.homes", 10));
        assertEquals(30000, PermissionUtils.getMinAmount(player, "pr.command.repair.cooldown", 0));
    }

    @Test
    void enforcesDotBoundaryAndIgnoresNestedSubNodes() {
        final Permissible player = PermissionUtilsTest.permissibleWith(
                Map.entry("pr.player.homes2.99", true),
                Map.entry("pr.player.homes.extra.99", true),
                Map.entry("pr.player.homes.4", true)
        );

        assertEquals(4, PermissionUtils.getMaxAmount(player, "pr.player.homes", 0));
        assertEquals(4, PermissionUtils.getMinAmount(player, "pr.player.homes", 0));
    }

    @Test
    void handlesTrailingDotAndCaseInsensitivity() {
        final Permissible player = PermissionUtilsTest.permissibleWith(
                Map.entry("PR.Player.Homes.7", true),
                Map.entry("pr.player.homes.2", true)
        );

        assertEquals(7, PermissionUtils.getMaxAmount(player, "pr.player.homes.", 0));
        assertEquals(2, PermissionUtils.getMinAmount(player, "PR.PLAYER.HOMES.", 0));
    }

    @Test
    void returnsDefaultWhenNoValidNumericPermissionMatches() {
        final Permissible player = PermissionUtilsTest.permissibleWith(
                Map.entry("pr.player.homes.N", true),
                Map.entry("pr.player.homes.10", false),
                Map.entry("pr.player.homes2.5", true)
        );

        assertEquals(1, PermissionUtils.getMaxAmount(player, "pr.player.homes", 1));
        assertEquals(5000, PermissionUtils.getMinAmount(player, "pr.chat.cooldown", 5000));
    }

    @SafeVarargs
    private static Permissible permissibleWith(Map.Entry<String, Boolean>... entries) {
        final Set<PermissionAttachmentInfo> effective = new LinkedHashSet<>();
        final Permissible[] holder = new Permissible[1];
        final Permissible proxy = (Permissible) Proxy.newProxyInstance(
                Permissible.class.getClassLoader(),
                new Class<?>[]{Permissible.class},
                (p, method, args) -> {
                    if ("getEffectivePermissions".equals(method.getName()))
                        return effective;
                    throw new UnsupportedOperationException(method.getName());
                }
        );
        holder[0] = proxy;

        for (final Map.Entry<String, Boolean> entry : entries) {
            effective.add(new PermissionAttachmentInfo(holder[0], entry.getKey(), null, entry.getValue()));
        }
        return proxy;
    }
}
