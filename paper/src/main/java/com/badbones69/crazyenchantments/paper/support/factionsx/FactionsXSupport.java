package com.badbones69.crazyenchantments.paper.support.factionsx;

import com.badbones69.crazyenchantments.paper.support.api.interfaces.factions.FactionsSupport;
import net.prosavage.factionsx.core.FPlayer;
import net.prosavage.factionsx.core.Faction;
import net.prosavage.factionsx.manager.PlayerManager;
import net.prosavage.factionsx.persist.data.FLocation;
import org.bukkit.Location;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class FactionsXSupport extends FactionsSupport<FPlayer, Faction, BlockState, Location> {

    @Override
    public String getPluginName() {
        return "FactionsX";
    }

    // faction unique methods
    @Override
    public boolean isWilderness(final FPlayer player) {
        if (!isPluginReady()) {
            return true;
        }

        return player.getFactionAt().isWilderness();
    }

    @Override
    public boolean isSafezone(final FPlayer player) {
        if (!isPluginReady()) {
            return false;
        }

        return player.getFactionAt().isSafezone();
    }

    @Override
    public boolean isWarzone(final FPlayer player) {
        if (!isPluginReady()) {
            return false;
        }

        return player.getFactionAt().isWarzone();
    }

    @Override
    public boolean isFactionMember(final Faction faction, final Player player) {
        if (!isPluginReady()) {
            return false;
        }

        return PlayerManager.INSTANCE.getFPlayer(player).getFaction().getId() == faction.getId();
    }

    // generic methods
    @Override
    public boolean isProtected(final Location location) {
        if (!isPluginReady()) {
            return false;
        }
        FLocation fLocation = new FLocation(location.getChunk().getX(), location.getChunk().getZ(), location.getChunk().getWorld().getName());

        return !fLocation.getFaction().isWilderness();
    }

    @Override
    public boolean canBreakBlock(final Player player, final BlockState blockState) {
        if (!isPluginReady()) {
            return true;
        }

        return PlayerManager.INSTANCE.getFPlayer(player).canBreakAt(blockState.getLocation());
    }

    @Override
    public boolean canPlaceBlock(final Player player, final BlockState blockState) {
        if (!isPluginReady()) {
            return true;
        }

        return PlayerManager.INSTANCE.getFPlayer(player).canBuildAt(blockState.getLocation());
    }

    @Override
    public boolean isFriendly(final Entity damager, final Entity target) {
        FPlayer fPlayer = PlayerManager.INSTANCE.getFPlayer((Player) damager);
        FPlayer oPlayer = PlayerManager.INSTANCE.getFPlayer((Player) target);

        if (fPlayer == null || oPlayer == null) return false;

        if (oPlayer.getFaction().isShielded()) return true;

        if (isWilderness(fPlayer) || isWilderness(oPlayer)) return false;

        // TODO Find a way for factions forks to work with each other.
        try {
            return fPlayer.getFaction() == oPlayer.getFaction() || fPlayer.getFaction().getRelationTo(oPlayer.getFaction()).getTagReplacement().equalsIgnoreCase("ALLY") || fPlayer.getFaction().getRelationTo(oPlayer.getFaction()).getTagReplacement().equalsIgnoreCase("TRUCE");
        } catch (NoSuchMethodError e) {
            return false;
        }
    }

    @Override
    public boolean isTerritory(final Player player, final Location location) {
        return isTerritory(player);
    }

    @Override
    public boolean isTerritory(final Player player) {
        if (!isPluginReady()) {
            return false;
        }
        FPlayer fPlayer = PlayerManager.INSTANCE.getFPlayer(player);

        // There are some CrazyEnchants that did not work as intended within ALLY territory so check to see if allied
        return !isWilderness(fPlayer) && (fPlayer.getFaction().getId() == fPlayer.getFactionAt().getId() || fPlayer.getFaction().getRelationTo(fPlayer.getFactionAt()).getTagReplacement().equalsIgnoreCase("ALLY"));
    }

    @Override
    public boolean isCombatEnabled(final Location location) {
        if (!isPluginReady()) {
            return true;
        }
        FLocation fLocation = new FLocation(location.getChunk().getX(), location.getChunk().getZ(), location.getChunk().getWorld().getName());

        return !fLocation.getFaction().isSafezone();
    }

    @Override
    public boolean isMember(final Player player) {
        if (!isPluginReady()) {
            return false;
        }

        final Faction faction = PlayerManager.INSTANCE.getFPlayer(player).getFactionAt();

        if (faction.isWilderness() || faction.isWarzone() || faction.isSafezone()) {
            return false;
        }

        return isFactionMember(faction, player);
    }

    @Override
    public boolean isOwner(final Player player) {
        if (!isPluginReady()) {
            return false;
        }

        final FPlayer fPlayer = PlayerManager.INSTANCE.getFPlayer(player);

        if (isWilderness(fPlayer) || isWarzone(fPlayer) || isSafezone(fPlayer)) {
            return false;
        }

        final String roleTag = fPlayer.getRole().getRoleTag();

        return roleTag.equalsIgnoreCase("Administrator") || roleTag.equalsIgnoreCase("Leader");
    }
}