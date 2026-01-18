package me.archfan;

import javax.annotation.Nonnull;
import com.hypixel.hytale.component.Archetype;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.EntityEventSystem;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.event.events.ecs.PlaceBlockEvent;
import com.hypixel.hytale.server.core.inventory.Inventory;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.modules.entity.player.PlayerInput;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

public class PlaceBlockListenerSystem extends EntityEventSystem<EntityStore, PlaceBlockEvent> {
  PlaceBlockListenerSystem() {
    super(PlaceBlockEvent.class);
  }

  @Override
  public Query<EntityStore> getQuery() {
    return Archetype.of(PlayerInput.getComponentType());
  }

  @Override
  public void handle(int entityId, @Nonnull ArchetypeChunk<EntityStore> chunk,
      @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer,
      @Nonnull PlaceBlockEvent event) {
    Ref<EntityStore> ref = chunk.getReferenceTo(entityId);
    Player player = store.getComponent(ref, Player.getComponentType());
    if (player == null) {
      return;
    }

    Inventory inv = player.getInventory();

    ItemStack inHand = inv.getActiveHotbarItem();
    if (inHand == null || inHand.isEmpty()) {
      return;
    }

    ItemStack used = event.getItemInHand();
    if (used == null || used.isEmpty()) {
      return;
    }
    if (!ItemStack.isSameItemType(inHand, used) || inHand.getQuantity() > 1) {
      return;
    }

    int hotbarSlot = inv.getActiveHotbarSlot(); // byte -> int
    ItemContainer storage = inv.getStorage();

    int maxStack = used.getItem().getMaxStack();
    int needed = maxStack - inHand.getQuantity();
    if (needed <= 0) {
      return;
    }

    for (short i = 0; i < storage.getCapacity(); i++) {
      ItemStack stack = storage.getItemStack(i);
      if (stack == null || stack.isEmpty() || !ItemStack.isSameItemType(stack, used)) {
        continue;
      }

      int amount = Math.min(stack.getQuantity(), needed);
      inv.moveItem(Inventory.STORAGE_SECTION_ID, i, amount, Inventory.HOTBAR_SECTION_ID,
          hotbarSlot);
      break;
    }
  }
}
