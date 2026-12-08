package com.prehistoricreborn.entity.sound;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.entity.IndominusRex;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.GameEventTags;
import net.minecraft.world.entity.Entity;
import com.prehistoricreborn.item.TargetingLaserItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.gameevent.EntityPositionSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Vibration half of the Indominus' hearing (the other half, actual played sounds, is {@link IndominusSoundBus}).
 * <p>
 * A plain {@link GameEventListener}, NOT the Warden's VibrationSystem: no particles, no sculk ripple, no visuals.
 * It picks up what makes no sound in vanilla but a real animal would hear - a snowball thudding into the ground, a
 * player's footsteps, a block being placed. Same policy as {@link SoundKind}: players, dinosaurs, mechanisms,
 * fuses and explosions; other mobs' movement is ignored. Sneaking players are silent. Vanilla only delivers game
 * events within ~16 blocks (explosions are also caught from 250 blocks by {@link IndominusSoundBus}).
 */
public class IndominusHearing implements GameEventListener {

    private final IndominusRex rex;
    private final PositionSource source;

    public IndominusHearing(IndominusRex rex) {
        this.rex = rex;
        this.source = new EntityPositionSource(rex, 4.0F);
    }

    @Override
    public PositionSource getListenerSource() {
        return this.source;
    }

    @Override
    public int getListenerRadius() {
        return Math.max(16, IndominusConfig.hearingRange());
    }

    @Override
    //#if MC >= 12005
    public boolean handleGameEvent(ServerLevel level, Holder<GameEvent> event, GameEvent.Context context, Vec3 pos) {
    //#else
    //$$ public boolean handleGameEvent(ServerLevel level, GameEvent gameEvent, GameEvent.Context context, Vec3 pos) {
    //$$     Ev event = new Ev(gameEvent);
    //#endif
        if (this.rex.isRemoved() || !this.rex.isAlive() || this.rex.isNoAi()) return false;
        Entity src = context.sourceEntity();
        if (src == this.rex) return false;
        if (src != null) {
            if (src.isSpectator()) return false;
            if (src.getVehicle() == this.rex) return false;
            if (src instanceof Projectile p && p.getOwner() == this.rex) return false;
            boolean sneaking = HearingRules.sneaking(src);
            if (sneaking && event.is(GameEventTags.IGNORE_VIBRATIONS_SNEAKING)) return false;
            if (sneaking && event.is(GameEvent.PROJECTILE_SHOOT.key())) return false;   // a crouched throw is silent
        }
        // its own body being hit is handled by hurt(), not hearing
        if (event.is(GameEvent.ENTITY_DAMAGE.key()) && pos.distanceToSqr(this.rex.position()) < 9.0D) return false;

        Heard heard = classify(event, src);
        if (heard == null) return false;
        this.rex.onHeard(pos, src, heard.volume, heard.kind);
        return true;
    }

    private record Heard(float volume, SoundKind kind) {}

    //#if MC < 12005
    //$$ /** The old (not yet holder) game event with the Holder methods used here. */
    //$$ private record Ev(GameEvent g) {
    //$$     boolean is(GameEvent other) {
    //$$         return this.g == other;
    //$$     }
    //$$
    //$$     boolean is(net.minecraft.tags.TagKey<GameEvent> tag) {
    //$$         return this.g.is(tag);
    //$$     }
    //$$ }
    //#endif

    @Nullable
    private static Heard classify(Holder<GameEvent> e, @Nullable Entity src) {
        // always: explosions, lit fuses, doors / redstone (whoever or whatever works them)
        if (e.is(GameEvent.EXPLODE.key())) return new Heard(4.0F, SoundKind.EXPLOSION);
        if (e.is(GameEvent.PRIME_FUSE.key())) return new Heard(1.0F, SoundKind.FUSE);
        if (e.is(GameEvent.BLOCK_OPEN.key()) || e.is(GameEvent.BLOCK_CLOSE.key())) return new Heard(1.0F, SoundKind.MECHANISM);
        if (e.is(GameEvent.BLOCK_ACTIVATE.key()) || e.is(GameEvent.BLOCK_DEACTIVATE.key())) return new Heard(0.6F, SoundKind.MECHANISM);
        if (e.is(GameEvent.BLOCK_ATTACH.key()) || e.is(GameEvent.BLOCK_DETACH.key())) return new Heard(0.5F, SoundKind.MECHANISM);
        if (e.is(GameEvent.NOTE_BLOCK_PLAY.key()) || e.is(GameEvent.JUKEBOX_PLAY.key())) return new Heard(1.5F, SoundKind.MECHANISM);
        if (e.is(GameEvent.CONTAINER_OPEN.key()) || e.is(GameEvent.CONTAINER_CLOSE.key())) return new Heard(0.6F, SoundKind.MECHANISM);

        // other Prehistoric Reborn creatures
        if (src instanceof IndominusRex) return e.is(GameEventTags.VIBRATIONS) ? new Heard(0.4F, SoundKind.CONSPECIFIC) : null;
        if (HearingRules.isDinosaur(src) && !(src instanceof Projectile)) {
            return e.is(GameEventTags.VIBRATIONS) ? new Heard(e.is(GameEvent.STEP.key()) ? 0.5F : 0.8F, SoundKind.DINOSAUR) : null;
        }

        // a player's thrown / shot object landing (snowball, egg, arrow, pearl, trident...)
        if (e.is(GameEvent.PROJECTILE_LAND.key())) return HearingRules.playerMade(src) ? new Heard(0.9F, SoundKind.IMPACT) : null;

        // a prey animal dying / eating (interesting only when hungry or hurt - checked in IndominusRex#onHeard)
        if (!HearingRules.playerMade(src)) {
            if ((e.is(GameEvent.ENTITY_DIE.key()) || e.is(GameEvent.EAT.key())) && HearingRules.isFoodAnimal(src)) {
                return new Heard(0.8F, SoundKind.CREATURE);
            }
            return null;                                     // any other mob or nobody: ignored
        }

        // ---- player-made from here on
        if (e.is(GameEvent.ENTITY_DAMAGE.key())) return new Heard(1.0F, SoundKind.THREAT);
        if (e.is(GameEvent.PROJECTILE_SHOOT.key())) return new Heard(0.4F, SoundKind.PLAYER);
        if (e.is(GameEvent.INSTRUMENT_PLAY.key())) return new Heard(1.6F, SoundKind.PLAYER);
        if (e.is(GameEvent.BLOCK_DESTROY.key())) return new Heard(1.0F, SoundKind.NOISE);
        if (e.is(GameEvent.BLOCK_PLACE.key())) return new Heard(0.6F, SoundKind.NOISE);
        if (e.is(GameEvent.SPLASH.key())) return new Heard(0.8F, SoundKind.NOISE);
        if (e.is(GameEvent.EAT.key()) || e.is(GameEvent.DRINK.key())) return new Heard(0.5F, SoundKind.PLAYER);
        if (e.is(GameEvent.HIT_GROUND.key())) return new Heard(0.7F, SoundKind.STEP);
        // raising / lowering the Targeting Laser: the Indoraptor answers its signal directly - it's not a noise to hunt
        if ((e.is(GameEvent.ITEM_INTERACT_START.key()) || e.is(GameEvent.ITEM_INTERACT_FINISH.key())) && src instanceof Player lp
                && (lp.getMainHandItem().getItem() instanceof TargetingLaserItem || lp.getOffhandItem().getItem() instanceof TargetingLaserItem)) {
            return null;
        }
        if (e.is(GameEvent.STEP.key())) {
            boolean sprint = src instanceof Player p && p.isSprinting();
            return new Heard(sprint ? 0.75F : 0.42F, SoundKind.STEP);
        }
        return e.is(GameEventTags.VIBRATIONS) ? new Heard(0.35F, SoundKind.NOISE) : null;
    }
}
