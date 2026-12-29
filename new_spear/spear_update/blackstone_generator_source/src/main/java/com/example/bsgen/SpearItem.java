package com.example.bsgen;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemTier;
import net.minecraft.item.SwordItem;
import net.minecraft.util.ActionResult;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;

public class SpearItem extends SwordItem {
    public SpearItem(Properties props) {
        super(ItemTier.IRON, 3, -2.8F, props);
    }

    private static void hitAhead(PlayerEntity player, double range) {
        Vector3d look = player.getLookAngle();
        for (LivingEntity target : player.level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().expandTowards(look.scale(range)).inflate(0.5),
                e -> e != player)) {
            target.hurt(DamageSource.playerAttack(player), 7.0F);
        }
    }

    // Left click: lunge forward
    @Override
    public boolean onEntitySwing(ItemStack stack, LivingEntity entity) {
        if (entity.level.isClientSide || !(entity instanceof PlayerEntity)) return false;
        PlayerEntity player = (PlayerEntity) entity;
        if (player.getMainHandItem() != stack || player.getCooldowns().isOnCooldown(this)) return false;
        if (!player.isCreative() && player.getFoodData().getFoodLevel() <= 6) return false;

        Vector3d look = player.getLookAngle();
        player.push(look.x * 1.6, 0.25, look.z * 1.6);
        player.hurtMarked = true;
        hitAhead(player, 4);
        player.causeFoodExhaustion(4.0F);
        player.getCooldowns().addCooldown(this, 40); // 2 seconds
        stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(Hand.MAIN_HAND));
        return false;
    }

    // Right click: normal thrust, no lunge
    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!world.isClientSide) {
            hitAhead(player, 3);
            player.getCooldowns().addCooldown(this, 12);
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
        }
        // consume (not success): no arm swing, so it does not trigger the lunge
        return ActionResult.consume(stack);
    }
}
