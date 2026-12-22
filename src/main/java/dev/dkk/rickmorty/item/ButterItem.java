package dev.dkk.rickmorty.item;

import net.minecraft.item.FoodComponent;
import net.minecraft.item.Item;

public class ButterItem extends Item {
    public ButterItem(Settings settings) { super(settings.food(new FoodComponent.Builder().hunger(3).saturationModifier(0.45F).build())); }
}
