package com.prehistoricreborn.genetics;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
//#if MC >= 12005
import com.prehistoricreborn.registry.ModDataComponents;
//#endif
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
//#if MC >= 12005
import net.minecraft.network.codec.StreamCodec;
//#endif
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * The DNA an item carries (ported from the original DinoDNA): the species, the DNA quality (0-100) and the 30-letter
 * genetic code. Hatched eggs also carry the sex the incubator's temperature decided.
 *
 * <p>Blood samples carry no quality ({@link #NO_QUALITY}): the DNA Extractor writes it to a disc at 50-99 %, the
 * Sequencer (+10-25 %) and the Combinator (two discs added) raise it, and the Hybridizer takes discs of any quality
 * (the result gets their average). Quality decides how good a lab animal's genes are.
 */
public record DinoDNA(ResourceLocation species, int quality, String code, int sex) {
    public static final int NO_QUALITY = -1;
    public static final int SEX_UNKNOWN = 0, SEX_MALE = 1, SEX_FEMALE = 2;
    public static final int CODE_LENGTH = 30;

    public static final Codec<DinoDNA> CODEC = RecordCodecBuilder.create(i -> i.group(
            ResourceLocation.CODEC.fieldOf("species").forGetter(DinoDNA::species),
            Codec.INT.optionalFieldOf("quality", NO_QUALITY).forGetter(DinoDNA::quality),
            Codec.STRING.optionalFieldOf("code", "").forGetter(DinoDNA::code),
            Codec.INT.optionalFieldOf("sex", SEX_UNKNOWN).forGetter(DinoDNA::sex)
    ).apply(i, DinoDNA::new));

    //#if MC >= 12005
    public static final StreamCodec<FriendlyByteBuf, DinoDNA> STREAM_CODEC = StreamCodec.of(
            (buf, d) -> {
                buf.writeResourceLocation(d.species);
                buf.writeVarInt(d.quality + 1);
                buf.writeUtf(d.code);
                buf.writeVarInt(d.sex);
            },
            buf -> new DinoDNA(buf.readResourceLocation(), buf.readVarInt() - 1, buf.readUtf(), buf.readVarInt()));
    //#endif

    // ------------------------------------------------------------------------------------------------ making

    public static DinoDNA sample(ResourceLocation species, String code) {
        return new DinoDNA(species, NO_QUALITY, code, SEX_UNKNOWN);
    }

    public DinoDNA withQuality(int q) {
        return new DinoDNA(this.species, Math.max(0, Math.min(100, q)), this.code, this.sex);
    }

    public DinoDNA withSex(int s) {
        return new DinoDNA(this.species, this.quality, this.code, s);
    }

    /** A random 30-letter A/C/G/T code (the original GeneticsHelper.randomGenetics). */
    public static String randomCode(RandomSource random) {
        StringBuilder b = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) b.append("ACGT".charAt(random.nextInt(4)));
        return b.toString();
    }

    /** Sequencing quality: the original (1..20) x 5 / 2, so 2 to 50 %. */
    public static int sequencedQuality(RandomSource random) {
        return Math.max(2, (random.nextInt(20) + 1) * 5 / 2);
    }

    // ------------------------------------------------------------------------------------------------ reading

    @Nullable
    public static DinoDNA of(ItemStack stack) {
        //#if MC >= 12005
        return stack.isEmpty() ? null : stack.get(ModDataComponents.DNA.get());
        //#else
        //$$ // before item data components (1.20.5): the same data in the stack's NBT
        //$$ net.minecraft.nbt.CompoundTag tag = stack.getTag();
        //$$ if (stack.isEmpty() || tag == null || !tag.contains(NBT_KEY)) return null;
        //$$ return CODEC.parse(net.minecraft.nbt.NbtOps.INSTANCE, tag.get(NBT_KEY)).result().orElse(null);
        //#endif
    }

    //#if MC < 12005
    //$$ /** Where the DNA is kept in an item's NBT before data components (1.20.5: the prehistoricreborn:dna component). */
    //$$ public static final String NBT_KEY = "prehistoricreborn:dna";
    //#endif

    public static ItemStack put(ItemStack stack, DinoDNA dna) {
        //#if MC >= 12005
        stack.set(ModDataComponents.DNA.get(), dna);
        //#else
        //$$ CODEC.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, dna).result().ifPresent(t -> stack.getOrCreateTag().put(NBT_KEY, t));
        //#endif
        return stack;
    }

    @Nullable
    public static ResourceLocation idOf(Entity entity) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
    }

    /** The species' display name ("Chicken", "Tyrannosaurus Rex"), or its id if no such entity is installed. */
    public static Component name(ResourceLocation id) {
        return BuiltInRegistries.ENTITY_TYPE.getOptional(id).map(EntityType::getDescription)
                .orElse(Component.literal(id.toString()));
    }

    public boolean isComplete() {
        return this.quality >= 100;
    }

    /** Tooltip lines, coloured like the original (green > 75, yellow > 50, gold > 25, red below). */
    public void addTooltip(List<Component> tooltip) {
        tooltip.add(Component.translatable("tooltip.prehistoricreborn.dna.species", name(this.species)).withStyle(ChatFormatting.DARK_AQUA));
        if (this.quality != NO_QUALITY) {
            ChatFormatting colour = this.quality > 75 ? ChatFormatting.GREEN : this.quality > 50 ? ChatFormatting.YELLOW
                    : this.quality > 25 ? ChatFormatting.GOLD : ChatFormatting.RED;
            tooltip.add(Component.translatable("tooltip.prehistoricreborn.dna.quality", this.quality).withStyle(colour));
        }
        if (this.sex != SEX_UNKNOWN) {
            tooltip.add(Component.translatable(this.sex == SEX_MALE ? "tooltip.prehistoricreborn.dna.male" : "tooltip.prehistoricreborn.dna.female")
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        if ("prehistoricreborn".equals(this.species.getNamespace())) {
            tooltip.add(Component.translatable("tooltip.prehistoricreborn.dna.reproduction."
                    + Reproduction.of(this.species).name().toLowerCase(java.util.Locale.ROOT)).withStyle(ChatFormatting.DARK_PURPLE));
        }
        if (!this.code.isEmpty()) {
            tooltip.add(Component.translatable("tooltip.prehistoricreborn.dna.code", formatCode(this.code)).withStyle(ChatFormatting.BLUE));
        }
    }

    /** "ACGT ACGT ..." in groups of five, like the original tooltip. */
    public static String formatCode(String code) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < code.length(); i++) {
            if (i > 0 && i % 5 == 0) b.append(' ');
            b.append(code.charAt(i));
        }
        return b.toString();
    }
}
