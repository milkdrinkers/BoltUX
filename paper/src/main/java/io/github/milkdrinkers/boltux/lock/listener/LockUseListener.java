package io.github.milkdrinkers.boltux.lock.listener;

import com.destroystokyo.paper.MaterialTags;
import io.github.milkdrinkers.boltux.BoltUX;
import io.github.milkdrinkers.boltux.api.BoltUXAPI;
import io.github.milkdrinkers.boltux.config.Settings;
import io.github.milkdrinkers.boltux.data.Permissions;
import io.github.milkdrinkers.boltux.hook.Hook;
import io.github.milkdrinkers.boltux.packets.GlowingBlock;
import io.github.milkdrinkers.boltux.packets.GlowingEntity;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.type.Door;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.popcraft.bolt.BoltPlugin;
import org.popcraft.bolt.protection.Protection;
import org.popcraft.bolt.util.BoltPlayer;

import java.util.UUID;

/**
 * Handles using lock item.
 */
public final class LockUseListener implements Listener {
    private final BoltPlugin boltPlugin;

    public LockUseListener() {
        boltPlugin = BoltUX.getBoltPlugin();
    }

    /**
     * Handle locking blocks.
     *
     * @param e event
     */
    @SuppressWarnings("unused")
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onLockUseOnBlock(PlayerInteractEvent e) {
        if (!Settings.isLockItemEnabled()) {
            return;
        }

        final Player player = e.getPlayer();
        if (!Settings.getLockItemEnabledWorlds().contains(player.getWorld())) {
            return;
        }

        if (!e.getAction().equals(org.bukkit.event.block.Action.RIGHT_CLICK_BLOCK)) {
            return;
        }

        if (e.getHand() == null) {
            return;
        }

        if (e.getHand().equals(EquipmentSlot.OFF_HAND)) {
            return;
        }

        if (!BoltUXAPI.getInstance().isLockItem(player.getInventory().getItemInMainHand())) {
            return;
        }

        final Block block = e.getClickedBlock();
        if (block == null) {
            return;
        }

        final ItemStack lockItem = player.getInventory().getItemInMainHand();
        if (!player.isSneaking()) {
            return;
        }

        if (boltPlugin.isProtected(block)) {
            return;
        }

        if (!boltPlugin.isProtectable(block)) {
            return;
        }

        if (!player.hasPermission(Permissions.LOCK_PERMISSION)) {
            player.sendMessage(Component.translatable("boltux.lock.permission"));
            return;
        }

        // Towny Compatibility
        if (Hook.Towny.isLoaded()) {
            if (!Hook.getTownyHook().canCreateProtection(true, player, block.getLocation())) {
                player.sendMessage(Component.translatable("boltux.lock.permission-location"));
                return;
            }
        }

        // QuickShop Compatibility
        if (Hook.QuickShop.isLoaded()) {
            if (Hook.getQuickShopHook().isQuickShop(block.getLocation()) && Settings.isQuickShopLockingDisabled()) {
                player.sendMessage(Component.translatable("boltux.lock.permission-shop"));
                return;
            }
        }

        // Player is using lock item on a valid block
        if (Hook.PacketEvents.isLoaded()) {
            final GlowingBlock glowingBlock = new GlowingBlock(block, player);
            glowingBlock.glow(NamedTextColor.GREEN);
        }

        if (Settings.isLockingSoundEnabled()) {
            player.playSound(Settings.getLockingSound());
        }
        lockItem.setAmount(lockItem.getAmount() - 1);

        Block protectionBlock = block;
        if (Tag.DOORS.isTagged(block.getType())) {
            Door door = (Door) block.getBlockData();
            if (door.getHalf().equals(Bisected.Half.TOP)) {
                protectionBlock = block.getRelative(BlockFace.DOWN);
            }
        }

        // Create new protection
        final BoltPlayer boltPlayer = boltPlugin.player(player.getUniqueId());
        final UUID protectionUUID = boltPlayer.isLockNil() ? org.popcraft.bolt.util.Profiles.NIL_UUID : player.getUniqueId();
        final Protection protection = boltPlugin.createProtection(protectionBlock, protectionUUID, "private");
        boltPlugin.saveProtection(protection);
        boltPlayer.setLockNil(false);

        player.sendMessage(Component.translatable("boltux.lock.success"));
        e.setCancelled(true);
    }

    /**
     * Handle locking entities (with the exception of armor stands).
     *
     * @param e event
     */
    @SuppressWarnings("unused")
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onLockUseOnEntity(PlayerInteractEntityEvent e) {
        if (e.isCancelled()) {
            return;
        }

        if (!Settings.isLockItemEnabled()) {
            return;
        }

        final Player player = e.getPlayer();
        if (!Settings.getLockItemEnabledWorlds().contains(player.getWorld())) {
            return;
        }

        final Entity entity = e.getRightClicked();
        if (e.getHand().equals(EquipmentSlot.OFF_HAND)) {
            return;
        }

        if (!BoltUXAPI.getInstance().isLockItem(player.getInventory().getItemInMainHand())) {
            return;
        }

        final ItemStack lockItem = player.getInventory().getItemInMainHand();
        if (!player.isSneaking()) {
            return;
        }

        if (boltPlugin.isProtected(entity)) {
            return;
        }

        if (!boltPlugin.isProtectable(entity)) {
            return;
        }

        if (!player.hasPermission(Permissions.LOCK_PERMISSION)) {
            player.sendMessage(Component.translatable("boltux.lock.permission"));
            return;
        }

        // Towny Compatibility
        if (Hook.Towny.isLoaded()) {
            if (!Hook.getTownyHook().canCreateProtection(true, player, entity.getLocation())) {
                player.sendMessage(Component.translatable("boltux.lock.permission-location"));
                return;
            }
        }

        // QuickShop Compatibility
        if (Hook.QuickShop.isLoaded()) {
            if (Hook.getQuickShopHook().isQuickShop(entity.getLocation()) && Settings.isQuickShopLockingDisabled()) {
                player.sendMessage(Component.translatable("boltux.lock.permission-shop"));
                return;
            }
        }

        if (Hook.PacketEvents.isLoaded()) {
            new GlowingEntity(entity, player, NamedTextColor.GREEN);
        }

        if (Settings.isLockingSoundEnabled()) {
            player.playSound(Settings.getLockingSound());
        }
        lockItem.setAmount(lockItem.getAmount() - 1);

        // Create new protection
        final BoltPlayer boltPlayer = boltPlugin.player(player.getUniqueId());
        final UUID protectionUUID = boltPlayer.isLockNil() ? org.popcraft.bolt.util.Profiles.NIL_UUID : player.getUniqueId();
        final Protection protection = boltPlugin.createProtection(entity, protectionUUID, "private");
        boltPlugin.saveProtection(protection);
        boltPlayer.setLockNil(false);

        player.sendMessage(Component.translatable("boltux.lock.success"));
        e.setCancelled(true);
    }

    /**
     * Handle locking armor stand entities.
     *
     * @param e event
     */
    @SuppressWarnings("unused")
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onLockUseOnEntity(PlayerInteractAtEntityEvent e) {
        if (e.isCancelled()) {
            return;
        }

        if (!Settings.isLockItemEnabled()) {
            return;
        }

        final Player player = e.getPlayer();
        if (!Settings.getLockItemEnabledWorlds().contains(player.getWorld())) {
            return;
        }

        final Entity entity = e.getRightClicked();
        if (entity.getType() != EntityType.ARMOR_STAND) {
            return;
        }

        if (e.getHand().equals(EquipmentSlot.OFF_HAND)) {
            return;
        }

        if (!BoltUXAPI.getInstance().isLockItem(player.getInventory().getItemInMainHand())) {
            return;
        }

        final ItemStack lockItem = player.getInventory().getItemInMainHand();
        if (!player.isSneaking()) {
            return;
        }

        if (boltPlugin.isProtected(entity)) {
            return;
        }

        if (!boltPlugin.isProtectable(entity)) {
            return;
        }

        if (!player.hasPermission(Permissions.LOCK_PERMISSION)) {
            player.sendMessage(Component.translatable("boltux.lock.permission"));
            return;
        }

        // Towny Compatibility
        if (Hook.Towny.isLoaded()) {
            if (!Hook.getTownyHook().canCreateProtection(true, player, entity.getLocation())) {
                player.sendMessage(Component.translatable("boltux.lock.permission-location"));
                return;
            }
        }

        // QuickShop Compatibility
        if (Hook.QuickShop.isLoaded()) {
            if (Hook.getQuickShopHook().isQuickShop(entity.getLocation()) && Settings.isQuickShopLockingDisabled()) {
                player.sendMessage(Component.translatable("boltux.lock.permission-shop"));
                return;
            }
        }

        if (Hook.PacketEvents.isLoaded()) {
            new GlowingEntity(entity, player, NamedTextColor.GREEN);
        }

        if (Settings.isLockingSoundEnabled()) {
            player.playSound(Settings.getLockingSound());
        }
        lockItem.setAmount(lockItem.getAmount() - 1);

        // Create new protection
        final BoltPlayer boltPlayer = boltPlugin.player(player.getUniqueId());
        final UUID protectionUUID = boltPlayer.isLockNil() ? org.popcraft.bolt.util.Profiles.NIL_UUID : player.getUniqueId();
        final Protection protection = boltPlugin.createProtection(entity, protectionUUID, "private");
        boltPlugin.saveProtection(protection);
        boltPlayer.setLockNil(false);

        player.sendMessage(Component.translatable("boltux.lock.success"));
        e.setCancelled(true);
    }
}