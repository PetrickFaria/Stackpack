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
    private final ModelPart straps;

    BackpackRenderLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent,
                        ModelPart bakedModel) {
        super(parent);
        backpack = bakedModel.getChild("backpack");
        straps = bakedModel.getChild("straps");
    }

    static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("backpack", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-4, 1, 2.75F, 8, 10, 4)
            .texOffs(0, 16).addBox(-3, 5.5F, 6.5F, 6, 4, 2)
            .texOffs(0, 26).addBox(-4.5F, 0.5F, 2.5F, 9, 3, 5)
            .texOffs(40, 0).addBox(-4, 3, 6.25F, 1, 7, 1)
            .texOffs(40, 0).addBox(3, 3, 6.25F, 1, 7, 1)
            .texOffs(48, 0).addBox(-1, 3, 7, 2, 2, 1)
            .texOffs(48, 8).addBox(-1.5F, -0.25F, 4.5F, 3, 1, 1), PartPose.ZERO);
        mesh.getRoot().addOrReplaceChild("straps", CubeListBuilder.create()
            .texOffs(32, 0).addBox(-3.25F, 0.5F, -2.7F, 1, 10, 1)
            .texOffs(32, 0).addBox(2.25F, 0.5F, -2.7F, 1, 10, 1)
            .texOffs(32, 16).addBox(-3.25F, -0.1F, -2.7F, 1, 1, 6)
            .texOffs(32, 16).addBox(2.25F, -0.1F, -2.7F, 1, 1, 6), PartPose.ZERO);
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
        var chest = player.getItemBySlot(EquipmentSlot.CHEST);
        var vertices = buffers.getBuffer(RenderType.entityCutoutNoCull(texture));

        pose.pushPose();
        if (!chest.isEmpty()) {
            pose.translate(0, -0.35F / 16, 0);
            pose.scale(1, 1, 1.24F);
        }
        straps.render(pose, vertices, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();

        if (!chest.isEmpty()) {
            pose.translate(0, 0, chest.is(Items.ELYTRA) ? 2F / 16 : 0.75F / 16);
        }
        backpack.render(pose, vertices, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
}
