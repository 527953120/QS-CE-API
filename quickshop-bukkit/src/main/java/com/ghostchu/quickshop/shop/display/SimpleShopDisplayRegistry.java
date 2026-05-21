package com.ghostchu.quickshop.shop.display;

import com.ghostchu.quickshop.QuickShop;
import com.ghostchu.quickshop.api.shop.Shop;
import com.ghostchu.quickshop.api.shop.display.ShopDisplayRegistry;
import com.ghostchu.quickshop.shop.display.virtual.VirtualDisplayItemManager;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.UUID;

public final class SimpleShopDisplayRegistry implements ShopDisplayRegistry {

  public static final String VIRTUAL_DISPLAY_ITEM_MARKER_KEY = "virtual_display_item";

  private final QuickShop plugin;
  private final NamespacedKey virtualDisplayItemMarkerKey;

  public SimpleShopDisplayRegistry(@NotNull final QuickShop plugin) {

    this.plugin = plugin;
    this.virtualDisplayItemMarkerKey = new NamespacedKey(plugin.getJavaPlugin(), VIRTUAL_DISPLAY_ITEM_MARKER_KEY);
  }

  @Override
  public @NotNull NamespacedKey getVirtualDisplayItemMarkerKey() {

    return virtualDisplayItemMarkerKey;
  }

  @Override
  public boolean isVirtualDisplayItemStack(@Nullable final ItemStack itemStack) {

    if(itemStack == null || !itemStack.hasItemMeta()) {
      return false;
    }
    final ItemMeta itemMeta = itemStack.getItemMeta();
    if(itemMeta == null) {
      return false;
    }
    return itemMeta.getPersistentDataContainer().has(virtualDisplayItemMarkerKey, PersistentDataType.BYTE);
  }

  @Override
  public boolean isVirtualDisplayEntity(final int entityId) {

    return getShopIdByVirtualDisplayEntityId(entityId).isPresent();
  }

  @Override
  public boolean isVirtualDisplayEntity(final int entityId, @Nullable final UUID uuid) {

    if(uuid == null || !getVirtualDisplayEntityUUID(entityId).equals(uuid)) {
      return false;
    }
    return isVirtualDisplayEntity(entityId);
  }

  @Override
  public @NotNull UUID getVirtualDisplayEntityUUID(final int entityId) {

    return UUID.nameUUIDFromBytes(("SHOP:" + entityId).getBytes(StandardCharsets.UTF_8));
  }

  @Override
  public @NotNull OptionalLong getShopIdByVirtualDisplayEntityId(final int entityId) {

    final VirtualDisplayItemManager manager = plugin.getVirtualDisplayItemManager();
    if(manager == null) {
      return OptionalLong.empty();
    }
    final Long shopId = manager.getShopIdByEntityId(entityId);
    if(shopId == null) {
      return OptionalLong.empty();
    }
    return OptionalLong.of(shopId);
  }

  @Override
  public @NotNull Optional<Shop> getShopByVirtualDisplayEntityId(final int entityId) {

    final OptionalLong shopId = getShopIdByVirtualDisplayEntityId(entityId);
    if(shopId.isEmpty()) {
      return Optional.empty();
    }
    return Optional.ofNullable(plugin.getShopManager().getShop(shopId.getAsLong()));
  }

  /**
   * 给虚拟悬浮展示物的 ItemStack 写入稳定标记。
   * <p>
   * 这个 ItemStack 只会进入展示物的实体 metadata 数据包，不会作为真实掉落物进入世界。
   * CraftEngine 等发包插件可以在读取 ITEM metadata 时用该标记跳过自己的掉落物名称显示逻辑。
   *
   * @param itemStack display item stack
   *
   * @return marked item stack
   */
  @NotNull
  public ItemStack markVirtualDisplayItemStack(@NotNull final ItemStack itemStack) {

    final ItemStack cloned = itemStack.clone();
    ItemMeta itemMeta = cloned.getItemMeta();
    if(itemMeta == null) {
      itemMeta = plugin.getJavaPlugin().getServer().getItemFactory().getItemMeta(cloned.getType());
    }
    if(itemMeta == null) {
      return cloned;
    }
    itemMeta.getPersistentDataContainer().set(virtualDisplayItemMarkerKey, PersistentDataType.BYTE, (byte)1);
    cloned.setItemMeta(itemMeta);
    return cloned;
  }
}
