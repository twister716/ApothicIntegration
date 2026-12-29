package io.github.twister716.apothicintegration;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import org.slf4j.Logger;

@Mod(ApothicIntegration.MOD_ID)
public final class ApothicIntegration {
    public static final String MOD_ID = "apothic_integration";
    public static final Logger LOGGER = LogUtils.getLogger();

    private volatile RecipeManager reloadingRecipes;

    public ApothicIntegration() {
        NeoForge.EVENT_BUS.addListener(this::onReloadStarted);
        NeoForge.EVENT_BUS.addListener(this::onTagsUpdated);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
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
}
