package handtweaks.mixin;

import handtweaks.Config;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ModelTransformationMode;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {
    @Shadow private void applyEquipOffset(MatrixStack matrices, Arm arm, float equipProgress) {}
    @Shadow private void applySwingOffset(MatrixStack matrices, Arm arm, float swingProgress) {}
    @Shadow public abstract void renderItem(LivingEntity entity, ItemStack stack, ModelTransformationMode mode,
            boolean leftHanded, MatrixStack matrices, VertexConsumerProvider vertices, int light);

    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"), cancellable = true)
    private void handtweaks$render(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
            float swing, ItemStack item, float equip, MatrixStack matrices,
            VertexConsumerProvider vertices, int light, CallbackInfo ci) {
        // пустую руку, карты, арбалет и использование предметов оставляем ванильными
        if (item.isEmpty() || item.getItem() instanceof FilledMapItem || item.getItem() instanceof CrossbowItem
                || player.isUsingSpyglass() || player.isUsingRiptide()
                || (player.isUsingItem() && player.getActiveHand() == hand)) {
            return;
        }
        Arm arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        boolean right = arm == Arm.RIGHT;
        int side = right ? 1 : -1;
        Config c = Config.INSTANCE;
        Config.Hand h = hand == Hand.MAIN_HAND ? c.main : c.off;

        float s = c.strength;
        float g = MathHelper.sin(MathHelper.sqrt(swing) * MathHelper.PI); // быстрый старт
        float w = MathHelper.sin(swing * MathHelper.PI);                  // плавная дуга

        matrices.push();
        matrices.translate(side * h.x, h.y, h.z);

        if (c.anim == Config.Anim.VANILLA) {
            matrices.translate(side * -0.4f * g,
                    0.2f * MathHelper.sin(MathHelper.sqrt(swing) * MathHelper.PI * 2), -0.2f * w);
            applyEquipOffset(matrices, arm, equip);
            applySwingOffset(matrices, arm, swing);
        } else {
            applyEquipOffset(matrices, arm, equip);
            switch (c.anim) {
                case SMOOTH -> {
                    rotate(matrices, -50 * w * s, side * -15 * w * s, side * -10 * w * s);
                }
                case SWIPE -> {
                    matrices.translate(side * -0.25f * g * s, 0, -0.1f * g * s);
                    rotate(matrices, -70 * g * s, side * 40 * g * s, side * -50 * g * s);
                }
                case DOWN -> {
                    matrices.translate(0, -0.15f * w * s, 0);
                    rotate(matrices, -100 * g * s, 0, 0);
                }
                case PUSH -> matrices.translate(side * -0.2f * w * s, 0.05f * w * s, -0.5f * w * s);
                case SPIN -> {
                    if (swing > 0) rotate(matrices, -360 * swing, 0, 0);
                }
                case BLOCK -> {
                    // поза блока как в 1.7 (только визуально)
                    matrices.translate(side * -0.14f, 0.08f, 0.14f);
                    rotate(matrices, -102 - 45 * g * s, side * 13, side * 78);
                }
                default -> {}
            }
        }

        rotate(matrices, h.rotX, side * h.rotY, side * h.rotZ);
        matrices.scale(h.scale, h.scale, h.scale);
        renderItem(player, item,
                right ? ModelTransformationMode.FIRST_PERSON_RIGHT_HAND : ModelTransformationMode.FIRST_PERSON_LEFT_HAND,
                !right, matrices, vertices, light);
        matrices.pop();
        ci.cancel();
    }

    private static void rotate(MatrixStack m, float x, float y, float z) {
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(y));
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(z));
        m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(x));
    }
}
