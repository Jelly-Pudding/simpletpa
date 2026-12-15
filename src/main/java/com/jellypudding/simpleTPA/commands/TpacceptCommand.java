package com.jellypudding.simpleTPA.commands;

import com.jellypudding.simpleTPA.request.RequestManager;
import com.jellypudding.simpleTPA.request.RequestType;
import com.jellypudding.simpleTPA.request.TeleportRequest;
import com.jellypudding.simpleTPA.util.Messages;
import org.bukkit.entity.Player;

import java.util.function.Predicate;

public final class TpacceptCommand extends IncomingRequestCommand {

    private final Predicate<Player> inCombat;

    public TpacceptCommand(RequestManager requestManager, Predicate<Player> inCombat) {
        super(requestManager);
        this.inCombat = inCombat;
    }

    @Override
    protected void respond(Player player, Player requester, TeleportRequest request) {
        requestManager.remove(request);

        if (!requestManager.isAllowCrossWorld() && !player.getWorld().equals(requester.getWorld())) {
            player.sendMessage(Messages.error("You cannot accept a teleport request from a player in a different dimension."));
            return;
        }

        boolean requesterTravels = request.type() == RequestType.TPA;
        Player traveller = requesterTravels ? requester : player;
        Player destination = requesterTravels ? player : requester;

        String state = traveller.isDead() ? "dead" : inCombat.test(traveller) ? "in combat" : null;
        if (state != null) {
            if (requesterTravels) {
                player.sendMessage(Messages.error("Cannot teleport ", requester.displayName(), " - they are currently " + state + "."));
                requester.sendMessage(Messages.error(player.displayName(),
                        " tried to accept your teleport request but you were " + state + ". Request cancelled."));
            } else {
                player.sendMessage(Messages.error("You cannot teleport while " + state + ". Request cancelled."));
                requester.sendMessage(Messages.error(player.displayName(),
                        " tried to accept your teleport request but they are " + state + ". Request cancelled."));
            }
            return;
        }

        if (!traveller.teleport(destination.getLocation())) {
            traveller.sendMessage(Messages.error("Could not teleport to ", destination.displayName(), "."));
            destination.sendMessage(Messages.error(traveller.displayName(), " could not be teleported to you."));
            return;
        }
        traveller.sendMessage(Messages.success("Teleported to ", destination.displayName(), "."));
        destination.sendMessage(Messages.success(traveller.displayName(), " has been teleported to you."));
    }
}
