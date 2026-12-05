package dev.jensh.backtankupgrade;

import net.minecraft.world.Container;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.items.IItemHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Reads what an entity wears in Accessories and Curios slots, asking those mods directly. Sophisticated Backpacks has its
 * own lookup, but with a Curios compatibility layer installed over Accessories it reports nothing for the back slot.
 * Both mods are optional, so they are reached by reflection.
 */
final class AccessorySlots {
    private static final Logger LOG = LoggerFactory.getLogger("backtank_upgrade");
    private static Reader accessories = ModList.get().isLoaded("accessories") ? AccessorySlots::readAccessories : null;
    private static Reader curios = ModList.get().isLoaded("curios") ? AccessorySlots::readCurios : null;
    private static Method accessoriesGet, accessoriesContainers, accessoriesItems, curiosInventory, curiosEquipped;

    private interface Reader {
        void read(LivingEntity entity, Consumer<ItemStack> worn) throws Exception;
    }

    static void forEach(LivingEntity entity, Consumer<ItemStack> worn) {
        if (accessories != null) {
            try {
                accessories.read(entity, worn);
            } catch (Throwable error) {
                LOG.warn("Cannot read Accessories slots; backpacks worn there will not supply air", error);
                accessories = null;
            }
        }
        if (curios != null) {
            try {
                curios.read(entity, worn);
            } catch (Throwable error) {
                LOG.warn("Cannot read Curios slots; backpacks worn there will not supply air", error);
                curios = null;
            }
        }
    }

    private static void readAccessories(LivingEntity entity, Consumer<ItemStack> worn) throws Exception {
        if (accessoriesGet == null) {
            Class<?> capability = Class.forName("io.wispforest.accessories.api.AccessoriesCapability");
            accessoriesContainers = capability.getMethod("getContainers");
            accessoriesItems = Class.forName("io.wispforest.accessories.api.AccessoriesContainer").getMethod("getAccessories");
            accessoriesGet = capability.getMethod("get", LivingEntity.class);
        }
        Object capability = accessoriesGet.invoke(null, entity);
        if (capability == null) return;
        for (Object container : ((Map<?, ?>) accessoriesContainers.invoke(capability)).values()) {
            if (!(accessoriesItems.invoke(container) instanceof Container items)) continue;
            for (int slot = 0; slot < items.getContainerSize(); slot++) {
                ItemStack stack = items.getItem(slot);
                if (!stack.isEmpty()) worn.accept(stack);
            }
        }
    }

    private static void readCurios(LivingEntity entity, Consumer<ItemStack> worn) throws Exception {
        if (curiosInventory == null) {
            curiosEquipped = Class.forName("top.theillusivec4.curios.api.type.capability.ICuriosItemHandler").getMethod("getEquippedCurios");
            curiosInventory = Class.forName("top.theillusivec4.curios.api.CuriosApi").getMethod("getCuriosInventory", LivingEntity.class);
        }
        if (!(curiosInventory.invoke(null, entity) instanceof Optional<?> handler) || handler.isEmpty()) return;
        if (!(curiosEquipped.invoke(handler.get()) instanceof IItemHandler items)) return;
        for (int slot = 0; slot < items.getSlots(); slot++) {
            ItemStack stack = items.getStackInSlot(slot);
            if (!stack.isEmpty()) worn.accept(stack);
        }
    }

    private AccessorySlots() {
    }
}
