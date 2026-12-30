package com.botzi;

import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.entities.Activity;
import net.dv8tion.jda.api.requests.GatewayIntent;

public final class Botzi {
    private Botzi() {}

    public static void main(String[] args) throws InterruptedException {
        String token = System.getenv("DISCORD_TOKEN");
        if (token == null || token.isBlank()) {
            throw new IllegalStateException("Configura la variable de entorno DISCORD_TOKEN.");
        }

        JDA jda = JDABuilder.createDefault(token)
                .enableIntents(GatewayIntent.GUILD_MESSAGES, GatewayIntent.MESSAGE_CONTENT)
                .setActivity(Activity.playing("!botzi-setup"))
                .addEventListeners(new SetupCommand())
                .build();

        jda.awaitReady();
        System.out.println("BOTZI conectado como " + jda.getSelfUser().getName());
    }
}