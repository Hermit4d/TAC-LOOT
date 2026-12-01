package com.tacloot;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.server.ServerWorld;

import java.util.Random;

/** /tacloot spawn [rare] | items | reload  (OP nivel 2) - util para testar sem gerar mundo novo. */
public final class LootCommand {
    private LootCommand() {
    }

    public static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(Commands.literal("tacloot")
                .requires(s -> s.hasPermission(2))
                .then(Commands.literal("spawn")
                        .executes(c -> spawn(c.getSource(), false))
                        .then(Commands.literal("rare").executes(c -> spawn(c.getSource(), true))))
                .then(Commands.literal("items").executes(c -> items(c.getSource())))
                .then(Commands.literal("reload").executes(c -> {
                    TacItems.reload();
                    c.getSource().sendSuccess(new StringTextComponent("TAC Loot: pool recarregado."), true);
                    return 1;
                })));
    }

    private static int spawn(CommandSource src, boolean rare) throws CommandSyntaxException {
        ServerPlayerEntity player = src.getPlayerOrException();
        ServerWorld world = src.getLevel();
        if (!TacItems.hasAny()) {
            src.sendFailure(new StringTextComponent("Nenhum item do TAC encontrado (namespace 'tac')."));
            return 0;
        }
        BlockPos pos = player.blockPosition().relative(player.getDirection(), 2);
        if (!world.isEmptyBlock(pos)) {
            pos = pos.above();
        }
        boolean ok = LootPointPlacer.place(world, pos, new Random(), rare);
        if (ok) {
            src.sendSuccess(new StringTextComponent("Ponto de loot criado em " + pos.toShortString()), true);
            return 1;
        }
        src.sendFailure(new StringTextComponent("Nao foi possivel criar o ponto de loot aqui."));
        return 0;
    }

    private static int items(CommandSource src) {
        src.sendSuccess(new StringTextComponent("Armas (" + TacItems.gunIds().size() + "): "
                + String.join(", ", TacItems.gunIds())), false);
        src.sendSuccess(new StringTextComponent("Municao (" + TacItems.ammoIds().size() + "): "
                + String.join(", ", TacItems.ammoIds())), false);
        return 1;
    }
}
