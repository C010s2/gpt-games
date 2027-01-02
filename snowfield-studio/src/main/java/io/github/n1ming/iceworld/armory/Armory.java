package io.github.n1ming.iceworld.armory;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.function.Supplier;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** The palace workshops. All gameplay logic runs on the logical server. */
public final class Armory {
    private Armory() {}
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(net.minecraft.core.registries.BuiltInRegistries.ITEM, "ice_world");
    private static final DeferredRegister<ArmorMaterial> MATERIALS=DeferredRegister.create(net.minecraft.core.registries.BuiltInRegistries.ARMOR_MATERIAL,"ice_world");
    public static final List<Supplier<Item>> GEAR = build();

    private static List<Supplier<Item>> build() {
        List<Supplier<Item>> gear = new ArrayList<>();
        for (ForgeSet set : ForgeSet.values()) {
            gear.add(set.reagent);
            for (ArmorItem.Type type : ArmorItem.Type.values()) {
                if (type!=ArmorItem.Type.BODY) gear.add(ITEMS.register(set.id + "_" + type.getName(), () -> new Regalia(set,type)));
            }
        }
        gear.add(ITEMS.register("seismic_maul", Arms.Maul::new));
        gear.add(ITEMS.register("rime_cleaver", Arms.Cleaver::new));
        gear.add(ITEMS.register("dawn_saber", Arms.Saber::new));
        gear.add(ITEMS.register("corona_staff", () -> new Arms.Staff(ForgeSet.SUNSTEEL)));
        gear.add(ITEMS.register("aurora_glaive", Arms.Glaive::new));
        gear.add(ITEMS.register("cloud_staff", () -> new Arms.Staff(ForgeSet.BOREAL)));
        for (Relic.Spec spec : Relic.Spec.values()) {
            gear.add(ITEMS.register(spec.name().toLowerCase(java.util.Locale.ROOT), () -> new Relic(spec)));
        }
        return List.copyOf(gear);
    }

    public static void register(IEventBus bus) { MATERIALS.register(bus); ITEMS.register(bus); Flash.register(bus); }

    enum ForgeSet {
        // Values use equipment slot order (feet, legs, chest, head).
        CRAG("crag","crag_ingot",22,new int[]{3,5,7,2},1f,.12f,10,Rarity.UNCOMMON,() -> SoundEvents.ARMOR_EQUIP_IRON),
        SUNSTEEL("sunsteel","sunsteel_ingot",27,new int[]{2,6,7,3},1.5f,.04f,21,Rarity.RARE,() -> SoundEvents.ARMOR_EQUIP_GOLD),
        BOREAL("boreal","boreal_gem",33,new int[]{3,6,7,3},2f,0f,16,Rarity.RARE,() -> SoundEvents.ARMOR_EQUIP_DIAMOND),
        EMBER("ember","ember_ingot",34,new int[]{3,6,8,3},2.5f,.05f,14,Rarity.RARE,() -> SoundEvents.ARMOR_EQUIP_NETHERITE),
        LUNAR("lunar","lunar_prism",31,new int[]{3,6,8,2},2f,.02f,22,Rarity.RARE,() -> SoundEvents.ARMOR_EQUIP_DIAMOND);

        private static final int[] DURABILITY={13,15,16,11};
        final String id;
        final Supplier<Item> reagent;
        final Rarity rarity;
        private final int multiplier;
        private final int[] defense;
        private final int enchantment;
        private final float toughness, knockback;
        final net.minecraft.core.Holder<ArmorMaterial> material;

        ForgeSet(String id, String item, int multiplier, int[] defense, float toughness, float knockback,
                 int enchantment, Rarity rarity, Supplier<net.minecraft.core.Holder<SoundEvent>> equip) {
            this.id=id;
            this.multiplier=multiplier;
            this.defense=defense;
            this.toughness=toughness;
            this.knockback=knockback;
            this.enchantment=enchantment;
            this.rarity=rarity;
            this.material=MATERIALS.register(id,()-> {
                var map=new java.util.EnumMap<ArmorItem.Type,Integer>(ArmorItem.Type.class);
                for(var slot:ArmorItem.Type.values())if(slot!=ArmorItem.Type.BODY) map.put(slot,getDefenseForType(slot));
                return new ArmorMaterial(map,enchantment,equip.get(),this::getRepairIngredient,
                    List.of(new ArmorMaterial.Layer(io.github.n1ming.iceworld.IceWorld.id(id))),toughness,knockback);
            });
            this.reagent=ITEMS.register(item, () -> new Item(new Item.Properties().rarity(rarity)));
        }

        public String getName(){return "ice_world:"+id;}
        public int getDefenseForType(ArmorItem.Type type){return defense[type.getSlot().getIndex()];}
        public int getDurabilityForType(ArmorItem.Type type){return multiplier*DURABILITY[type.getSlot().getIndex()];}
        public int getEnchantmentValue(){return enchantment;}
        public float getToughness(){return toughness;}
        public float getKnockbackResistance(){return knockback;}

        public Ingredient getRepairIngredient(){return Ingredient.of(reagent.get());}
    }

    static final class Regalia extends ArmorItem {
        final ForgeSet set;
        Regalia(ForgeSet set,Type type){super(set.material,type,new Properties().durability(set.getDurabilityForType(type)).rarity(set.rarity));this.set=set;}

        @Override public void initializeClient(Consumer<IClientItemExtensions> consumer) {
            consumer.accept(new RegaliaModel());
        }

        @Override public void appendHoverText(ItemStack stack, net.minecraft.world.item.Item.TooltipContext level, List<Component> lines, TooltipFlag flag) {
            lines.add(Component.translatable("armor.ice_world."+(set).id)
                    .withStyle(ChatFormatting.AQUA));
        }

        @Override public void inventoryTick(ItemStack stack, Level level, Entity holder, int slot, boolean selected) {
            super.inventoryTick(stack,level,holder,slot,selected);
            if (level.isClientSide || getType()!=Type.CHESTPLATE || !(holder instanceof Player player)
                    || holder.tickCount%20!=0 || player.getItemBySlot(EquipmentSlot.CHEST)!=stack) return;
            for (Type required : Type.values()) {
                if(required==Type.BODY)continue;
                Item equipped=player.getItemBySlot(required.getSlot()).getItem();
                if (!(equipped instanceof Regalia part) || part.getType()!=required || part.getMaterial()!=getMaterial()) return;
            }
            switch (set) {
                case CRAG -> refresh(player,MobEffects.DAMAGE_RESISTANCE);
                case SUNSTEEL -> refresh(player,MobEffects.DAMAGE_BOOST);
                case EMBER -> {
                    refresh(player,MobEffects.FIRE_RESISTANCE);
                    refresh(player,MobEffects.DIG_SPEED);
                }
                case LUNAR -> {
                    refresh(player,MobEffects.WATER_BREATHING);
                    if (player.getHealth() < player.getMaxHealth()*.5f && player.tickCount%60==0) player.heal(1);
                }
                case BOREAL -> {
                    refresh(player,MobEffects.MOVEMENT_SPEED);
                    refresh(player,MobEffects.SLOW_FALLING);
                }
            }
        }

        private static void refresh(Player player, net.minecraft.core.Holder<MobEffect> effect) {
            player.addEffect(new MobEffectInstance(effect, 45, 0, true, false, false));
        }
    }
}
