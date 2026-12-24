package it.crystalnest.christmas_tales.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import it.crystalnest.christmas_tales.Constants;
import it.crystalnest.christmas_tales.world.data.ChristmasData;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.DoubleArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.UUID;

/**
 * Administrative command for player karma.
 */
public final class KarmaCommand {

  /**
   * Target player argument name.
   */
  private static final String PLAYER_ARGUMENT = "player";

  private KarmaCommand() {}

  /**
   * Registers the karma subcommands for game masters.
   *
   * @param dispatcher server dispatcher.
   */
  public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
    LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal(Constants.MOD_ID).requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS));
    LiteralArgumentBuilder<CommandSourceStack> karma = Commands.literal("karma");
    for (String action : List.of("get", "reset")) {
      karma.then(Commands.literal(action).then(Commands.argument(PLAYER_ARGUMENT, EntityArgument.player()).executes(context -> change(context, action, 0))));
    }
    for (String action : List.of("set", "add")) {
      var amount = Commands.argument("amount", DoubleArgument.doubleArg(-200, 200)).executes(context -> change(context, action, DoubleArgument.getDouble(context, "amount")));
      karma.then(Commands.literal(action).then(Commands.argument(PLAYER_ARGUMENT, EntityArgument.player()).then(amount)));
    }
    dispatcher.register(root.then(karma));
  }

  /**
   * Displays or edits one online player's karma without broadcasting the result.<br>
   * Numeric changes saturate at the score limits. Reset also clears allowances and combat timers.
   *
   * @param context issuing operator and target.
   * @param action selected operation.
   * @param amount operand for a numeric change.
   * @return one on success.
   * @throws CommandSyntaxException if the player is unavailable.
   */
  private static int change(CommandContext<CommandSourceStack> context, String action, double amount) throws CommandSyntaxException {
    ServerPlayer player = EntityArgument.getPlayer(context, PLAYER_ARGUMENT);
    ChristmasData data = ChristmasData.get(player.level().getServer());
    UUID id = player.getUUID();
    switch (action) {
      case "set" -> data.setScore(id, amount);
      case "add" -> data.setScore(id, data.score(id) + amount);
      case "reset" -> data.reset(id);
    }
    double score = data.score(id);
    context.getSource().sendSuccess(() -> Component.translatable("command.christmas_tales.karma", player.getDisplayName(), Double.toString(score)), false);
    return 1;
  }
}
