package com.ghostchu.quickshop.api.shop.display;

import com.ghostchu.quickshop.api.shop.Shop;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.OptionalLong;
import java.util.UUID;

/**
 * Provides stable identification APIs for QuickShop display items.
 */
public interface ShopDisplayRegistry {

  /**
   * Gets the PDC key that marks an ItemStack as a QuickShop virtual display item.
   * <p>
   * 中文说明：这个 Key 会被写入虚拟悬浮掉落物数据包里的 ItemStack。
   * 其他插件如果只能从实体 metadata 里拿到 ItemStack，可以通过这个 Key 判断它是否属于 QuickShop。
   *
   * @return the marker key for virtual display item stacks
   */
  @NotNull
  NamespacedKey getVirtualDisplayItemMarkerKey();

  /**
   * Checks whether an ItemStack is marked as a QuickShop virtual display item.
   * <p>
   * 中文说明：该方法只检查 QuickShop 写入的展示物标记，不代表这个物品来自真实世界掉落物。
   *
   * @param itemStack the ItemStack to check
   *
   * @return true if the stack is a QuickShop virtual display stack
   */
  boolean isVirtualDisplayItemStack(@Nullable ItemStack itemStack);

  /**
   * Checks whether an entity id belongs to a QuickShop virtual display item.
   * <p>
   * 中文说明：QuickShop 的虚拟悬浮掉落物没有真实 Bukkit Entity，因此外部插件应通过该方法识别。
   *
   * @param entityId the client-side entity id from the spawn or metadata packet
   *
   * @return true if the id belongs to a QuickShop virtual display item
   */
  boolean isVirtualDisplayEntity(int entityId);

  /**
   * Checks whether an entity id and UUID pair belongs to a QuickShop virtual display item.
   * <p>
   * 中文说明：该方法会同时校验实体 ID 是否在 QuickShop 当前虚拟展示注册表中，
   * 以及 UUID 是否符合 QuickShop 虚拟展示物的稳定生成规则，适合发包插件在 AddEntity 阶段调用。
   *
   * @param entityId the client-side entity id from the spawn packet
   * @param uuid     the client-side entity UUID from the spawn packet
   *
   * @return true if both id and UUID match a QuickShop virtual display item
   */
  boolean isVirtualDisplayEntity(int entityId, @Nullable UUID uuid);

  /**
   * Gets the expected UUID for a QuickShop virtual display entity id.
   * <p>
   * 中文说明：QuickShop 虚拟展示物使用固定规则生成 UUID，外部插件可用它和 AddEntity 包里的 UUID 比对。
   *
   * @param entityId the client-side entity id
   *
   * @return the expected UUID for this virtual display entity id
   */
  @NotNull
  UUID getVirtualDisplayEntityUUID(int entityId);

  /**
   * Gets the shop id for a QuickShop virtual display entity id.
   *
   * @param entityId the client-side entity id
   *
   * @return the shop id, or empty if the id is not a QuickShop virtual display item
   */
  @NotNull
  OptionalLong getShopIdByVirtualDisplayEntityId(int entityId);

  /**
   * Gets the shop for a QuickShop virtual display entity id.
   *
   * @param entityId the client-side entity id
   *
   * @return the shop, or empty if the id is not a QuickShop virtual display item
   */
  @NotNull
  Optional<Shop> getShopByVirtualDisplayEntityId(int entityId);
}
