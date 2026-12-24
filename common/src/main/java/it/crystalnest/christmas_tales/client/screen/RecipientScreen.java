package it.crystalnest.christmas_tales.client.screen;

import it.crystalnest.christmas_tales.network.packet.GiftSession;
import it.crystalnest.christmas_tales.network.packet.Recipient;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.component.ResolvableProfile;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Searchable list of gift recipients.
 */
public final class RecipientScreen extends Screen {
  /**
   * Width shared by the search field and two columns of profiles.
   */
  private static final int WIDTH = 296;

  /**
   * Maximum number of visible recipients.
   */
  private static final int PAGE_SIZE = 8;

  /**
   * Alphabetically sorted profiles, including offline players.
   */
  private final List<Profile> profiles;

  /**
   * Signing session for the unsigned gift.
   */
  private final GiftSession session;

  /**
   * Card text kept when changing recipients.
   */
  private String message = "";

  /**
   * Reusable controls bound to the current page.
   */
  private final List<RecipientButton> rows = new ArrayList<>();

  /**
   * Matches for the current text.
   */
  private List<Profile> matches = List.of();

  /**
   * Zero-based page of matches.
   */
  private int page;

  /**
   * Persistent search field.
   */
  private EditBox field;

  /**
   * Page count or empty result message.
   */
  private StringWidget status;

  /**
   * Previous page action.
   */
  private Button previous;

  /**
   * Next page action.
   */
  private Button next;

  /**
   * @param session signing interaction.
   * @param entries complete recipient snapshot.
   */
  public RecipientScreen(GiftSession session, List<Recipient> entries) {
    super(Component.translatable("gift.christmas_tales.choose"));
    this.session = session;
    profiles = entries.stream()
      .map(entry -> new Profile(entry.id(), entry.name()))
      .sorted(Comparator.comparing(Profile::key).thenComparing(Profile::id))
      .toList();
  }

  @Override
  protected void init() {
    int x = (width - WIDTH) / 2;
    int y = (height - 212) / 2;
    addRenderableWidget(new StringWidget(x, y, WIDTH, 9, title, font));
    String value = field == null ? "" : field.getValue();
    field = createSearchField(x, y + 16);
    field.setValue(value);
    rows.clear();
    for (int i = 0; i < PAGE_SIZE; i++) {
      RecipientButton row = new RecipientButton(i);
      row.setPosition(x + i % 2 * 149, y + 52 + i / 2 * 26);
      rows.add(addRenderableWidget(row));
    }
    status = addRenderableWidget(new StringWidget(x, y + 40, WIDTH, 9, Component.empty(), font));
    previous = addRenderableWidget(Button.builder(Component.translatable("gift.christmas_tales.previous"), _ -> display(page - 1)).bounds(x + 49, y + 161, 95, 20).build());
    next = addRenderableWidget(Button.builder(Component.translatable("gift.christmas_tales.next"), _ -> display(page + 1)).bounds(x + 152, y + 161, 95, 20).build());
    addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), _ -> onClose()).bounds(x + 48, y + 192, 200, 20).build());
    field.setResponder(text -> filter(text, 0));
    filter(value, page);
  }

  /**
   * Creates the recipient filter with a fixed area for the clear button.
   *
   * @param x left edge of the field.
   * @param y top edge of the field.
   * @return the registered search field.
   */
  private EditBox createSearchField(int x, int y) {
    Component hint = Component.translatable("gift.christmas_tales.name");
    EditBox search = addRenderableWidget(new EditBox(font, x, y, WIDTH, 20, hint) {
      @Override
      public int getInnerWidth() {
        return super.getInnerWidth() - 18;
      }

      @Override
      public void onClick(@NonNull MouseButtonEvent event, boolean doubleClick) {
        if (!getValue().isEmpty() && event.x() >= getRight() - 20) {
          setValue("");
        } else {
          super.onClick(event, doubleClick);
        }
      }

      @Override
      public void extractWidgetRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractWidgetRenderState(graphics, mouseX, mouseY, partialTick);
        if (!getValue().isEmpty()) {
          boolean hovered = isMouseOver(mouseX, mouseY) && mouseX >= getRight() - 20;
          graphics.centeredText(RecipientScreen.this.font, "×", getRight() - 10, getY() + 6, hovered ? 0xFFFFFFFF : 0xFFBBBBBB);
        }
      }
    });
    search.setMaxLength(32);
    search.setHint(hint);
    return search;
  }

  @Override
  protected void setInitialFocus() {
    setInitialFocus(field);
  }

  /**
   * Updates the results without replacing the input or its cursor.
   *
   * @param value typed name fragment.
   * @param requested page to restore after a resize, or zero after editing.
   */
  private void filter(String value, int requested) {
    String fragment = value.strip().toLowerCase(Locale.ROOT);
    matches = fragment.isEmpty() ? profiles : profiles.stream().filter(profile -> profile.key().contains(fragment)).toList();
    display(requested);
  }

  /**
   * Rebinds only the visible page and hides unnecessary navigation.
   *
   * @param requested target page.
   */
  private void display(int requested) {
    int last = (matches.size() - 1) / PAGE_SIZE;
    page = Math.clamp(requested, 0, last);
    previous.visible = next.visible = last > 0;
    previous.active = page > 0;
    next.active = page < last;
    status.visible = matches.isEmpty() || last > 0;
    status.setMessage(matches.isEmpty() ? Component.translatable("gift.christmas_tales.none") : Component.translatable("gift.christmas_tales.page", page + 1, last + 1));
    for (int i = 0; i < PAGE_SIZE; i++) {
      int index = page * PAGE_SIZE + i;
      RecipientButton row = rows.get(i);
      row.visible = index < matches.size();
      if (row.visible) {
        row.bind(matches.get(index));
      }
    }
  }

  /**
   * Opens the card editor locally for the chosen recipient.
   *
   * @param slot index within the visible page.
   */
  private void choose(int slot) {
    int index = page * PAGE_SIZE + slot;
    if (index < matches.size()) {
      Profile profile = matches.get(index);
      minecraft.gui.setScreen(new GiftCardScreen(this, session, new Recipient(profile.id(), profile.name()), message));
    }
  }

  /**
   * Reopens the picker with the current draft.
   *
   * @param text card text.
   */
  void resume(String text) {
    message = text;
    minecraft.gui.setScreen(this);
  }

  /**
   * Searchable player entry.
   *
   * @param id persistent identifier.
   * @param name display name.
   * @param key normalized name.
   */
  private record Profile(UUID id, String name, String key) {

    /**
     * @param id persistent identifier.
     * @param name display name.
     */
    private Profile(UUID id, String name) {
      this(id, name, name.toLowerCase(Locale.ROOT));
    }
  }

  /**
   * Fixed row displaying a cached face alongside the current name.
   */
  private final class RecipientButton extends Button {

    /**
     * Last profile assigned to this row.
     */
    private Profile current;

    /**
     * Asynchronous vanilla skin lookup including a default face.
     */
    private Supplier<PlayerSkinRenderCache.RenderInfo> skin;

    /**
     * @param slot position within the page.
     */
    private RecipientButton(int slot) {
      super(0, 0, 147, 24, Component.empty(), _ -> choose(slot), DEFAULT_NARRATION);
    }

    /**
     * Resolves a face only when the row changes identity.
     *
     * @param profile current recipient.
     */
    private void bind(Profile profile) {
      if (current != profile) {
        current = profile;
        setMessage(Component.literal(profile.name()));
        ResolvableProfile target = ResolvableProfile.createUnresolved(profile.id());
        skin = minecraft.playerSkinRenderCache().createLookup(target);
      }
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
      boolean selected = isHoveredOrFocused();
      graphics.fill(getX(), getY(), getRight(), getBottom(), selected ? 0xCC364959 : 0x88000000);
      if (selected) {
        graphics.fill(getX(), getY(), getX() + 2, getBottom(), 0xFFFFFFFF);
      }
      if (skin != null) {
        PlayerFaceExtractor.extractRenderState(graphics, skin.get().playerSkin(), getX() + 6, getY() + 4, 16);
      }
      graphics.text(font, font.plainSubstrByWidth(getMessage().getString(), getWidth() - 32), getX() + 28, getY() + 8, 0xFFFFFFFF);
    }
  }
}
