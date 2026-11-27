package noppes.npcs.mixin.network.syncher;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.List;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import javax.annotation.Nullable;

import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.DataItem;
import noppes.npcs.client.ISynchedEntityData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value = SynchedEntityData.class, priority = 498)
public class SynchedEntityDataMixin implements ISynchedEntityData {

   // 26.3: the items are an array and no longer locked
   @Final @Shadow private SynchedEntityData.DataItem<?>[] itemsById;

   @Nullable
   @SuppressWarnings("unchecked")
   public <T> List<DataItem<T>> cnpcs$getAll() {
      List<DataItem<T>> list = null;
      for (SynchedEntityData.DataItem<?> item : itemsById) {
         if (item == null) { continue; }
         DataItem<T> dataitem = (DataItem<T>) item;
         if (list == null) { list = Lists.newArrayList(); }
         list.add(new DataItem<>(dataitem.getAccessor(), (T) dataitem.value()));
      }
      return list;
   }

}
