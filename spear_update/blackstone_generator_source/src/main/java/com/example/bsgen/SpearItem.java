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

    // Right click: lunge forward
    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.isCreative() && player.getFoodData().getFoodLevel() <= 6) {
            return ActionResult.fail(stack);
        }
        if (!world.isClientSide) {
            Vector3d look = player.getLookAngle();
            player.push(look.x * 1.6, 0.25, look.z * 1.6);
            player.hurtMarked = true;

            for (LivingEntity target : world.getEntitiesOfClass(LivingEntity.class,
                    player.getBoundingBox().expandTowards(look.scale(4)).inflate(0.5),
                    e -> e != player)) {
                target.hurt(DamageSource.playerAttack(player), 7.0F);
            }

            player.causeFoodExhaustion(4.0F);
            player.getCooldowns().addCooldown(this, 40); // 2 seconds
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
        }
        return ActionResult.success(stack);
    }
}
