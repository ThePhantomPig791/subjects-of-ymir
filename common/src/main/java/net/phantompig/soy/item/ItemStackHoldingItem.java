package net.phantompig.soy.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.threetag.palladium.util.PlayerUtil;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

public abstract class ItemStackHoldingItem extends Item {
    public final Predicate<ItemStack> canHold;
    public final SoundEvent insertSound;

    public ItemStackHoldingItem(Predicate<ItemStack> canHold, SoundEvent insertSound, Properties properties) {
        super(properties);
        this.canHold = canHold;
        this.insertSound = insertSound;
    }

    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack itemStack = player.getItemInHand(usedHand);
        ItemStack otherStack = player.getItemInHand(usedHand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (this.canAcceptInsert(itemStack, otherStack, player)) {
            if (this.canHold.test(otherStack)) {
                this.insertStack(itemStack, otherStack, player);
                return InteractionResultHolder.consume(itemStack);
            }
        }
        return super.use(level, player, usedHand);
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack other, Slot slot, ClickAction action, Player player, SlotAccess access) {
        if (action == ClickAction.SECONDARY) {
            ItemStack storedCartridge = getStack(stack);
            if (other.isEmpty() || ItemEntity.areMergable(storedCartridge, other)) {
                if (!storedCartridge.isEmpty()) {
                    access.set(ItemEntity.merge(storedCartridge, other, storedCartridge.getCount() + other.getCount()));
                    this.setStack(stack, ItemStack.EMPTY);
                    playInsertSound(player, 1.2f);
                    return true;
                }
            } else {
                if (this.canHold.test(other) && canAcceptInsert(stack, other, player)) {
                    insertStack(stack, other, player);
                    return true;
                }
            }
        }
        return false;
    }

    public boolean canAcceptInsert(ItemStack stack, ItemStack other, @Nullable Player player) {
        return getStack(stack).isEmpty() || ItemEntity.areMergable(getStack(stack), other);
    }

    private void insertStack(ItemStack containerStack, ItemStack insertedStack, Player player) {
        this.setStack(containerStack, ItemEntity.merge(insertedStack.copyWithCount(1), getStack(containerStack), 1 + getStack(containerStack).getCount()));
        insertedStack.shrink(1);
        playInsertSound(player, 1.6f);
    }

    public ItemStack getStack(ItemStack stack) {
        return stack.getOrCreateTagElement("HeldItemStack").isEmpty() ? ItemStack.EMPTY : ItemStack.of(stack.getTagElement("HeldItemStack"));
    }
    public void setStack(ItemStack stack, ItemStack toHold) {
        stack.getOrCreateTag().put("HeldItemStack", toHold.save(new CompoundTag()));
    }

    public void playInsertSound(Player player, float pitch) {
        player.playSound(this.insertSound,0.6f, pitch);
    }

    @Override
    public void onDestroyed(ItemEntity entity) {
        super.onDestroyed(entity);
        ItemEntity containedEntity = new ItemEntity(entity.level(), entity.getX(), entity.getY(), entity.getZ(), this.getStack(entity.getItem()), 0.3 * (Math.random() - 0.5), 0.2, 0.3 * (Math.random() - 0.5));
        entity.level().addFreshEntity(containedEntity);
        PlayerUtil.playSoundToAll(entity.level(), entity.getX(), entity.getY(), entity.getZ(), 16, SoundEvents.ITEM_BREAK, SoundSource.PLAYERS, 1, 1.2f);
    }
}
