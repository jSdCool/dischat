package me.dischat.main;

import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.interactions.commands.OptionMapping;
import net.minecraft.server.ServerScoreboard;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.PlayerTeam;

import java.util.List;

public class SlashCommandListener extends ListenerAdapter {
    @Override
    public void onSlashCommandInteraction(SlashCommandInteractionEvent event) {
        if(event.getGuild() == null || event.getGuild().getIdLong() != Main.discordServer.getIdLong()){
            event.deferReply(true).queue();
            event.getHook().deleteOriginal().queue();
            return;
        }

        switch (event.getName()){
            case "list" -> listCommand(event);
            case "team" -> teamCommand(event);
            case "version" -> versionCommand(event);
            case "gamemode" -> gamemodeCommand(event);
            case "kick" -> kickCommand(event);
            case "pos" -> posCommand(event);
            case "tp" -> tpCommand(event);
            case "whitelist" -> whitelistCommand(event);

            default -> {
                Main.LOGGER.info("Slash command handler encountered unknown command: {}", event.getName());
                event.deferReply(true).queue();
                event.getHook().deleteOriginal().queue();
            }
        }
    }

    private void whitelistCommand(SlashCommandInteractionEvent event) {

    }

    private void tpCommand(SlashCommandInteractionEvent event) {

    }

    private void posCommand(SlashCommandInteractionEvent event) {

    }

    private void kickCommand(SlashCommandInteractionEvent event) {

    }

    private void gamemodeCommand(SlashCommandInteractionEvent event) {

    }

    private void versionCommand(SlashCommandInteractionEvent event) {
        event.reply("mod version: "+Main.MOD_VERSION +"\ngame version: "+ Main.ms.getServerVersion()).queue();
    }

    private void teamCommand(SlashCommandInteractionEvent event) {
        ServerScoreboard scb = Main.ms.getScoreboard();
        String subCommandName = event.getSubcommandName();
        if(subCommandName == null){
            event.deferReply(true).queue();
            event.getHook().deleteOriginal().queue();
            return;
        }
        if(subCommandName.equals("list")){
            OptionMapping teamOption = event.getOption("team");
            String lookForTeam = "";
            if(teamOption == null || (lookForTeam = teamOption.getAsString()).isEmpty()) {
                String teams = String.join("\n", scb.getTeamNames());

                event.reply("The server has the following teams:\n"+teams).queue();
            }else {
                PlayerTeam team = scb.getPlayerTeam(lookForTeam);
                if(team == null){
                    event.reply("Did not find a team named: "+lookForTeam).queue();
                }else{
                    String teamMembers = String.join(", ",team.getPlayers());
                    event.reply("The team "+lookForTeam+" has the following members: ["+teamMembers+"]").queue();
                }
            }
        }
    }

    private void listCommand(SlashCommandInteractionEvent event){
        List<ServerPlayer> players = Main.pm.getPlayers();
        if(players.isEmpty()){
            event.reply("There are no players online").queue();
            return;
        }
        StringBuilder playersOut= new StringBuilder();
        for (ServerPlayer player : players) {
            playersOut.append(player.getName().getString()).append(" \n");
        }
        event.reply(playersOut.toString()).queue();
    }
}
