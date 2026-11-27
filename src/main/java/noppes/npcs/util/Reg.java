package noppes.npcs.util;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.function.Supplier;

/**
 * 26.3 needs a block's or item's registry id in its Properties before it is constructed. Custom NPCs builds its
 * Properties inside the constructors (and from custom_blocks.js / custom_items.js), so registration sets the id
 * here first and {@link #blockProps()} / {@link #itemProps()} pick it up.
 */
public final class Reg {

   private static ResourceKey<?> pending;

   private Reg() { }

   /** Constructs the object with its id pending, then registers it under that id in the event's registry. */
   @SuppressWarnings({ "unchecked", "rawtypes" })
   public static <T> T register(RegisterEvent event, Object name, Supplier<T> factory) {
      Identifier id = name instanceof Identifier i ? i : Identifier.parse(name.toString());
      ResourceKey<? extends Registry<?>> registry = event.getRegistryKey();
      ResourceKey<?> previous = pending;
      pending = ResourceKey.create((ResourceKey) registry, id);
      try {
         T object = factory.get();
         event.register((ResourceKey) registry, id, () -> object);
         return object;
      }
      finally { pending = previous; }
   }

   /** Runs factory with id pending for registry, for objects registered elsewhere (DeferredRegister). */
   @SuppressWarnings({ "unchecked", "rawtypes" })
   public static <T> T withId(ResourceKey<? extends Registry<?>> registry, Identifier id, Supplier<T> factory) {
      ResourceKey<?> previous = pending;
      pending = ResourceKey.create((ResourceKey) registry, id);
      try { return factory.get(); }
      finally { pending = previous; }
   }

   @SuppressWarnings("unchecked")
   public static BlockBehaviour.Properties blockProps() {
      BlockBehaviour.Properties properties = BlockBehaviour.Properties.of();
      if (pending != null && pending.isFor(Registries.BLOCK)) { properties.setId((ResourceKey<Block>) pending); }
      return properties;
   }

   /** 1.20 Properties.copy(block): every property of block, with the pending id. */
   @SuppressWarnings("unchecked")
   public static BlockBehaviour.Properties blockPropsFrom(BlockBehaviour block) {
      BlockBehaviour.Properties properties = BlockBehaviour.Properties.ofFullCopy(block);
      // the copied map color may read the source's own block states (26.3 barriers: waterlogged), which the new
      // block doesn't have; keep the source's default color instead
      properties.mapColor(block.defaultMapColor());
      if (pending != null && pending.isFor(Registries.BLOCK)) { properties.setId((ResourceKey<Block>) pending); }
      return properties;
   }

   @SuppressWarnings("unchecked")
   public static Item.Properties itemProps() {
      Item.Properties properties = new Item.Properties();
      if (pending != null && pending.isFor(Registries.ITEM)) { properties.setId((ResourceKey<Item>) pending); }
      return properties;
   }

   /** Sets id pending for registry until {@link #end}; for code that builds several Properties before registering. */
   @SuppressWarnings({ "unchecked", "rawtypes" })
   public static ResourceKey<?> begin(ResourceKey<? extends Registry<?>> registry, Identifier id) {
      ResourceKey<?> previous = pending;
      pending = ResourceKey.create((ResourceKey) registry, id);
      return previous;
   }

   public static void end(ResourceKey<?> previous) { pending = previous; }

   /** The id being registered, or null. */
   public static Identifier pendingId() { return pending == null ? null : pending.identifier(); }

}
