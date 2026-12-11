package me.dischat.main;

import net.dv8tion.jda.api.events.GenericEvent;
import net.dv8tion.jda.api.events.session.ReadyEvent;
import net.dv8tion.jda.api.hooks.EventListener;
import org.jspecify.annotations.NonNull;

public class ReadyListener implements EventListener {

    @Override
    public void onEvent(@NonNull GenericEvent event)
    {
        if (event instanceof ReadyEvent) {
            System.out.println("JDA API is ready!");
        }
    }
}
