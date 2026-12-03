package com.prehistoricreborn.item;

import com.prehistoricreborn.entity.Velociraptor;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;

import java.util.List;

/**
 * The Raptor Clicker, the trainer's tool from the films. It only works on Velociraptors imprinted on the one who
 * clicks (see Velociraptor):
 * <ul>
 *   <li><b>Click</b>: every one of them within 32 blocks stops, comes to you and watches you, calm - and keeps near
 *       you for a while. One that has turned on you only listens if you are facing it.</li>
 *   <li><b>Sneak and click</b>, pointing at a creature up to 48 blocks away: they go after it.</li>
 * </ul>
 */
public class RaptorClickerItem extends Item {
    private static final double SEND_RANGE = 48.0D;

    public RaptorClickerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(player, player.getX(), player.getY(), player.getZ(), ModSounds.RAPTOR_CLICKER.get(), SoundSource.PLAYERS,
                1.0F, 0.95F + level.getRandom().nextFloat() * 0.1F);
        player.getCooldowns().addCooldown(this, 6);
        if (!(level instanceof ServerLevel server)) return InteractionResultHolder.sidedSuccess(stack, true);
        List<Velociraptor> mine = server.getEntitiesOfClass(Velociraptor.class, player.getBoundingBox().inflate(SEND_RANGE),
                r -> r.isAlive() && r.isTrainer(player));
        if (player.isShiftKeyDown()) {
            LivingEntity target = this.pointedAt(player);
            if (target == null) {
                player.displayClientMessage(Component.translatable("message.prehistoricreborn.clicker.no_target"), true);
                return InteractionResultHolder.consume(stack);
            }
            int sent = 0;
            for (Velociraptor raptor : mine) {
                if (raptor.order(target, 1200)) sent++;
            }
            ModLog.info("{} sends {} raptor(s) after {} with the clicker", player.getName().getString(), sent, ModLog.who(target));
            player.displayClientMessage(sent > 0
                    ? Component.translatable("message.prehistoricreborn.clicker.sent", sent, target.getDisplayName())
                    : Component.translatable("message.prehistoricreborn.clicker.none"), true);
            return InteractionResultHolder.consume(stack);
        }
        int answered = 0;
        for (Velociraptor raptor : mine) {
            if (raptor.distanceTo(player) <= Velociraptor.CLICKER_RANGE && raptor.hearClicker(player)) answered++;
        }
        player.displayClientMessage(answered > 0
                ? Component.translatable("message.prehistoricreborn.clicker.called", answered)
                : Component.translatable("message.prehistoricreborn.clicker.none"), true);
        return InteractionResultHolder.consume(stack);
    }

    /** The living creature the player points at (up to 48 blocks, not through walls). */
    private LivingEntity pointedAt(Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getViewVector(1.0F);
        Vec3 end = eye.add(look.scale(SEND_RANGE));
        BlockHitResult block = player.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 stop = block.getType() == HitResult.Type.MISS ? end : block.getLocation();
        AABB sweep = player.getBoundingBox().expandTowards(look.scale(SEND_RANGE)).inflate(1.0D);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player, eye, stop, sweep,
                e -> !e.isSpectator() && e.isPickable() && e != player, eye.distanceToSqr(stop));
        if (hit == null) return null;
        Entity e = hit.getEntity();
        if (e instanceof PartEntity<?> part) e = part.getParent();
        return e instanceof LivingEntity living && living != player ? living : null;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.prehistoricreborn.raptor_clicker").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("tooltip.prehistoricreborn.raptor_clicker.2").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("tooltip.prehistoricreborn.raptor_clicker.3").withStyle(ChatFormatting.DARK_RED));
    }
}
