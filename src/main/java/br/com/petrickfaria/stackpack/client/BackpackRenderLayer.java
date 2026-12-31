package br.com.petrickfaria.stackpack.client;

import br.com.petrickfaria.stackpack.Stackpack;
import br.com.petrickfaria.stackpack.backpack.BackpackItem;
import br.com.petrickfaria.stackpack.backpack.BackpackWearer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.core.registries.BuiltInRegistries;

final class BackpackRenderLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    static final ModelLayerLocation LAYER = new ModelLayerLocation(
        Identifier.fromNamespaceAndPath(Stackpack.ID, "backpack"), "body");

    private final ModelPart backpack;
    private final ModelPart straps;

    BackpackRenderLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent,
                        ModelPart bakedModel) {
        super(parent);
        backpack = bakedModel.getChild("backpack");
        straps = bakedModel.getChild("straps");
    }

    static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        CubeDeformation shallowHardware = new CubeDeformation(0, 0, -0.35F);
        mesh.getRoot().addOrReplaceChild("backpack", CubeListBuilder.create()
            // Body, overhanging lid and stepped front flap.
            .texOffs(0, 0).addBox(-4, 1.5F, 2.75F, 8, 10, 4)
            .texOffs(0, 16).addBox(-4.5F, 0.75F, 2.5F, 9, 2, 5)
            .texOffs(30, 16).addBox(-3.5F, 2.5F, 6.75F, 7, 2, 1)
            // Raised flap trim steps inward toward the central closure strap.
            .texOffs(22, 46).addBox(-3.5F, 2.25F, 7.35F, 1, 1, 1, shallowHardware)
            .texOffs(22, 46).addBox(2.5F, 2.25F, 7.35F, 1, 1, 1, shallowHardware)
            .texOffs(22, 46).addBox(-3, 3.05F, 7.45F, 1, 1, 1, shallowHardware)
            .texOffs(22, 46).addBox(2, 3.05F, 7.45F, 1, 1, 1, shallowHardware)
            .texOffs(38, 46).addBox(-2.75F, 3.8F, 7.45F, 2, 1, 1, shallowHardware)
            .texOffs(38, 46).addBox(0.75F, 3.8F, 7.45F, 2, 1, 1, shallowHardware)
            .texOffs(30, 26).addBox(-0.5F, 2.75F, 7.35F, 1, 4, 1)
            .texOffs(30, 46).addBox(-1, 4.2F, 8F, 2, 2, 1, shallowHardware)
            // Front pocket with its own rolled flap and reinforced lower corners.
            .texOffs(0, 26).addBox(-3, 6, 6.3F, 6, 4, 2)
            .texOffs(0, 46).addBox(-3.5F, 6.35F, 6.7F, 7, 1, 2)
            .texOffs(22, 46).addBox(-3, 8.35F, 7.98F, 1, 1, 1, shallowHardware)
            .texOffs(22, 46).addBox(2, 8.35F, 7.98F, 1, 1, 1, shallowHardware)
            .texOffs(38, 46).addBox(-3, 9.1F, 8F, 2, 1, 1, shallowHardware)
            .texOffs(38, 46).addBox(1, 9.1F, 8F, 2, 1, 1, shallowHardware)
            // Side pouches and their metal snaps.
            .texOffs(18, 26).addBox(-5.5F, 5.5F, 3.45F, 2, 4, 3)
            .texOffs(18, 26).addBox(3.5F, 5.5F, 3.45F, 2, 4, 3)
            .texOffs(22, 46).addBox(-5.1F, 6.7F, 6.05F, 1, 1, 1, shallowHardware)
            .texOffs(22, 46).addBox(4.1F, 6.7F, 6.05F, 1, 1, 1, shallowHardware)
            .texOffs(0, 36).addBox(-4.5F, 10.75F, 2.5F, 9, 1, 5)
            // The handle is open between the two stays.
            .texOffs(54, 0).addBox(-1.5F, -0.5F, 4.5F, 1, 2, 1)
            .texOffs(54, 0).addBox(0.5F, -0.5F, 4.5F, 1, 2, 1)
            .texOffs(54, 6).addBox(-1.5F, -1.5F, 4.5F, 3, 1, 1), PartPose.ZERO);
        mesh.getRoot().addOrReplaceChild("straps", CubeListBuilder.create()
            .texOffs(32, 0).addBox(-3.25F, 0.5F, -2.7F, 1, 10, 1)
            .texOffs(32, 0).addBox(2.25F, 0.5F, -2.7F, 1, 10, 1)
            .texOffs(38, 0).addBox(-3.25F, -0.1F, -2.7F, 1, 1, 7)
            .texOffs(38, 0).addBox(2.25F, -0.1F, -2.7F, 1, 1, 7), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, AvatarRenderState state,
                       float bodyYaw, float headPitch) {
        var world = Minecraft.getInstance().level;
        if (state.isInvisible || world == null || !(world.getEntity(state.id) instanceof Player player)) {
            return;
        }
        var equipped = BackpackWearer.equipment(player).getItem(0);
        if (!(equipped.getItem() instanceof BackpackItem)) {
            return;
        }

        String name = BuiltInRegistries.ITEM.getKey(equipped.getItem()).getPath();
        Identifier texture = Identifier.fromNamespaceAndPath(Stackpack.ID, "textures/entity/backpack/" + name + ".png");
        pose.pushPose();
        getParentModel().body.translateAndRotate(pose);
        var chest = state.chestEquipment;
        var renderType = RenderTypes.entityCutout(texture);

        pose.pushPose();
        if (!chest.isEmpty()) {
            pose.translate(0, -0.35F / 16, 0);
            pose.scale(1, 1, 1.24F);
        }
        collector.submitModelPart(straps, pose, renderType, light, OverlayTexture.NO_OVERLAY, null);
        pose.popPose();

        if (!chest.isEmpty()) {
            pose.translate(0, 0, chest.is(Items.ELYTRA) ? 2F / 16 : 0.75F / 16);
        }
        collector.submitModelPart(backpack, pose, renderType, light, OverlayTexture.NO_OVERLAY, null);
        pose.popPose();
    }
}
