package com.maixr;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;

/** 客户端：把有效位置中的玩偶渲染在玩家头顶，并支持佩戴态旋转。 */
@EventBusSubscriber(modid = MaixrMod.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class MaixrClientEvents {
    private MaixrClientEvents() {}

    /** 玩家身上（原版头盔槽优先，Curios doll 槽其次）戴着的玩偶；没戴返回空。 */
    static ItemStack getWornDoll(Player player) {
        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        if (!head.isEmpty() && MaixrMod.isDollItem(head.getItem())) return head;

        ItemStack curios = MaixrCurios.getDollStack(player);
        if (!curios.isEmpty() && MaixrMod.isDollItem(curios.getItem())) return curios;
        return ItemStack.EMPTY;
    }

    static boolean isDollWorn(net.minecraft.world.entity.LivingEntity entity) {
        return entity instanceof Player player && !getWornDoll(player).isEmpty();
    }

    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        for (net.minecraft.client.resources.PlayerSkin.Model skin : event.getSkins()) {
            PlayerRenderer renderer = event.getSkin(skin);
            if (renderer != null) {
                renderer.addLayer(new DollOnHeadLayer(renderer));
            }
        }
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(MaixrBlockEntities.SKIN_DOLL.get(), MaixrDollBlockRenderer::new);
        event.registerBlockEntityRenderer(MaixrBlockEntities.TRUTH_DOLL.get(), MaixrDollBlockRenderer::new);
        event.registerBlockEntityRenderer(MaixrBlockEntities.MEMORY_TOMORROW_DOLL.get(), MaixrDollBlockRenderer::new);
        event.registerBlockEntityRenderer(MaixrBlockEntities.VISIONARY_CHEN_DOLL.get(), MaixrDollBlockRenderer::new);
    }

    /** 渲染层：玩偶坐在头顶（原版 CustomHeadLayer 锚点，佩戴旋转开关生效）。 */
    public static final class DollOnHeadLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
        public DollOnHeadLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffer, int light, AbstractClientPlayer player,
                           float limbSwing, float limbSwingAmount, float partialTicks,
                           float ageInTicks, float netHeadYaw, float headPitch) {
            if (player.isSpectator()) return;
            ItemStack worn = getWornDoll(player);
            if (worn.isEmpty()) return;

            pose.pushPose();
            ModelPart head = this.getParentModel().head;
            head.translateAndRotate(pose);
            // 原版"戴在头上的物品"定位（猪咪同款）
            CustomHeadLayer.translateToHead(pose, false);

            boolean spinning = MaixrDollItem.isSpinning(worn);

            Minecraft mc = Minecraft.getInstance();
            if (worn.getItem() instanceof net.minecraft.world.item.BlockItem blockItem
                    && blockItem.getBlock() instanceof MaixrGiantDollBlock giant) {
                // ★ 大玩偶：不用物品渲染（物品的 HEAD 变换带位移，乘上倍数会让玩偶"飘"到头上方很远），
                //   改为直接用方块模型 + 显式锚点：脚底落在头顶、以头部竖直轴为中心按倍数放大。
                float s = giant.scale();
                var state = blockItem.getBlock().defaultBlockState();
                var model = mc.getModelManager().getBlockModelShaper().getBlockModel(state);
                if (model != null) {
                    if (spinning) {
                        float t = (player.level().getGameTime() + partialTicks) / 20.0F;
                        pose.mulPose(Axis.YP.rotationDegrees(t * MaixrDollBlockEntity.SPIN_SPEED));
                    }
                    pose.translate(-0.5D * s, 0.0D, -0.5D * s);
                    pose.scale(s, s, s);
                    mc.getBlockRenderer().getModelRenderer().renderModel(
                            pose.last(), buffer.getBuffer(net.minecraft.client.renderer.RenderType.cutout()),
                            state, model, 1.0F, 1.0F, 1.0F, light, OverlayTexture.NO_OVERLAY);
                }
                pose.popPose();
                return;
            }

            if (spinning) {
                float t = (player.level().getGameTime() + partialTicks) / 20.0F;
                pose.mulPose(Axis.YP.rotationDegrees(t * MaixrDollBlockEntity.SPIN_SPEED));
            }

            mc.getItemRenderer().renderStatic(worn, ItemDisplayContext.HEAD,
                    light, OverlayTexture.NO_OVERLAY, pose, buffer, player.level(), 0);
            pose.popPose();
        }
    }
}
