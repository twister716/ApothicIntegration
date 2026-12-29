package io.github.twister716.apothicintegration;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import org.slf4j.Logger;
//? if <26.1 {
import net.neoforged.neoforge.event.AddReloadListenerEvent;
//?} else {
/*import net.minecraft.core.RegistryAccess;
import net.neoforged.neoforge.event.DefaultDataComponentsBoundEvent;
*///?}

@Mod(ApothicIntegration.MOD_ID)
public final class ApothicIntegration {
    public static final String MOD_ID = "apothic_integration";
    public static final Logger LOGGER = LogUtils.getLogger();

    private volatile RecipeManager reloadingRecipes;

    //? if <26.1 {
    public ApothicIntegration() {
        NeoForge.EVENT_BUS.addListener(this::onReloadStarted);
        NeoForge.EVENT_BUS.addListener(this::onTagsUpdated);
    }

    private void onReloadStarted(AddReloadListenerEvent event) {
        reloadingRecipes = event.getServerResources().getRecipeManager();
    }

    private void onTagsUpdated(TagsUpdatedEvent event) {
        RecipeManager recipes = reloadingRecipes;
        if (event.getUpdateCause() == TagsUpdatedEvent.UpdateCause.SERVER_DATA_LOAD && recipes != null) {
            reloadingRecipes = null;
            SalvagingRecipeGenerator.addTo(recipes, event.getRegistryAccess());
        }
    }
    //?} else {
    /*private volatile RegistryAccess reloadingRegistries;

    public ApothicIntegration() {
        NeoForge.EVENT_BUS.addListener(this::onTagsLoaded);
        NeoForge.EVENT_BUS.addListener(this::onComponentsBound);
    }

    private void onTagsLoaded(TagsUpdatedEvent.ServerDataLoad event) {
        reloadingRecipes = event.getServerResources().getRecipeManager();
        reloadingRegistries = event.getRegistries();
    }

    private void onComponentsBound(DefaultDataComponentsBoundEvent event) {
        RecipeManager recipes = reloadingRecipes;
        RegistryAccess registries = reloadingRegistries;
        if (event.getUpdateCause() == DefaultDataComponentsBoundEvent.UpdateCause.SERVER_DATA_LOAD && recipes != null) {
            reloadingRecipes = null;
            reloadingRegistries = null;
            SalvagingRecipeGenerator.addTo(recipes, registries);
        }
    }
    *///?}

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
