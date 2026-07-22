package com.misharo.client.model;

import com.misharo.MiSharoMod;
import com.misharo.common.entity.MiSharoEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.resources.ResourceLocation;

/**
 * Mi-Sharo's model. A slim humanoid Artificial Spirit (Chapter 1 — الشكل).
 * Reuses the vanilla humanoid mesh so walk/attack animations work out of the box; a bespoke model
 * can replace this later without touching the renderer.
 */
public class MiSharoModel extends HumanoidModel<MiSharoEntity> {

    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(MiSharoMod.MOD_ID, "misharo"), "main");

    public MiSharoModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = HumanoidModel.createMesh(new CubeDeformation(0.25F), 0.0F);
        return LayerDefinition.create(mesh, 64, 64);
    }
}
