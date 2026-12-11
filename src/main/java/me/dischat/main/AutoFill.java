package me.dischat.main;

import net.dv8tion.jda.api.events.interaction.command.CommandAutoCompleteInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.interactions.commands.Command;
import net.minecraft.server.ServerScoreboard;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;

import java.util.Arrays;
import java.util.List;

public class AutoFill extends ListenerAdapter {
    @Override
    public void onCommandAutoCompleteInteraction(CommandAutoCompleteInteractionEvent event) {
        if(event.getGuild() == null || event.getGuild().getIdLong() != Main.discordServer.getIdLong()){
            event.replyChoices().queue();
            return;
        }
        String userQuery = event.getFocusedOption().getValue().toLowerCase();
        switch (event.getFocusedOption().getName()){
            case "player" -> {
                List<ServerPlayer> players = Main.pm.getPlayers();
                event.replyChoices(players.stream().map(player -> player.getName().getString()).filter(name -> name.toLowerCase().contains(userQuery)).map(name -> new Command.Choice(name,name)).toList()).queue();
            }
            case "gamemode" -> {
                event.replyChoices(Arrays.stream(GameType.values()).map(GameType::getName).filter(name -> name.contains(userQuery)).map(name -> new Command.Choice(name,name)).toList()).queue();
            }
            case "team" -> {
                ServerScoreboard scb = Main.ms.getScoreboard();
                event.replyChoices(scb.getTeamNames().stream().filter(team -> team.toLowerCase().contains(userQuery)).map(team -> new Command.Choice(team,team)).toList()).queue();
            }
            case "whitelist_function" -> {
                event.replyChoices(Arrays.stream(new String[]{"add","remove"}).filter(item -> item.contains(userQuery)).map(item -> new Command.Choice(item,item)).toList()).queue();
            }
            default -> event.replyChoices().queue();
        }
    }
}
