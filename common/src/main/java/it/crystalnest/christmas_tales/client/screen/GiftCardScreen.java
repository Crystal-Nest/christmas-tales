package it.crystalnest.christmas_tales.client.screen;

import it.crystalnest.christmas_tales.item.component.GiftSeal;
import it.crystalnest.christmas_tales.network.packet.GiftResultPacket;
import it.crystalnest.christmas_tales.network.packet.GiftSession;
import it.crystalnest.christmas_tales.network.packet.Recipient;
import it.crystalnest.christmas_tales.network.packet.SignGiftPacket;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;

/**
 * Gift card editor.
 */
public final class GiftCardScreen extends Screen {
  /**
   * Search and pagination state restored by Back.
   */
  private final RecipientScreen picker;

  /**
   * Interaction authorized by the server.
   */
  private final GiftSession session;

  /**
   * Selected player.
   */
  private final Recipient recipient;

  /**
   * Current card text.
   */
  private String message;

  /**
   * Whether the signature is awaiting confirmation.
   */
  private boolean pending;

  /**
   * @param picker previous recipient screen.
   * @param session signing interaction.
   * @param recipient selected player.
   * @param message retained draft.
   */
  GiftCardScreen(RecipientScreen picker, GiftSession session, Recipient recipient, String message) {
    super(Component.translatable("gift.christmas_tales.card"));
    this.picker = picker;
    this.session = session;
    this.recipient = recipient;
    this.message = message;
  }

  @Override
  protected void init() {
    int x = width / 2 - 148;
    int y = height / 2 - 70;
    addRenderableWidget(new StringWidget(x, y, 296, 9, title, font));
    addRenderableWidget(new StringWidget(x, y + 18, 296, 9, Component.translatable("gift.christmas_tales.target", recipient.name()), font));
    Component hint = Component.translatable("gift.christmas_tales.message");
    EditBox field = addRenderableWidget(new EditBox(font, x, y + 37, 296, 20, hint));
    field.setMaxLength(GiftSeal.Card.LIMIT);
    field.setHint(hint);
    field.setValue(message);
    field.setResponder(text -> message = text);
    field.setEditable(!pending);
    setInitialFocus(field);
    MultiLineTextWidget warning = addRenderableWidget(new MultiLineTextWidget(Component.translatable("gift.christmas_tales.warning"), font).setMaxWidth(296).setCentered(true));
    warning.setPosition((width - warning.getWidth()) / 2, y + 70);
    addRenderableWidget(Button.builder(Component.translatable("gui.back"), button -> onClose()).bounds(x, y + 119, 145, 20).build()).active = !pending;
    addRenderableWidget(Button.builder(Component.translatable("gift.christmas_tales.sign"), _ -> submit()).bounds(x + 151, y + 119, 145, 20).build()).active = !pending;
  }

  /**
   * Submits the card once and locks the controls until the response arrives.
   */
  private void submit() {
    if (!pending && minecraft.getConnection() != null) {
      pending = true;
      minecraft.getConnection().send(new ServerboundCustomPayloadPacket(new SignGiftPacket(session, recipient.id(), message)));
      rebuildWidgets();
    }
  }

  @Override
  public void onClose() {
    if (pending) {
      super.onClose();
    } else {
      picker.resume(message);
    }
  }

  /**
   * Closes only the screen that requested this signature.
   *
   * @param result server response.
   */
  public void finish(GiftResultPacket result) {
    if (pending && session.equals(result.session())) {
      super.onClose();
      if (!result.success() && minecraft.player != null) {
        minecraft.player.sendSystemMessage(Component.translatable("gift.christmas_tales.invalid"));
      }
    }
  }
}
