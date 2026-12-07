package br.com.petrickfaria.stackpack.client;

import br.com.petrickfaria.stackpack.Stackpack;
import br.com.petrickfaria.stackpack.backpack.BackpackItem;
import br.com.petrickfaria.stackpack.backpack.BackpackWearer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

final class BackpackRenderLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    static final ModelLayerLocation LAYER = new ModelLayerLocation(
        new ResourceLocation(Stackpack.ID, "backpack"), "body");

    private final ModelPart backpack;

    BackpackRenderLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent,
                        ModelPart bakedModel) {
        super(parent);
        backpack = bakedModel.getChild("backpack");
    }

    static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("backpack", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-4.5F, 1, 3, 9, 10, 4)
            .texOffs(0, 16).addBox(-3.5F, 5, 7, 7, 5, 2)
            .texOffs(0, 26).addBox(-5, 0, 2.5F, 10, 4, 5)
            .texOffs(32, 0).addBox(-3.2F, 0, -2.6F, 1, 11, 1)
            .texOffs(32, 0).addBox(2.2F, 0, -2.6F, 1, 11, 1)
            .texOffs(40, 0).addBox(-4.5F, 2, 6, 1, 8, 2)
            .texOffs(40, 0).addBox(3.5F, 2, 6, 1, 8, 2)
            .texOffs(48, 0).addBox(-1, 3, 7.5F, 2, 2, 1), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float age,
                       float headYaw, float headPitch) {
        var equipped = BackpackWearer.equipment(player).getItem(0);
        if (!(equipped.getItem() instanceof BackpackItem) || player.isInvisible()) {
            return;
        }

        String name = ForgeRegistries.ITEMS.getKey(equipped.getItem()).getPath();
        ResourceLocation texture = new ResourceLocation(Stackpack.ID, "textures/entity/" + name + ".png");
        pose.pushPose();
        getParentModel().body.translateAndRotate(pose);
        if (player.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)) {
            pose.translate(0, 0, 0.125F);
        }
        backpack.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), light,
            OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
}
