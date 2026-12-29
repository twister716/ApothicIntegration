package io.github.twister716.apothicintegration;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
//? if <26.1 {
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.crafting.Ingredient;
import java.util.stream.Stream;
//?} else {
/*import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.enchantment.Repairable;
*///?}

public final class RepairMaterials {
    private RepairMaterials() {
    }

    public static Map<Item, Item> find(Predicate<ItemStack> gearFilter) {
        List<ItemStack> allItems = BuiltInRegistries.ITEM.stream()
                .map(ItemStack::new)
                .filter(stack -> !stack.isEmpty())
                .toList();

        Map<Item, Item> result = new LinkedHashMap<>();
        for (ItemStack gear : allItems) {
            if (!gear.isDamageableItem() || !gearFilter.test(gear)) {
                continue;
            }
            try {
                findFor(gear, allItems).ifPresent(material -> result.put(gear.getItem(), material));
            } catch (Exception e) {
                ApothicIntegration.LOGGER.debug("Could not check {}", BuiltInRegistries.ITEM.getKey(gear.getItem()), e);
            }
        }
        return result;
    }

    private static Optional<Item> findFor(ItemStack gear, List<ItemStack> allItems) {
        return pickOne(gear.getItem(), materialsFor(gear, allItems));
    }

    //? if <26.1 {
    private static List<Item> materialsFor(ItemStack gear, List<ItemStack> allItems) {
        List<Item> materials = usableInAnvil(gear, Stream.of(declaredIngredient(gear.getItem()).getItems()));
        return materials.isEmpty() ? usableInAnvil(gear, allItems.stream()) : materials;
    }

    private static Ingredient declaredIngredient(Item gear) {
        if (gear instanceof TieredItem tiered) {
            return tiered.getTier().getRepairIngredient();
        }
        if (gear instanceof ArmorItem armor) {
            return armor.getMaterial().value().repairIngredient().get();
        }
        return Ingredient.EMPTY;
    }

    private static List<Item> usableInAnvil(ItemStack gear, Stream<ItemStack> candidates) {
        return candidates
                .filter(stack -> !stack.is(Items.BARRIER) && !stack.is(gear.getItem()))
                .filter(stack -> gear.getItem().isValidRepairItem(gear, stack))
                .map(ItemStack::getItem)
                .toList();
    }
    //?} else {
    /*private static List<Item> materialsFor(ItemStack gear, List<ItemStack> allItems) {
        Repairable repairable = gear.get(DataComponents.REPAIRABLE);
        if (repairable == null) {
            return List.of();
        }
        return repairable.items().stream()
                .map(Holder::value)
                .filter(item -> item != gear.getItem())
                .toList();
    }
    *///?}

    private static Optional<Item> pickOne(Item gear, List<Item> materials) {
        return firstFrom(namespace(gear), materials)
                .or(() -> firstFrom(ResourceLocation.DEFAULT_NAMESPACE, materials))
                .or(() -> materials.stream().findFirst());
    }

    private static Optional<Item> firstFrom(String namespace, List<Item> materials) {
        return materials.stream().filter(item -> namespace(item).equals(namespace)).findFirst();
    }

    private static String namespace(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).getNamespace();
    }
}
