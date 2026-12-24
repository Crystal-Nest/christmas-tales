package it.crystalnest.christmas_tales.client.screen;

import it.crystalnest.christmas_tales.network.packet.TreeActionPacket;
import it.crystalnest.christmas_tales.network.packet.TreePacket;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;

/**
 * Christmas tree status, membership and subscription controls.
 */
public final class TreeScreen extends Screen {

  /**
   * Number of names in four rows of three columns.
   */
  private static final int PAGE_SIZE = 12;

  /**
   * Server snapshot for the current interaction.
   */
  private final TreePacket tree;

  /**
   * Zero-based member page.
   */
  private int page;

  /**
   * @param tree validated tree snapshot.
   */
  public TreeScreen(TreePacket tree) {
    super(Component.translatable("tree.christmas_tales.title"));
    this.tree = tree;
  }

  @Override
  protected void init() {
    int x = width / 2 - 150;
    int y = height / 2 - 94;
    label(width / 2, y, 300, title);
    Component status = Component.translatable("tree.christmas_tales." + tree.status()).withStyle("active".equals(tree.status()) ? ChatFormatting.GREEN : ChatFormatting.GOLD);
    MultiLineTextWidget description = addRenderableWidget(new MultiLineTextWidget(status, font).setMaxWidth(300).setCentered(true));
    description.setPosition((width - description.getWidth()) / 2, y + 20);
    Component counts = Component.translatable("tree.christmas_tales.level", tree.level(), tree.names().size(), tree.capacity(), tree.free());
    label(width / 2, y + 52, 300, counts);
    int start = page * PAGE_SIZE;
    for (int i = 0; i < PAGE_SIZE && start + i < tree.names().size(); i++) {
      Component name = Component.literal(tree.names().get(start + i)).withStyle(ChatFormatting.AQUA);
      label(x + 50 + i % 3 * 100, y + 74 + i / 3 * 13, 98, name);
    }
    int pages = Math.ceilDiv(tree.names().size(), PAGE_SIZE);
    if (pages > 1) {
      addRenderableWidget(Button.builder(Component.literal("<"), _ -> turn(-1)).bounds(x + 75, y + 130, 40, 20).build()).active = page > 0;
      label(width / 2, y + 136, 70, Component.literal((page + 1) + " / " + pages));
      addRenderableWidget(Button.builder(Component.literal(">"), _ -> turn(1)).bounds(x + 185, y + 130, 40, 20).build()).active = page + 1 < pages;
    }
    boolean action = !tree.action().isEmpty();
    if (action) {
      addRenderableWidget(Button.builder(Component.translatable("tree.christmas_tales." + tree.action()), _ -> submit()).bounds(x, y + 168, 147, 20).build());
    }
    addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, _ -> onClose()).bounds(action ? x + 153 : x + 75, y + 168, 147, 20).build());
  }

  /**
   * Centers a label within its column.
   *
   * @param center horizontal center.
   * @param y top edge.
   * @param limit maximum text width.
   * @param text displayed text.
   */
  private void label(int center, int y, int limit, Component text) {
    StringWidget widget = addRenderableWidget(new StringWidget(text, font).setMaxWidth(limit));
    widget.setPosition(center - widget.getWidth() / 2, y);
  }

  /**
   * Changes the visible member page locally.
   *
   * @param offset signed page increment.
   */
  private void turn(int offset) {
    page += offset;
    rebuildWidgets();
  }

  /**
   * Requests the single change offered by the server.
   */
  private void submit() {
    if (minecraft.getConnection() != null) {
      minecraft.getConnection().send(new ServerboundCustomPayloadPacket(new TreeActionPacket(tree.session())));
    }
    onClose();
  }
}
