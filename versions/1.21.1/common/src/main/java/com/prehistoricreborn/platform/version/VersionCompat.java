package com.prehistoricreborn.platform.version;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;

/**
 * Small helpers that hide Minecraft API differences between the versions the mod is built for (see
 * docs/MULTILOADER.md). The master copy (Minecraft 1.21.1) calls the current API directly; older versions' builds get
 * the other branches through the preprocessor, and tools/multiversion/renames.json points call sites here where a
 * vanilla call changed shape. Keep every method trivial on the master version. Client-only helpers: client.version.ClientCompat.
 */
public final class VersionCompat {
    private VersionCompat() {}

    /** Packs float colour channels (0..1) into the ARGB int that 1.21 models take. */
    public static int argb(float red, float green, float blue, float alpha) {
        return ((int) (alpha * 255.0F + 0.5F) & 0xFF) << 24 | ((int) (red * 255.0F + 0.5F) & 0xFF) << 16
                | ((int) (green * 255.0F + 0.5F) & 0xFF) << 8 | (int) (blue * 255.0F + 0.5F) & 0xFF;
    }

    /** A stable UUID for a modifier id (before 1.21 modifiers were identified by UUID). */
    public static java.util.UUID uuid(ResourceLocation id) {
        return java.util.UUID.nameUUIDFromBytes(("prehistoricreborn-modifier:" + id).getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    /** new AttributeModifier(id, amount, operation) on every version. */
    public static AttributeModifier modifier(ResourceLocation id, double amount, AttributeModifier.Operation operation) {
        //#if MC >= 12100
        return new AttributeModifier(id, amount, operation);
        //#else
        //$$ return new AttributeModifier(uuid(id), id.toString(), amount, operation);
        //#endif
    }

    /** AttributeInstance#hasModifier(id) on every version. */
    public static boolean hasModifier(AttributeInstance instance, ResourceLocation id) {
        //#if MC >= 12100
        return instance.hasModifier(id);
        //#else
        //$$ return instance.getModifier(uuid(id)) != null;
        //#endif
    }

    /** ItemStack#consume(count, entity): uses up items unless the entity is a creative player. */
    public static void consume(ItemStack stack, int count, LivingEntity entity) {
        //#if MC >= 12005
        stack.consume(count, entity);
        //#else
        //$$ if (!(entity instanceof net.minecraft.world.entity.player.Player p && p.getAbilities().instabuild)) stack.shrink(count);
        //#endif
    }

    /** Saves a (non-empty) stack into the given tag (1.20.5+: with the registries; before: plain NBT). */
    public static CompoundTag saveItem(ItemStack stack, HolderLookup.Provider registries, CompoundTag into) {
        //#if MC >= 12106
        //$$ return (CompoundTag) ItemStack.CODEC.encode(stack, registries.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), into).getOrThrow();
        //#elseif MC >= 12005
        return (CompoundTag) stack.save(registries, into);
        //#else
        //$$ return stack.save(into);
        //#endif
    }

    /** Saves a (non-empty) stack into a new tag. */
    public static CompoundTag saveItem(ItemStack stack, HolderLookup.Provider registries) {
        return saveItem(stack, registries, new CompoundTag());
    }

    /** The stack's custom data (1.20.5+: the minecraft:custom_data component; before: its NBT tag), or null. */
    @org.jetbrains.annotations.Nullable
    public static CompoundTag customData(ItemStack stack) {
        //#if MC >= 12005
        net.minecraft.world.item.component.CustomData data = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        return data == null ? null : data.copyTag();
        //#else
        //$$ return stack.getTag();
        //#endif
    }

    public static void setCustomData(ItemStack stack, CompoundTag tag) {
        //#if MC >= 12005
        stack.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(tag));
        //#else
        //$$ stack.getOrCreateTag().merge(tag);
        //#endif
    }

    public static void setCustomName(ItemStack stack, net.minecraft.network.chat.Component name) {
        //#if MC >= 12005
        stack.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, name);
        //#else
        //$$ stack.setHoverName(name);
        //#endif
    }

    /** Reads a stack saved by {@link #saveItem}; an unreadable or empty tag gives ItemStack.EMPTY. */
    public static ItemStack loadItem(HolderLookup.Provider registries, CompoundTag tag) {
        //#if MC >= 12106
        //$$ if (tag.isEmpty()) return ItemStack.EMPTY;
        //$$ return ItemStack.OPTIONAL_CODEC.parse(registries.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), tag).result().orElse(ItemStack.EMPTY);
        //#elseif MC >= 12005
        return ItemStack.parseOptional(registries, tag);
        //#else
        //$$ return ItemStack.of(tag);
        //#endif
    }

    /** Boats, minecarts (1.20.3+: VehicleEntity). */
    public static boolean isVehicle(net.minecraft.world.entity.Entity entity) {
        //#if MC >= 12003
        return entity instanceof net.minecraft.world.entity.vehicle.VehicleEntity;
        //#else
        //$$ return entity instanceof net.minecraft.world.entity.vehicle.Boat || entity instanceof net.minecraft.world.entity.vehicle.AbstractMinecart;
        //#endif
    }

    /** ItemStack#hurtAndBreak(amount, entity, slot): wears the stack, breaking it (with the slot's break effect). */
    public static void hurtAndBreak(ItemStack stack, int amount, LivingEntity entity, net.minecraft.world.entity.EquipmentSlot slot) {
        //#if MC >= 12005
        stack.hurtAndBreak(amount, entity, slot);
        //#else
        //$$ stack.hurtAndBreak(amount, entity, e -> e.broadcastBreakEvent(slot));
        //#endif
    }

    /** LivingEntity#getSlotForHand (1.20.5+). */
    public static net.minecraft.world.entity.EquipmentSlot slotForHand(net.minecraft.world.InteractionHand hand) {
        return hand == net.minecraft.world.InteractionHand.MAIN_HAND ? net.minecraft.world.entity.EquipmentSlot.MAINHAND
                : net.minecraft.world.entity.EquipmentSlot.OFFHAND;
    }

    /** AttributeInstance#addOrUpdateTransientModifier (1.20.5+): replaces a modifier with the same id. */
    public static void addOrUpdateTransientModifier(AttributeInstance instance, AttributeModifier modifier) {
        //#if MC >= 12005
        instance.addOrUpdateTransientModifier(modifier);
        //#else
        //$$ instance.removeModifier(modifier.getId());
        //$$ instance.addTransientModifier(modifier);
        //#endif
    }

    /** NbtUtils#readBlockPos(tag, key) (1.20.5+: an int array; before: a compound written by NbtUtils#writeBlockPos). */
    public static java.util.Optional<net.minecraft.core.BlockPos> readBlockPos(CompoundTag tag, String key) {
        //#if MC >= 12105
        //$$ return tag.read(key, net.minecraft.core.BlockPos.CODEC);
        //#elseif MC >= 12005
        return net.minecraft.nbt.NbtUtils.readBlockPos(tag, key);
        //#else
        //$$ return tag.contains(key, net.minecraft.nbt.Tag.TAG_COMPOUND)
        //$$         ? java.util.Optional.of(net.minecraft.nbt.NbtUtils.readBlockPos(tag.getCompound(key))) : java.util.Optional.empty();
        //#endif
    }

    /** Where a passenger hangs from the seat: Entity#getVehicleAttachmentPoint (1.20.5+); before, the passenger's riding offset. */
    public static net.minecraft.world.phys.Vec3 vehicleAttachmentPoint(net.minecraft.world.entity.Entity passenger, net.minecraft.world.entity.Entity vehicle) {
        //#if MC >= 12005
        return passenger.getVehicleAttachmentPoint(vehicle);
        //#else
        //$$ // 1.20.5's players hang 0.6 below their seat (Player.DEFAULT_VEHICLE_ATTACHMENT); other mobs by their old offset
        //$$ if (passenger instanceof net.minecraft.world.entity.player.Player) return new net.minecraft.world.phys.Vec3(0.0D, 0.6D, 0.0D);
        //$$ return new net.minecraft.world.phys.Vec3(0.0D, -passenger.getMyRidingOffset(), 0.0D);
        //#endif
    }

    /** Player#displayClientMessage (26.1 split it: sendOverlayMessage above the hotbar, sendSystemMessage in the chat). */
    public static void displayClientMessage(net.minecraft.world.entity.player.Player player, net.minecraft.network.chat.Component message,
                                            boolean overlay) {
        //#if MC >= 260100
        //$$ if (overlay) player.sendOverlayMessage(message);
        //$$ else player.sendSystemMessage(message);
        //#else
        player.displayClientMessage(message, overlay);
        //#endif
    }

    // ------------------------------------------------------------------------------------------------ 1.21.2+ entities

    /** The mobGriefing game rule (1.21.2: game rules are the server level's; 1.21.11: GameRules#get). Client side: false. */
    public static boolean mobGriefing(net.minecraft.world.level.Level level) {
        //#if MC >= 12111
        //$$ return level instanceof net.minecraft.server.level.ServerLevel sl && sl.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.MOB_GRIEFING);
        //#elseif MC >= 12102
        //$$ return level instanceof net.minecraft.server.level.ServerLevel sl && sl.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING);
        //#else
        return level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING);
        //#endif
    }

    /** The showDeathMessages game rule (see mobGriefing). */
    public static boolean showDeathMessages(net.minecraft.world.level.Level level) {
        //#if MC >= 12111
        //$$ return level instanceof net.minecraft.server.level.ServerLevel sl && sl.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.SHOW_DEATH_MESSAGES);
        //#elseif MC >= 12102
        //$$ return level instanceof net.minecraft.server.level.ServerLevel sl && sl.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_SHOWDEATHMESSAGES);
        //#else
        return level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_SHOWDEATHMESSAGES);
        //#endif
    }

    /** Entity#spawnAtLocation (1.21.2: server levels only, taking the level). */
    @org.jetbrains.annotations.Nullable
    public static net.minecraft.world.entity.item.ItemEntity spawnAtLocation(net.minecraft.world.entity.Entity entity, ItemStack stack) {
        //#if MC >= 12102
        //$$ return entity.level() instanceof net.minecraft.server.level.ServerLevel sl ? entity.spawnAtLocation(sl, stack) : null;
        //#else
        return entity.spawnAtLocation(stack);
        //#endif
    }

    @org.jetbrains.annotations.Nullable
    public static net.minecraft.world.entity.item.ItemEntity spawnAtLocation(net.minecraft.world.entity.Entity entity, ItemStack stack, float yOffset) {
        //#if MC >= 12102
        //$$ return entity.level() instanceof net.minecraft.server.level.ServerLevel sl ? entity.spawnAtLocation(sl, stack, yOffset) : null;
        //#else
        return entity.spawnAtLocation(stack, yOffset);
        //#endif
    }

    @org.jetbrains.annotations.Nullable
    public static net.minecraft.world.entity.item.ItemEntity spawnAtLocation(net.minecraft.world.entity.Entity entity, net.minecraft.world.level.ItemLike item) {
        return spawnAtLocation(entity, new ItemStack(item));
    }

    /** Mob#doHurtTarget (1.21.2: server side, taking the level). */
    public static boolean doHurtTarget(net.minecraft.world.entity.Mob mob, net.minecraft.world.entity.Entity target) {
        //#if MC >= 12102
        //$$ return mob.level() instanceof net.minecraft.server.level.ServerLevel sl && mob.doHurtTarget(sl, target);
        //#else
        return mob.doHurtTarget(target);
        //#endif
    }

    /** Entity#isInvulnerableTo (1.21.2: takes the server level; on the client: only the creative / invulnerable checks). */
    public static boolean isInvulnerableTo(net.minecraft.world.entity.Entity entity, net.minecraft.world.damagesource.DamageSource source) {
        //#if MC >= 12102
        //$$ return entity instanceof LivingEntity le && entity.level() instanceof net.minecraft.server.level.ServerLevel sl ? le.isInvulnerableTo(sl, source) : entity.isInvulnerable();
        //#else
        return entity.isInvulnerableTo(source);
        //#endif
    }

    /** LivingEntity#getVisibilityPercent (26.3: takes the server level). */
    public static double visibilityPercent(LivingEntity entity, @org.jetbrains.annotations.Nullable net.minecraft.world.entity.Entity looker) {
        //#if MC >= 260300
        //$$ return entity.level() instanceof net.minecraft.server.level.ServerLevel sl ? entity.getVisibilityPercent(sl, looker) : 1.0D;
        //#else
        return entity.getVisibilityPercent(looker);
        //#endif
    }

    /** LivingEntity#knockback (26.2: also takes the damage source and damage, for the knockback events). */
    public static void knockback(LivingEntity entity, double strength, double x, double z) {
        //#if MC >= 260200
        //$$ entity.knockback(strength, x, z, entity.damageSources().generic(), 0.0F);
        //#else
        entity.knockback(strength, x, z);
        //#endif
    }

    /** OwnableEntity#getOwnerUUID (1.21.5: getOwnerReference). */
    @org.jetbrains.annotations.Nullable
    public static java.util.UUID ownerUUID(net.minecraft.world.entity.OwnableEntity entity) {
        //#if MC >= 12105
        //$$ net.minecraft.world.entity.EntityReference<LivingEntity> ref = entity.getOwnerReference();
        //$$ return ref == null ? null : ref.getUUID();
        //#else
        return entity.getOwnerUUID();
        //#endif
    }

    //#if MC >= 12105
    //$$ /** The mod's owners kept as UUIDs: as the entity reference 1.21.5+ wants (owner data, OwnableEntity). */
    //$$ @org.jetbrains.annotations.Nullable
    //$$ public static net.minecraft.world.entity.EntityReference<LivingEntity> ownerReference(@org.jetbrains.annotations.Nullable java.util.UUID uuid) {
    //$$     return uuid == null ? null : net.minecraft.world.entity.EntityReference.of(uuid);
    //$$ }
    //$$
    //$$ public static java.util.Optional<net.minecraft.world.entity.EntityReference<LivingEntity>> ownerReference(java.util.Optional<java.util.UUID> uuid) {
    //$$     return uuid.map(net.minecraft.world.entity.EntityReference::of);
    //$$ }
    //#endif

    /** Something that flies (FlyingAnimal went in 26.2, FlyingMob in 1.21.6). */
    public static boolean isFlyer(net.minecraft.world.entity.Entity e) {
        //#if MC >= 260200
        //$$ return e instanceof net.minecraft.world.entity.animal.bee.Bee || e instanceof net.minecraft.world.entity.animal.parrot.Parrot
        //$$         || e instanceof net.minecraft.world.entity.animal.allay.Allay || e instanceof net.minecraft.world.entity.monster.Ghast
        //$$         || e instanceof net.minecraft.world.entity.monster.Phantom || e instanceof net.minecraft.world.entity.monster.Vex;
        //#elseif MC >= 12106
        //$$ return e instanceof net.minecraft.world.entity.animal.FlyingAnimal || e instanceof net.minecraft.world.entity.monster.Ghast || e instanceof net.minecraft.world.entity.monster.Phantom;
        //#else
        return e instanceof net.minecraft.world.entity.animal.FlyingAnimal || e instanceof net.minecraft.world.entity.FlyingMob;
        //#endif
    }

    /** The dimension is "ultra warm" (the Nether: water evaporates; 1.21.11 made it an environment attribute). */
    public static boolean ultraWarm(net.minecraft.world.level.Level level) {
        //#if MC >= 12111
        //$$ return level.environmentAttributes().getDimensionValue(net.minecraft.world.attribute.EnvironmentAttributes.WATER_EVAPORATES);
        //#else
        return level.dimensionType().ultraWarm();
        //#endif
    }

    /** A block position as a tag (the int array 1.20.5's NbtUtils#writeBlockPos made; 1.21.5 removed it). */
    public static net.minecraft.nbt.Tag writeBlockPos(net.minecraft.core.BlockPos pos) {
        return new net.minecraft.nbt.IntArrayTag(new int[]{pos.getX(), pos.getY(), pos.getZ()});
    }

    /** A UUID as a tag (NbtUtils#createUUID before 1.21.5). */
    public static net.minecraft.nbt.Tag uuidTag(java.util.UUID uuid) {
        return new net.minecraft.nbt.IntArrayTag(net.minecraft.core.UUIDUtil.uuidToIntArray(uuid));
    }

    /** A UUID from a tag written by uuidTag (NbtUtils#loadUUID before 1.21.5). */
    public static java.util.UUID loadUUID(net.minecraft.nbt.Tag tag) {
        return net.minecraft.core.UUIDUtil.uuidFromIntArray(((net.minecraft.nbt.IntArrayTag) tag).getAsIntArray());
    }

    //#if MC >= 260100
    //$$ /** An item stack as the immutable template 26.1 particles (and more) take. */
    //$$ public static net.minecraft.world.item.ItemStackTemplate itemTemplate(ItemStack stack) {
    //$$     return net.minecraft.world.item.ItemStackTemplate.fromNonEmptyStack(stack);
    //$$ }
    //#endif

    /** BrushableBlockEntity#brush by a living brusher (1.21.2: the server level and the brush stack too). */
    public static boolean brush(net.minecraft.world.level.block.entity.BrushableBlockEntity be, long gameTime, net.minecraft.world.entity.player.Player who,
                                net.minecraft.core.Direction from) {
        //#if MC >= 12102
        //$$ return who.level() instanceof net.minecraft.server.level.ServerLevel sl && be.brush(gameTime, sl, who, from, who.getMainHandItem());
        //#else
        return be.brush(gameTime, who, from);
        //#endif
    }

    /** The holder a vanilla entity's owner sits in (the mod keeps UUIDs). */
    @org.jetbrains.annotations.Nullable
    public static java.util.UUID ownerUUID(Object entity) {
        return entity instanceof net.minecraft.world.entity.OwnableEntity o ? ownerUUID(o) : null;
    }

    /** A tooltip line list that hands each line added to it on (1.21.5's appendHoverText takes a consumer). */
    public static java.util.List<net.minecraft.network.chat.Component> tooltipLines(java.util.function.Consumer<net.minecraft.network.chat.Component> out) {
        return new java.util.AbstractList<>() {
            private int size;

            @Override
            public boolean add(net.minecraft.network.chat.Component line) {
                out.accept(line);
                this.size++;
                return true;
            }

            @Override
            public net.minecraft.network.chat.Component get(int index) {
                throw new UnsupportedOperationException("tooltip lines are passed on, not kept");
            }

            @Override
            public int size() {
                return this.size;
            }
        };
    }

    /** The id of the registry entry being made (DeferredRegister#registerAll): 1.21.2's block and item properties need it. */
    public static final ThreadLocal<ResourceLocation> REGISTERING = new ThreadLocal<>();

    /** BlockBehaviour.Properties.of(), with the block's id from 1.21.2. */
    public static net.minecraft.world.level.block.state.BlockBehaviour.Properties blockProps() {
        net.minecraft.world.level.block.state.BlockBehaviour.Properties p = net.minecraft.world.level.block.state.BlockBehaviour.Properties.of();
        //#if MC >= 12102
        //$$ ResourceLocation id = REGISTERING.get();
        //$$ if (id != null) p.setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, id));
        //#endif
        return p;
    }

    /** new Item.Properties(), with the item's id from 1.21.2 (a block's item keeps the block's name). */
    public static net.minecraft.world.item.Item.Properties itemProps() {
        net.minecraft.world.item.Item.Properties p = new net.minecraft.world.item.Item.Properties();
        //#if MC >= 12102
        //$$ ResourceLocation id = REGISTERING.get();
        //$$ if (id != null) {
        //$$     p.setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, id));
        //$$     if (net.minecraft.core.registries.BuiltInRegistries.BLOCK.containsKey(id)) p.useBlockDescriptionPrefix();
        //$$ }
        //#endif
        return p;
    }

    /** A jukebox playing a song now (1.21+: its song player; before: the record playing flag). */
    public static boolean jukeboxPlaying(JukeboxBlockEntity jukebox) {
        //#if MC >= 12100
        return jukebox.getSongPlayer().isPlaying();
        //#else
        //$$ return jukebox.isRecordPlaying();
        //#endif
    }
}
