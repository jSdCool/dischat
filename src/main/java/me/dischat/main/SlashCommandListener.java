package me.dischat.main;

import com.mojang.authlib.GameProfile;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.interactions.commands.OptionMapping;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.server.ServerScoreboard;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.UserWhiteList;
import net.minecraft.server.players.UserWhiteListEntry;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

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
        if(!Main.discordAdmins.ids.contains(event.getUser().getId())){
            event.reply("you are not authorized to use this command").queue();
            return;
        }
        OptionMapping func = event.getOption("whitelist_function");
        if(func == null){
            event.reply("Error").queue();
            return;
        }
        String subCommand = func.getAsString();

        OptionMapping playerOption = event.getOption("player");
        if(playerOption == null){
            event.reply("Missing parameters").queue();
            return;
        }

        String playerName = playerOption.getAsString();

        if(subCommand.equals("add")){
            //attempt to get the profile of the inputted name
            Optional<GameProfile> profileOptional = Main.ms.services().profileResolver().fetchByName(playerName);
            //check if the profile was found
            if(profileOptional.isEmpty()){
                //if not then send the error to the user
                event.reply("That player does not exist").queue();
                return;
            }
            GameProfile gp = profileOptional.get();
            UserWhiteList whitelist = Main.pm.getWhiteList();
            UserWhiteListEntry whitelistEntry = new UserWhiteListEntry(new NameAndId(gp));
            //actualy add the player to the whitlist
            whitelist.add(whitelistEntry);

            Main.LOGGER.info("Added "+ gp.name()+" to the Whitelist from discord");
            event.reply("Added "+gp.name()+" to the whitelist").queue();

        } else if (subCommand.equals("remove")) {
            //attempt to get the profile of the inputed name
            Optional<GameProfile> profileOptional = Main.ms.services().profileResolver().fetchByName(playerName);
            //check if the profile was found
            if(profileOptional.isEmpty()){
                //if not then send the error to the user
                event.reply("That player does not exist").queue();
                return;
            }
            GameProfile gp = profileOptional.get();
            UserWhiteList whitelist = Main.pm.getWhiteList();
            if(!whitelist.isWhiteListed(new NameAndId(gp))){
                event.reply("That player is not currently whitelisted").queue();
                return;
            }
            UserWhiteListEntry whitelistEntry = new UserWhiteListEntry(new NameAndId(gp));
            //actually remove the player to the whitelist
            whitelist.remove(whitelistEntry);

            Main.LOGGER.info("Removed "+ gp.name()+" from the Whitelist from discord");
            event.reply("Removed "+gp.name()+" from the whitelist").queue();
        } else {
            if(subCommand.equalsIgnoreCase("@everyone")){
                event.reply("@ everyone is not a valid option for this command").queue();
            }else {
                event.reply("Unknown argument: " + subCommand).queue();
            }
        }
    }

    private void tpCommand(SlashCommandInteractionEvent event) {
        if(Main.discordAdmins.ids.contains(event.getUser().getId())) {
            OptionMapping playerOption = event.getOption("player");
            OptionMapping xPos = event.getOption("x");
            OptionMapping yPos = event.getOption("y");
            OptionMapping zPos = event.getOption("z");
            if(playerOption == null || xPos == null || yPos == null || zPos == null){
                event.reply("Missing parameters").queue();
                return;
            }

            double x , y, z ;
            try {
                x = xPos.getAsDouble();
                y = yPos.getAsDouble();
                z = zPos.getAsDouble();
            } catch (Exception n) {
                event.reply("value entered was not a number").queue();
                return;
            }
            String playerName = playerOption.getAsString();
            //teleport the player
            if(Main.pm.getPlayerNamesArray().length >0 && MessageReceived.hasPlayer(playerName)) {
                ServerPlayer player = Main.pm.getPlayerByName(playerName);
                assert player != null;
                player.teleportTo(player.level(),x, y, z, (Set<Relative>) EnumSet.noneOf(Relative.class),player.getYRot(),player.getXRot(),false);
                event.reply("teleported "+playerName+" to "+x+" "+y+" "+z).queue();
            }else{
                event.reply("player not found").queue();
            }
        }else{
            event.reply("you are not authorized to use this command").queue();
        }
    }

    private void posCommand(SlashCommandInteractionEvent event) {
        if(Main.discordAdmins.ids.contains(event.getUser().getId())){
            OptionMapping playerOption = event.getOption("player");

            if(playerOption == null){
                event.reply("Missing parameters").queue();
                return;
            }

            String playerName = playerOption.getAsString();

            if(Main.pm.getPlayerNamesArray().length>0 && MessageReceived.hasPlayer(playerName)) {
                ServerPlayer player = Main.pm.getPlayerByName(playerName);
                assert player!=null;
                Vec3 cords = player.position();
                event.reply(playerName+": "+cords.x+" "+cords.y+" "+cords.z+" "+player.level().dimension().identifier()).queue();
            }else{
                event.reply("player not found").queue();
            }

        }else {
            event.reply("you are not authorized to use this command").queue();
        }
    }

    private void kickCommand(SlashCommandInteractionEvent event) {
        if(Main.discordAdmins.ids.contains(event.getUser().getId())){

            OptionMapping playerOption = event.getOption("player");
            OptionMapping reasonOption = event.getOption("gamemode");
            if(playerOption == null){
                event.reply("Missing parameters").queue();
                return;
            }

            String playerName = playerOption.getAsString();
            String finalReason = "";
            if(reasonOption != null){
                finalReason = reasonOption.getAsString();
            }

            if(Main.pm.getPlayerNamesArray().length>0 && MessageReceived.hasPlayer(playerName)) {
                ServerPlayer player = Main.pm.getPlayerByName(playerName);
                assert player != null;
                if(finalReason.isEmpty()) {
                    finalReason = "kicked by an operator from discord";
                }
                player.connection.disconnect(MutableComponent.create(new PlainTextContents.LiteralContents((finalReason))));
                event.reply("kicked "+playerName+": "+finalReason).queue();
                System.out.println("kicked "+playerName+": "+finalReason);
            }else{
                event.reply("player not found").queue();
            }
        }else {
            event.reply("you are not authorized to use this command").queue();
        }
    }

    private void gamemodeCommand(SlashCommandInteractionEvent event) {
        if(Main.discordAdmins.ids.contains(event.getUser().getId())){

            OptionMapping playerOption = event.getOption("player");
            OptionMapping modeOption = event.getOption("gamemode");
            if(playerOption == null || modeOption == null){
                event.reply("Missing parameters").queue();
                return;
            }
            String playerName = playerOption.getAsString();
            String modeName = modeOption.getAsString();

            if(Main.pm.getPlayerNamesArray().length > 0 && MessageReceived.hasPlayer(playerName)) {
                ServerPlayer player = Main.pm.getPlayerByName(playerName);
                assert player != null;
                GameType mode=GameType.byName(modeName);
                player.setGameMode(mode);
                event.reply(playerName+"'s gamemode updated to "+mode.getName()).queue();
                player.sendSystemMessage(MutableComponent.create(new PlainTextContents.LiteralContents("gamemode updated")));
            }else{
                event.reply("player not found").queue();
            }
        }else {
            event.reply("you are not authorized to use this command").queue();
        }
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
