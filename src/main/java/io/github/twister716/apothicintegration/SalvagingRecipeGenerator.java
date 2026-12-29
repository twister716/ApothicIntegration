package io.github.twister716.apothicintegration;

import dev.shadowsoffire.apotheosis.Apoth.RecipeTypes;
import dev.shadowsoffire.apotheosis.affix.salvaging.SalvagingRecipe;
import dev.shadowsoffire.apotheosis.affix.salvaging.SalvagingRecipe.OutputData;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SmithingRecipe;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SalvagingRecipeGenerator {
    public static final TagKey<Item> NOT_SALVAGEABLE = TagKey.create(Registries.ITEM, ApothicIntegration.id("not_salvageable"));

    private static final int TOOL_MAX = 1;
    private static final int ARMOR_MAX = 3;

    private SalvagingRecipeGenerator() {
    }

    public static void addTo(RecipeManager recipes, HolderLookup.Provider registries) {
        List<RecipeHolder<SalvagingRecipe>> existing = recipes.getAllRecipesFor(RecipeTypes.SALVAGING);
        Map<Item, Item> materials = RepairMaterials.find(gear -> !isVanilla(gear)
                && !gear.is(NOT_SALVAGEABLE)
                && existing.stream().noneMatch(recipe -> recipe.value().getInput().test(gear)));
        materials.values().removeIf(material -> new ItemStack(material).is(NOT_SALVAGEABLE));

        Map<Item, Integer> craftingCosts = findCraftingCosts(recipes, registries, materials);
        Map<Group, List<Item>> groups = new LinkedHashMap<>();
        materials.forEach((gear, material) -> {
            int max = Math.min(gear instanceof ArmorItem ? ARMOR_MAX : TOOL_MAX, craftingCosts.getOrDefault(gear, Integer.MAX_VALUE));
            groups.computeIfAbsent(new Group(key(gear).getNamespace(), material, max), group -> new ArrayList<>()).add(gear);
        });

        List<RecipeHolder<?>> all = new ArrayList<>(recipes.getRecipes());
        groups.forEach((group, gear) -> all.add(group.toRecipe(gear)));
        recipes.replaceRecipes(all);
        ApothicIntegration.LOGGER.debug("Added {} salvaging recipes for {} items", groups.size(), materials.size());
    }

    private static Map<Item, Integer> findCraftingCosts(RecipeManager recipes, HolderLookup.Provider registries, Map<Item, Item> materials) {
        Map<Item, Integer> costs = new HashMap<>();
        for (RecipeHolder<?> holder : recipes.getRecipes()) {
            try {
                ItemStack result = holder.value().getResultItem(registries);
                Item material = materials.get(result.getItem());
                if (material == null) {
                    continue;
                }
                int used = countUses(holder.value(), new ItemStack(material));
                if (used > 0) {
                    costs.merge(result.getItem(), Math.max(1, used / result.getCount()), Math::min);
                }
            } catch (Exception e) {
                ApothicIntegration.LOGGER.debug("Could not read recipe {}", holder.id(), e);
            }
        }
        return costs;
    }

    private static int countUses(Recipe<?> recipe, ItemStack material) {
        if (recipe instanceof SmithingRecipe smithing) {
            return smithing.isAdditionIngredient(material) ? 1 : 0;
        }
        return (int) recipe.getIngredients().stream().filter(ingredient -> ingredient.test(material)).count();
    }

    private static boolean isVanilla(ItemStack stack) {
        return key(stack.getItem()).getNamespace().equals(ResourceLocation.DEFAULT_NAMESPACE);
    }

    private static ResourceLocation key(Item item) {
        return BuiltInRegistries.ITEM.getKey(item);
    }

    private record Group(String gearMod, Item material, int max) {
        RecipeHolder<SalvagingRecipe> toRecipe(List<Item> gear) {
            ResourceLocation id = ApothicIntegration.id("salvaging/" + gearMod + "/" + key(material).toString().replace(':', '/') + "_" + max);
            int min = max > 1 ? 1 : 0;
            ApothicIntegration.LOGGER.debug("{}: {} -> {}-{} {}", id, gear, min, max, material);
            Ingredient input = Ingredient.of(gear.toArray(Item[]::new));
            return new RecipeHolder<>(id, new SalvagingRecipe(input, List.of(new OutputData(material, min, max))));
        }
    }
}
