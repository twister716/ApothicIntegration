package io.github.twister716.apothicintegration;

import dev.shadowsoffire.apotheosis.Apoth.RecipeTypes;
import dev.shadowsoffire.apotheosis.affix.salvaging.SalvagingRecipe;
import dev.shadowsoffire.apotheosis.affix.salvaging.SalvagingRecipe.OutputData;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingTrimRecipe;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
//? if <26.1 {
import net.minecraft.world.item.ArmorItem;
//?} else {
/*import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.item.equipment.Equippable;
*///?}

public final class SalvagingRecipeGenerator {
    public static final TagKey<Item> NOT_SALVAGEABLE = TagKey.create(Registries.ITEM, ApothicIntegration.id("not_salvageable"));

    private static final int TOOL_MAX = 1;
    private static final int ARMOR_MAX = 3;

    private SalvagingRecipeGenerator() {
    }

    public static void addTo(RecipeManager recipes, HolderLookup.Provider registries) {
        Collection<RecipeHolder<SalvagingRecipe>> existing = salvagingRecipes(recipes);
        Map<Item, Item> materials = RepairMaterials.find(gear -> !isVanilla(gear)
                && !gear.is(NOT_SALVAGEABLE)
                && existing.stream().noneMatch(recipe -> recipe.value().getInput().test(gear)));
        materials.values().removeIf(material -> new ItemStack(material).is(NOT_SALVAGEABLE));

        Map<Item, Integer> craftingCosts = findCraftingCosts(recipes, registries, materials);
        Map<Group, List<Item>> groups = new LinkedHashMap<>();
        materials.forEach((gear, material) -> {
            int max = Math.min(isArmor(gear) ? ARMOR_MAX : TOOL_MAX, craftingCosts.getOrDefault(gear, Integer.MAX_VALUE));
            groups.computeIfAbsent(new Group(key(gear).getNamespace(), material, max), group -> new ArrayList<>()).add(gear);
        });

        List<RecipeHolder<?>> all = new ArrayList<>(recipes.getRecipes());
        groups.forEach((group, gear) -> all.add(group.toRecipe(gear)));
        replaceRecipes(recipes, all);
        ApothicIntegration.LOGGER.debug("Added {} salvaging recipes for {} items", groups.size(), materials.size());
    }

    private static Map<Item, Integer> findCraftingCosts(RecipeManager recipes, HolderLookup.Provider registries, Map<Item, Item> materials) {
        Map<Item, Integer> costs = new HashMap<>();
        for (RecipeHolder<?> holder : recipes.getRecipes()) {
            if (holder.value() instanceof SmithingTrimRecipe) {
                continue;
            }
            try {
                ItemStack result = resultOf(holder.value(), registries);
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
            return isAddition(smithing, material) ? 1 : 0;
        }
        return (int) ingredientsOf(recipe).stream().filter(ingredient -> ingredient.test(material)).count();
    }

    private static boolean isVanilla(ItemStack stack) {
        return key(stack.getItem()).getNamespace().equals(ResourceLocation.DEFAULT_NAMESPACE);
    }

    private static ResourceLocation key(Item item) {
        return BuiltInRegistries.ITEM.getKey(item);
    }

    //? if <26.1 {
    private static Collection<RecipeHolder<SalvagingRecipe>> salvagingRecipes(RecipeManager recipes) {
        return recipes.getAllRecipesFor(RecipeTypes.SALVAGING);
    }

    private static void replaceRecipes(RecipeManager recipes, List<RecipeHolder<?>> all) {
        recipes.replaceRecipes(all);
    }

    private static ItemStack resultOf(Recipe<?> recipe, HolderLookup.Provider registries) {
        return recipe.getResultItem(registries);
    }

    private static List<Ingredient> ingredientsOf(Recipe<?> recipe) {
        return recipe.getIngredients();
    }

    private static boolean isAddition(SmithingRecipe recipe, ItemStack material) {
        return recipe.isAdditionIngredient(material);
    }

    private static boolean isArmor(Item gear) {
        return gear instanceof ArmorItem;
    }

    private static ResourceLocation recipeId(ResourceLocation id) {
        return id;
    }
    //?} else {
    /*private static Collection<RecipeHolder<SalvagingRecipe>> salvagingRecipes(RecipeManager recipes) {
        return recipes.recipeMap().byType(RecipeTypes.SALVAGING);
    }

    private static void replaceRecipes(RecipeManager recipes, List<RecipeHolder<?>> all) {
        recipes.recipes = RecipeMap.create(all);
    }

    private static ItemStack resultOf(Recipe<?> recipe, HolderLookup.Provider registries) {
        List<RecipeDisplay> displays = recipe.display();
        if (displays.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ContextMap context = new ContextMap.Builder()
                .withParameter(SlotDisplayContext.REGISTRIES, registries)
                .create(SlotDisplayContext.CONTEXT);
        return displays.getFirst().result().resolveForFirstStack(context);
    }

    private static List<Ingredient> ingredientsOf(Recipe<?> recipe) {
        return recipe.placementInfo().ingredients();
    }

    private static boolean isAddition(SmithingRecipe recipe, ItemStack material) {
        return recipe.additionIngredient().filter(ingredient -> ingredient.test(material)).isPresent();
    }

    private static boolean isArmor(Item gear) {
        ItemStack stack = new ItemStack(gear);
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        return equippable != null && equippable.slot().isArmor() && !stack.has(DataComponents.GLIDER);
    }

    private static ResourceKey<Recipe<?>> recipeId(ResourceLocation id) {
        return ResourceKey.create(Registries.RECIPE, id);
    }
    *///?}

    private record Group(String gearMod, Item material, int max) {
        RecipeHolder<SalvagingRecipe> toRecipe(List<Item> gear) {
            ResourceLocation id = ApothicIntegration.id("salvaging/" + gearMod + "/" + key(material).toString().replace(':', '/') + "_" + max);
            int min = max > 1 ? 1 : 0;
            ApothicIntegration.LOGGER.debug("{}: {} -> {}-{} {}", id, gear, min, max, material);
            Ingredient input = Ingredient.of(gear.toArray(Item[]::new));
            return new RecipeHolder<>(recipeId(id), new SalvagingRecipe(input, List.of(new OutputData(material, min, max))));
        }
    }
}
