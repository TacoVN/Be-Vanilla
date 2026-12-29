package com.bevanilla.gui;

import java.util.UUID;
import java.util.function.IntFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Util;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import org.jspecify.annotations.Nullable;

public final class StoragePreview {
	private static final int CONTAINER_SLOTS = 27;
	private static final int COLUMNS = 9;
	private static final long SINGLEPLAYER_REFRESH_INTERVAL_MS = 100L;

	private static final Identifier CONTAINER_TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/shulker_box.png");
	private static final int PANEL_WIDTH = 176;
	private static final int TOP_HEIGHT = 17;
	private static final int TOP_AND_GRID_HEIGHT = 71;
	private static final int BOTTOM_HEIGHT = 7;
	private static final int PANEL_HEIGHT = TOP_AND_GRID_HEIGHT + BOTTOM_HEIGHT;
	private static final int BORDER = 7;
	private static final int SLOT_SIZE = 18;
	private static final int MARGIN = 4;

	private static final int DEFAULT_SHULKER_TINT = 0xFFA87CA8;
	private static final int ENDER_CHEST_TINT = 0xFF3E6366;
	private static final int DARK_TEXT_COLOR = 0xFF404040;
	private static final int LIGHT_TEXT_COLOR = 0xFFF2F2F2;

	private record PendingPreview(Component title, int tintColor, NonNullList<ItemStack> items, int mouseX, int mouseY) {
	}

	private static volatile @Nullable NonNullList<ItemStack> enderChestSnapshot;
	private static volatile @Nullable ClientPacketListener lastConnection;
	private static volatile boolean singleplayerRefreshPending;
	private static long lastSingleplayerRefreshMs;
	private static @Nullable ItemContainerContents lastShulkerContents;
	private static @Nullable NonNullList<ItemStack> lastShulkerItems;
	private static @Nullable PendingPreview pendingPreview;

	private StoragePreview() {
	}

	public static void clear() {
		pendingPreview = null;
	}

	public static void onClose(Minecraft minecraft, AbstractContainerScreen<?> screen) {
		resetIfConnectionChanged(minecraft);
		if (screen instanceof ContainerScreen containerScreen && isEnderChestScreen(containerScreen)) {
			copyOpenEnderChest(containerScreen);
		}
		lastShulkerContents = null;
		lastShulkerItems = null;
		clear();
	}

	public static boolean tryCapture(Minecraft minecraft, ItemStack stack, int mouseX, int mouseY) {
		if (stack.isEmpty()) {
			return false;
		}

		if (stack.is(Items.ENDER_CHEST)) {
			NonNullList<ItemStack> items = getEnderChestItems(minecraft);
			if (items == null) {
				return false;
			}
			pendingPreview = new PendingPreview(stack.getHoverName(), ENDER_CHEST_TINT, items, mouseX, mouseY);
			return true;
		}

		if (stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof ShulkerBoxBlock shulker) {
			NonNullList<ItemStack> items = getShulkerItems(stack.get(DataComponents.CONTAINER));
			if (items == null) {
				return false;
			}
			pendingPreview = new PendingPreview(stack.getHoverName(), shulkerTint(shulker.getColor()), items, mouseX, mouseY);
			return true;
		}

		return false;
	}

	public static void render(GuiGraphicsExtractor graphics, Font font) {
		PendingPreview pending = pendingPreview;
		pendingPreview = null;
		if (pending == null) {
			return;
		}

		int x = pending.mouseX() + 12;
		if (x + PANEL_WIDTH > graphics.guiWidth() - MARGIN) {
			x = pending.mouseX() - 12 - PANEL_WIDTH;
		}
		x = Math.clamp(x, MARGIN, Math.max(MARGIN, graphics.guiWidth() - PANEL_WIDTH - MARGIN));
		int y = Math.clamp(pending.mouseY() - 12, MARGIN, Math.max(MARGIN, graphics.guiHeight() - PANEL_HEIGHT - MARGIN));

		int tintColor = pending.tintColor();
		graphics.nextStratum();
		graphics.blit(GuiPipeline.TEXTURED, CONTAINER_TEXTURE, x, y, 0.0F, 0.0F, PANEL_WIDTH, TOP_AND_GRID_HEIGHT, 256, 256, tintColor);
		graphics.blit(GuiPipeline.TEXTURED, CONTAINER_TEXTURE, x, y + TOP_AND_GRID_HEIGHT, 0.0F, 159.0F, PANEL_WIDTH, BOTTOM_HEIGHT, 256, 256, tintColor);

		graphics.enableScissor(x + 8, y + 4, x + PANEL_WIDTH - 8, y + TOP_HEIGHT);
		graphics.text(font, pending.title(), x + 8, y + 6, textColorForTint(tintColor), false);
		graphics.disableScissor();

		int gridX = x + BORDER;
		int gridY = y + TOP_HEIGHT;
		NonNullList<ItemStack> items = pending.items();
		for (int i = 0; i < items.size(); i++) {
			ItemStack stack = items.get(i);
			if (!stack.isEmpty()) {
				int slotX = gridX + (i % COLUMNS) * SLOT_SIZE + 1;
				int slotY = gridY + (i / COLUMNS) * SLOT_SIZE + 1;
				graphics.item(stack, slotX, slotY);
				graphics.itemDecorations(font, stack, slotX, slotY);
			}
		}
	}

	private static @Nullable NonNullList<ItemStack> getShulkerItems(@Nullable ItemContainerContents contents) {
		if (contents == null || contents.size() == 0) {
			return null;
		}
		if (contents == lastShulkerContents) {
			return lastShulkerItems;
		}
		NonNullList<ItemStack> items = NonNullList.withSize(CONTAINER_SLOTS, ItemStack.EMPTY);
		contents.copyInto(items);
		boolean anyItem = false;
		for (int i = 0; i < CONTAINER_SLOTS; i++) {
			if (!items.get(i).isEmpty()) {
				anyItem = true;
				break;
			}
		}
		lastShulkerContents = contents;
		lastShulkerItems = anyItem ? items : null;
		return lastShulkerItems;
	}

	private static @Nullable NonNullList<ItemStack> getEnderChestItems(Minecraft minecraft) {
		resetIfConnectionChanged(minecraft);

		if (minecraft.gui.screen() instanceof ContainerScreen containerScreen
			&& isEnderChestScreen(containerScreen)) {
			copyOpenEnderChest(containerScreen);
			return enderChestSnapshot;
		}

		IntegratedServer server = minecraft.getSingleplayerServer();
		if (server != null && server.isRunning() && minecraft.player != null) {
			requestSingleplayerRefresh(server, minecraft.player.getUUID(), lastConnection);
		}

		return enderChestSnapshot;
	}

	private static void requestSingleplayerRefresh(
		IntegratedServer server,
		UUID playerId,
		@Nullable ClientPacketListener expectedConnection
	) {
		long now = Util.getMillis();
		if (singleplayerRefreshPending
			|| (lastSingleplayerRefreshMs != 0L && now - lastSingleplayerRefreshMs < SINGLEPLAYER_REFRESH_INTERVAL_MS)) {
			return;
		}
		singleplayerRefreshPending = true;
		lastSingleplayerRefreshMs = now;
		server.execute(() -> {
			try {
				if (lastConnection != expectedConnection || server.getPlayerList() == null) {
					return;
				}
				ServerPlayer serverPlayer = server.getPlayerList().getPlayer(playerId);
				if (serverPlayer == null) {
					return;
				}
				PlayerEnderChestContainer inventory = serverPlayer.getEnderChestInventory();
				NonNullList<ItemStack> snapshot = snapshotSlots(inventory.getContainerSize(), inventory::getItem);
				if (lastConnection == expectedConnection) {
					enderChestSnapshot = snapshot;
				}
			} finally {
				singleplayerRefreshPending = false;
			}
		});
	}

	private static @Nullable NonNullList<ItemStack> snapshotSlots(int slotCount, IntFunction<ItemStack> slotGetter) {
		int limit = Math.min(CONTAINER_SLOTS, slotCount);
		boolean anyItem = false;
		for (int i = 0; i < limit; i++) {
			if (!slotGetter.apply(i).isEmpty()) {
				anyItem = true;
				break;
			}
		}
		if (!anyItem) {
			return null;
		}
		NonNullList<ItemStack> items = NonNullList.withSize(CONTAINER_SLOTS, ItemStack.EMPTY);
		for (int i = 0; i < limit; i++) {
			items.set(i, slotGetter.apply(i).copy());
		}
		return items;
	}

	private static void resetIfConnectionChanged(Minecraft minecraft) {
		ClientPacketListener connection = minecraft.getConnection();
		if (connection != lastConnection) {
			lastConnection = connection;
			enderChestSnapshot = null;
			lastShulkerContents = null;
			lastShulkerItems = null;
			lastSingleplayerRefreshMs = 0L;
			singleplayerRefreshPending = false;
			clear();
		}
	}

	private static boolean isEnderChestScreen(ContainerScreen screen) {
		return screen.getMenu().getRowCount() == 3
			&& screen.getTitle().getContents() instanceof TranslatableContents translatable
			&& "container.enderchest".equals(translatable.getKey());
	}

	private static void copyOpenEnderChest(ContainerScreen screen) {
		enderChestSnapshot = snapshotSlots(CONTAINER_SLOTS, i -> screen.getMenu().getSlot(i).getItem());
		lastSingleplayerRefreshMs = Util.getMillis();
	}

	private static int textColorForTint(int tintColor) {
		int r = (tintColor >>> 16) & 0xFF;
		int g = (tintColor >>> 8) & 0xFF;
		int b = tintColor & 0xFF;
		double luminance = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0;
		return luminance >= 0.55 ? DARK_TEXT_COLOR : LIGHT_TEXT_COLOR;
	}

	private static int shulkerTint(@Nullable DyeColor color) {
		if (color == null) {
			return DEFAULT_SHULKER_TINT;
		}
		return switch (color) {
			case WHITE -> 0xFFF0F4F4;
			case ORANGE -> 0xFFF58E3D;
			case MAGENTA -> 0xFFC95CC0;
			case LIGHT_BLUE -> 0xFF5BC2EB;
			case YELLOW -> 0xFFFCD24F;
			case LIME -> 0xFF88CC3E;
			case PINK -> 0xFFF29AB8;
			case GRAY -> 0xFF6A7075;
			case LIGHT_GRAY -> 0xFFA9A9A1;
			case CYAN -> 0xFF349BA8;
			case PURPLE -> 0xFF8B47BF;
			case BLUE -> 0xFF5358B8;
			case BROWN -> 0xFF8F6240;
			case GREEN -> 0xFF728A3C;
			case RED -> 0xFFB84442;
			case BLACK -> 0xFF4C4C55;
		};
	}
}
