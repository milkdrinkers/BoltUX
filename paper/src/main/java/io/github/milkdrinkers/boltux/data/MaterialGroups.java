package io.github.milkdrinkers.boltux.data;

import org.bukkit.Material;
import org.bukkit.Tag;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class MaterialGroups {
    public static Set<Material> containerBlocks = new HashSet<>();
    public static Set<Material> interactableBlocks = new HashSet<>();
    public static Set<Material> otherBlocks = new HashSet<>();

    static {
        containerBlocks = Stream.of(
            Set.of(
                Material.BLAST_FURNACE,
                Material.BARREL,
                Material.BEACON,
                Material.BREWING_STAND,
                Material.CHEST,
                Material.CRAFTER,
                Material.CHIPPED_ANVIL,
                Material.DAMAGED_ANVIL,
                Material.DISPENSER,
                Material.DROPPER,
                // Enchanting table can't be locked with Bolt as of now
                //Material.ENCHANTING_TABLE,
                Material.ENDER_CHEST,
                Material.FURNACE,
                Material.SMOKER,
                Material.HOPPER,
                Material.TRAPPED_CHEST,
                Material.VAULT,
                Material.TRIAL_SPAWNER,
                Material.RESPAWN_ANCHOR
            ),
            Tag.ANVIL.getValues(),
            Tag.CAMPFIRES.getValues(),
            Tag.SHULKER_BOXES.getValues(),
            Tag.COPPER_CHESTS.getValues()
        ).flatMap(Set::stream).collect(Collectors.toUnmodifiableSet());

        interactableBlocks = Stream.of(
            Tag.DOORS.getValues(),
            Tag.BEDS.getValues(),
            Tag.PRESSURE_PLATES.getValues(),
            Tag.FENCE_GATES.getValues(),
            Tag.TRAPDOORS.getValues(),
            Tag.ALL_SIGNS.getValues(),
            Tag.FLOWER_POTS.getValues(),
            Tag.CAULDRONS.getValues(),
            Set.of(
                Material.CHISELED_BOOKSHELF,
                Material.COMPOSTER,
                Material.DECORATED_POT,
                Material.JUKEBOX,
                Material.LEVER,
                Material.REPEATER,
                Material.COMPARATOR,
                Material.DAYLIGHT_DETECTOR,
                Material.BELL,
                Material.DRAGON_EGG,
                Material.FLOWER_POT,
                Material.LECTERN,
                Material.NOTE_BLOCK
            )
        ).flatMap(Set::stream).collect(Collectors.toUnmodifiableSet());

        otherBlocks = Set.copyOf(Tag.BANNERS.getValues());
    }
}
