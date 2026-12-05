package com.prehistoricreborn.command;

import net.minecraft.commands.CommandBuildContext;
import com.prehistoricreborn.platform.event.CommonEvents;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.prehistoricreborn.genetics.DinoDNA;
import com.prehistoricreborn.genetics.HybridFormulas;
import com.prehistoricreborn.registry.ModItems;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.stream.Stream;

/**
 * Operator commands (permission level 2: ops, or single player with cheats on) to get DNA without the syringe:
 * <ul>
 *   <li>{@code /prehistoricreborn dna <creature> [quality]} - a Storage Disc with that creature's DNA (100 % unless a
 *       quality is given);</li>
 *   <li>{@code /prehistoricreborn formula <dinosaur>} - one 100 % disc of every creature in the dinosaur's formula,
 *       ready for the Hybridizer.</li>
 * </ul>
 */
public final class DnaCommand {
    private static final SimpleCommandExceptionType UNKNOWN = new SimpleCommandExceptionType(Component.translatable("commands.prehistoricreborn.unknown"));
    private static final SimpleCommandExceptionType NO_FORMULA = new SimpleCommandExceptionType(Component.translatable("commands.prehistoricreborn.no_formula"));

    public static void register() {
        CommonEvents.COMMANDS.register(DnaCommand::onRegister);
    }

    private static void onRegister(CommandDispatcher<CommandSourceStack> d, CommandBuildContext context, Commands.CommandSelection selection) {
        d.register(Commands.literal("prehistoricreborn")
                .requires(src -> src.hasPermission(2))
                .then(Commands.literal("dna")
                        .then(Commands.argument("creature", ResourceLocationArgument.id())
                                .suggests((ctx, b) -> SharedSuggestionProvider.suggestResource(creatures(), b))
                                .executes(ctx -> giveDna(ctx, 100))
                                .then(Commands.argument("quality", IntegerArgumentType.integer(0, 100))
                                        .executes(ctx -> giveDna(ctx, IntegerArgumentType.getInteger(ctx, "quality"))))))
                .then(Commands.literal("formula")
                        .then(Commands.argument("dinosaur", ResourceLocationArgument.id())
                                .suggests((ctx, b) -> SharedSuggestionProvider.suggestResource(HybridFormulas.ALL.stream().map(HybridFormulas.Formula::result), b))
                                .executes(DnaCommand::giveFormula))));
    }

    /** The creatures offered as suggestions: every mob (animals, monsters, water and cave creatures); any entity id works. */
    private static Stream<ResourceLocation> creatures() {
        return BuiltInRegistries.ENTITY_TYPE.keySet().stream()
                .filter(id -> BuiltInRegistries.ENTITY_TYPE.get(id).getCategory() != net.minecraft.world.entity.MobCategory.MISC);
    }

    private static ItemStack disc(ResourceLocation species, int quality, CommandSourceStack src) {
        return DinoDNA.put(new ItemStack(ModItems.STORAGE_DISC.get()),
                DinoDNA.sample(species, DinoDNA.randomCode(src.getLevel().getRandom())).withQuality(quality));
    }

    private static void give(ServerPlayer player, ItemStack stack) {
        if (!player.getInventory().add(stack)) player.drop(stack, false);
    }

    private static int giveDna(CommandContext<CommandSourceStack> ctx, int quality) throws CommandSyntaxException {
        ResourceLocation species = ResourceLocationArgument.getId(ctx, "creature");
        if (!BuiltInRegistries.ENTITY_TYPE.containsKey(species)) throw UNKNOWN.create();
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        give(player, disc(species, quality, ctx.getSource()));
        ctx.getSource().sendSuccess(() -> Component.translatable("commands.prehistoricreborn.dna", DinoDNA.name(species), quality), false);
        return 1;
    }

    private static int giveFormula(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ResourceLocation dinosaur = ResourceLocationArgument.getId(ctx, "dinosaur");
        HybridFormulas.Formula f = HybridFormulas.forResult(dinosaur);
        if (f == null) throw NO_FORMULA.create();
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        for (ResourceLocation p : f.parents()) give(player, disc(p, 100, ctx.getSource()));
        ctx.getSource().sendSuccess(() -> Component.translatable("commands.prehistoricreborn.formula", DinoDNA.name(dinosaur), f.parents().size()), false);
        return f.parents().size();
    }

    private DnaCommand() {}
}
