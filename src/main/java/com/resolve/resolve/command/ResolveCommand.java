package com.resolve.resolve.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.resolve.resolve.capability.PlayerResolveData;
import com.resolve.resolve.capability.PlayerResolveProvider;
import com.resolve.resolve.event.ResolveEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class ResolveCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("resolve")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("status")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            player.getCapability(PlayerResolveProvider.RESOLVE_DATA).ifPresent(data -> {
                                ctx.getSource().sendSuccess(() -> Component.literal(String.format(
                                        "Resolve: %.1f / %.1f (Effective Max: %.1f, In Combat: %s, Growth: %.1f / %.1f)",
                                        data.getCurrentResolve(),
                                        data.getMaxResolve(),
                                        data.getEffectiveMaxResolve(),
                                        data.isInCombat(),
                                        data.getGrowthProgress(),
                                        data.getGrowthCostForNextPoint()
                                )), false);
                            });
                            return 1;
                        }))
                .then(Commands.literal("spend")
                        .then(Commands.argument("amount", DoubleArgumentType.doubleArg(0.0))
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    double amount = DoubleArgumentType.getDouble(ctx, "amount");
                                    player.getCapability(PlayerResolveProvider.RESOLVE_DATA).ifPresent(data -> {
                                        boolean ok = data.spendResolve(amount, true);
                                        ResolveEvents.syncToClient(player);
                                        ctx.getSource().sendSuccess(() -> Component.literal(ok
                                                ? String.format("Spent %.1f Resolve.", amount)
                                                : "Not enough Resolve."), false);
                                    });
                                    return 1;
                                })))
                .then(Commands.literal("set")
                        .then(Commands.argument("amount", DoubleArgumentType.doubleArg(0.0))
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    double amount = DoubleArgumentType.getDouble(ctx, "amount");
                                    player.getCapability(PlayerResolveProvider.RESOLVE_DATA).ifPresent(data -> {
                                        data.setCurrentResolve(amount);
                                        ResolveEvents.syncToClient(player);
                                        ctx.getSource().sendSuccess(() -> Component.literal(String.format(
                                                "Set Resolve to %.1f.", data.getCurrentResolve())), false);
                                    });
                                    return 1;
                                })))
                .then(Commands.literal("setmax")
                        .then(Commands.argument("amount", DoubleArgumentType.doubleArg(
                                        PlayerResolveData.STARTING_MAX_RESOLVE,
                                        PlayerResolveData.HARD_MAX_RESOLVE))
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    double amount = DoubleArgumentType.getDouble(ctx, "amount");
                                    player.getCapability(PlayerResolveProvider.RESOLVE_DATA).ifPresent(data -> {
                                        data.setMaxResolve(amount);
                                        ResolveEvents.syncToClient(player);
                                        ctx.getSource().sendSuccess(() -> Component.literal(String.format(
                                                "Set Max Resolve to %.1f.", data.getMaxResolve())), false);
                                    });
                                    return 1;
                                }))));
    }
}
