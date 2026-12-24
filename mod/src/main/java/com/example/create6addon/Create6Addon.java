package com.example.create6addon;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.material.Material;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.*;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

@Mod(Create6Addon.ID)
public class Create6Addon {
    public static final String ID = "create6addon";

    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);

    public static final ItemGroup TAB = new ItemGroup(ID) {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(CARDBOARD.get());
        }
    };

    public static final RegistryObject<Item> PULP = ITEMS.register("pulp", () -> new Item(props()));
    public static final RegistryObject<Item> CARDBOARD = ITEMS.register("cardboard", () -> new Item(props()));
    public static final RegistryObject<Item> SWORD = ITEMS.register("cardboard_sword",
            () -> new SwordItem(ItemTier.WOOD, 3, -2.4F, props()));
    public static final RegistryObject<Item> HELMET = armor("cardboard_helmet", EquipmentSlotType.HEAD);
    public static final RegistryObject<Item> CHESTPLATE = armor("cardboard_chestplate", EquipmentSlotType.CHEST);
    public static final RegistryObject<Item> LEGGINGS = armor("cardboard_leggings", EquipmentSlotType.LEGS);
    public static final RegistryObject<Item> BOOTS = armor("cardboard_boots", EquipmentSlotType.FEET);

    static {
        block("cardboard_block");
        block("bound_cardboard_block");
    }

    public Create6Addon() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private static Item.Properties props() {
        return new Item.Properties().tab(TAB);
    }

    private static RegistryObject<Item> armor(String name, EquipmentSlotType slot) {
        return ITEMS.register(name, () -> new ArmorItem(CardboardMaterial.INSTANCE, slot, props()));
    }

    private static void block(String name) {
        RegistryObject<Block> block = BLOCKS.register(name, () -> new Block(
                AbstractBlock.Properties.of(Material.WOOD).strength(1.0F).sound(SoundType.WOOD)));
        ITEMS.register(name, () -> new BlockItem(block.get(), props()));
    }

    // Картонный меч: не наносит урона, но сильно отбрасывает
    @SubscribeEvent
    public void onAttack(LivingAttackEvent event) {
        if (!(event.getSource().getDirectEntity() instanceof PlayerEntity)) return;
        PlayerEntity player = (PlayerEntity) event.getSource().getDirectEntity();
        if (player.getMainHandItem().getItem() != SWORD.get()) return;

        event.setCanceled(true);
        LivingEntity target = event.getEntityLiving();
        if (target.level.isClientSide) return;
        float yaw = player.yRot * ((float) Math.PI / 180F);
        target.knockback(1.5F, MathHelper.sin(yaw), -MathHelper.cos(yaw));
        target.hurtMarked = true;
    }

    // Полный комплект брони + присесть = невидимость
    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        PlayerEntity p = event.player;
        if (event.phase != TickEvent.Phase.END || p.level.isClientSide || !p.isCrouching()) return;
        if (p.getItemBySlot(EquipmentSlotType.HEAD).getItem() != HELMET.get()) return;
        if (p.getItemBySlot(EquipmentSlotType.CHEST).getItem() != CHESTPLATE.get()) return;
        if (p.getItemBySlot(EquipmentSlotType.LEGS).getItem() != LEGGINGS.get()) return;
        if (p.getItemBySlot(EquipmentSlotType.FEET).getItem() != BOOTS.get()) return;
        p.addEffect(new EffectInstance(Effects.INVISIBILITY, 10, 0, false, false));
    }

    @SubscribeEvent
    public void onFuel(FurnaceFuelBurnTimeEvent event) {
        if (event.getItemStack().getItem() == CARDBOARD.get()) event.setBurnTime(200);
    }

    private enum CardboardMaterial implements IArmorMaterial {
        INSTANCE;

        private static final int[] DURABILITY = {65, 75, 80, 55};
        private static final int[] DEFENSE = {1, 2, 3, 1};

        @Override
        public int getDurabilityForSlot(EquipmentSlotType slot) { return DURABILITY[slot.getIndex()]; }
        @Override
        public int getDefenseForSlot(EquipmentSlotType slot) { return DEFENSE[slot.getIndex()]; }
        @Override
        public int getEnchantmentValue() { return 4; }
        @Override
        public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_LEATHER; }
        @Override
        public Ingredient getRepairIngredient() { return Ingredient.of(CARDBOARD.get()); }
        @Override
        public String getName() { return ID + ":cardboard"; }
        @Override
        public float getToughness() { return 0.0F; }
        @Override
        public float getKnockbackResistance() { return 0.0F; }
    }
}
