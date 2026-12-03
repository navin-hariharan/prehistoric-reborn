package com.prehistoricreborn.entity.pet;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A small pet's feeding preferences: what it eats from your hand, how likely each food is to tame a wild one, how much
 * it heals, and which foods get a tamed pair breeding. Each species builds its own (see Oviraptor.DIET,
 * Compsognathus.DIET):
 * <pre>
 *   PetDiet.builder()
 *       .favourite(0.34F, 5.0F, Items.CHICKEN, Items.RABBIT)   // tames 1 in 3, heals 5, breeds
 *       .food(0.15F, 3.0F, Items.BEEF, Items.PORKCHOP)          // tames 1 in 7, heals 3
 *       .treat(2.0F, Items.ROTTEN_FLESH)                         // eaten (heals 2), never tames
 *       .build();
 * </pre>
 * A favourite is the breeding food, makes the pet happy (hearts), and is what Jade shows under "Likes".
 */
public final class PetDiet {

    /** One food: the chance (0..1) that a wild one fed it is tamed, the health it gives back, and whether it breeds. */
    public record Food(float tameChance, float heal, boolean favourite, boolean breeds) {
    }

    private final Map<Item, Food> foods;
    private final List<Item> favourites;

    private PetDiet(Map<Item, Food> foods, List<Item> favourites) {
        this.foods = foods;
        this.favourites = favourites;
    }

    public static Builder builder() {
        return new Builder();
    }

    /** What this stack is to the pet, or null if it doesn't eat it. */
    @Nullable
    public Food of(ItemStack stack) {
        return stack.isEmpty() ? null : this.foods.get(stack.getItem());
    }

    public boolean eats(ItemStack stack) {
        return this.of(stack) != null;
    }

    public boolean isFavourite(ItemStack stack) {
        Food f = this.of(stack);
        return f != null && f.favourite();
    }

    /** The favourite foods, in the order given (Jade's "Likes" line, the handbook). */
    public List<Item> favourites() {
        return this.favourites;
    }

    public static final class Builder {
        private final Map<Item, Food> foods = new LinkedHashMap<>();
        private final List<Item> favourites = new ArrayList<>();

        /** Its favourite foods: the best taming chance, a good heal, and they get a tamed pair breeding. */
        public Builder favourite(float tameChance, float heal, Item... items) {
            for (Item i : items) {
                this.foods.put(i, new Food(tameChance, heal, true, true));
                this.favourites.add(i);
            }
            return this;
        }

        /** Other foods it takes from your hand: they can tame it too (usually less often) and heal it. */
        public Builder food(float tameChance, float heal, Item... items) {
            for (Item i : items) this.foods.put(i, new Food(tameChance, heal, false, false));
            return this;
        }

        /** Eaten gladly (it heals), but it never tames a wild one. */
        public Builder treat(float heal, Item... items) {
            for (Item i : items) this.foods.put(i, new Food(0.0F, heal, false, false));
            return this;
        }

        public PetDiet build() {
            return new PetDiet(Collections.unmodifiableMap(new LinkedHashMap<>(this.foods)), List.copyOf(this.favourites));
        }
    }
}
