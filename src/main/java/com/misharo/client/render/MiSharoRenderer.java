package com.misharo.client.render;

import com.misharo.MiSharoMod;
import com.misharo.client.model.MiSharoModel;
import com.misharo.common.entity.MiSharoEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * Renderer for {@link MiSharoEntity}.
 */
public class MiSharoRenderer extends MobRenderer<MiSharoEntity, MiSharoModel> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation(MiSharoMod.MOD_ID, "textures/entity/misharo.png");

    public MiSharoRenderer(EntityRendererProvider.Context context) {
        super(context, new MiSharoModel(context.bakeLayer(MiSharoModel.LAYER)), 0.4F);
    }

    @Override
    public ResourceLocation getTextureLocation(MiSharoEntity entity) {
        return TEXTURE;
    }
}
