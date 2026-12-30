package com.botzi;

import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.channel.concrete.Category;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

import java.util.List;
import java.util.Objects;

public final class SetupCommand extends ListenerAdapter {
    private static final String COMMAND = "!botzi-setup";
    private static final List<CategorySpec> CATEGORIES = List.of(
        new CategorySpec("📌 INFORMACIÓN", List.of("📢・anuncios", "📌・información", "📜・reglas", "🆕・actualizaciones", "📡・estado-de-botzi")),
        new CategorySpec("🤖 BOTZI", List.of("💬・chat-general", "❓・preguntas", "💡・sugerencias", "🐛・reportar-errores", "🎨・mostrar-tu-bot")),
        new CategorySpec("💻 DESARROLLO", List.of("📚・tutoriales", "🧩・recursos", "💻・ayuda-código", "🔧・soporte-técnico")),
        new CategorySpec("🎫 SOPORTE", List.of("🎫・crear-ticket", "📋・mis-tickets")),
        new CategorySpec("🔊 VOZ", List.of("🔊・General", "💻・Desarrollo", "🎮・Comunidad")),
        new CategorySpec("🔐 STAFF", List.of("🔐・staff-chat", "📋・registros", "🚨・moderación", "⚙️・gestión-botzi")),
        new CategorySpec("🤝 ALIANZAS", List.of("🤝・allies", "📋・template-canales", "📢・anuncios-aliados", "💬・chat-aliados"))
    );

    private static final List<String> ROLES = List.of(
        "👑・Founder", "💎・Co-Founder", "⚙️・Administrador", "🛡️・Moderador",
        "🔧・Soporte", "🤖・BOTZI Team", "🌟・BOTZI Premium", "🚀・Creador",
        "💻・Desarrollador", "🎨・Diseñador", "👤・Miembro", "🆕・Nuevo",
        "🏆・Partner", "💜・Early Supporter", "🎁・Donador", "✅・Verificado",
        "📢・Anuncios", "🆕・Actualizaciones", "🎉・Eventos",
        "🤝・ALLYZ", "👑・ALLY MANAGER", "⭐・ALLY PARTNER",
        "BOTZI", "Bots de usuarios"
    );

    @Override
    public void onMessageReceived(MessageReceivedEvent event) {
        if (!event.isFromGuild() || event.getAuthor().isBot()) return;
        if (!COMMAND.equalsIgnoreCase(event.getMessage().getContentRaw().trim())) return;

        Guild guild = event.getGuild();
        String allowedGuild = System.getenv("BOTZI_GUILD_ID");
        if (allowedGuild != null && !allowedGuild.isBlank() && !allowedGuild.equals(guild.getId())) {
            event.getChannel().sendMessage("Este servidor no está autorizado para ejecutar la configuración.").queue();
            return;
        }

        if (!event.getMember().hasPermission(Permission.MANAGE_CHANNEL, Permission.MANAGE_ROLES)) {
            event.getChannel().sendMessage("Necesitas los permisos Gestionar canales y Gestionar roles.").queue();
            return;
        }
        if (!guild.getSelfMember().hasPermission(Permission.MANAGE_CHANNEL, Permission.MANAGE_ROLES)) {
            event.getChannel().sendMessage("BOTZI necesita Gestionar canales y Gestionar roles. Sube su rol por encima de los roles que debe crear.").queue();
            return;
        }

        event.getChannel().sendMessage("🤖 BOTZI empezará a crear las categorías, canales y roles que falten. No eliminará ni modificará elementos existentes.")
                .queue(message -> createRoles(guild, event, 0));
    }

    private void createRoles(Guild guild, MessageReceivedEvent event, int index) {
        if (index >= ROLES.size()) {
            createCategory(guild, event, 0);
            return;
        }
        String name = ROLES.get(index);
        boolean exists = guild.getRoles().stream().anyMatch(role -> role.getName().equalsIgnoreCase(name));
        if (exists) {
            createRoles(guild, event, index + 1);
            return;
        }
        // Roles are created without elevated permissions; configure staff permissions manually in Discord.
        guild.createRole().setName(name).queue(
            role -> createRoles(guild, event, index + 1),
            error -> {
                event.getChannel().sendMessage("⚠️ No pude crear el rol " + name + ": " + error.getMessage()).queue();
                createRoles(guild, event, index + 1);
            }
        );
    }

    private void createCategory(Guild guild, MessageReceivedEvent event, int index) {
        if (index >= CATEGORIES.size()) {
            event.getChannel().sendMessage("✅ BOTZI terminó. Revisa permisos privados de STAFF y ALIANZAS y organiza la jerarquía de roles.").queue();
            log(guild, "Configuración completada.");
            return;
        }
        CategorySpec spec = CATEGORIES.get(index);
        Category existing = guild.getCategoriesByName(spec.name(), true).stream().findFirst().orElse(null);
        if (existing != null) {
            createChannel(guild, event, index, existing, 0);
            return;
        }
        guild.createCategory(spec.name()).queue(
            category -> createChannel(guild, event, index, category, 0),
            error -> {
                event.getChannel().sendMessage("⚠️ No pude crear la categoría " + spec.name() + ": " + error.getMessage()).queue();
                createCategory(guild, event, index + 1);
            }
        );
    }

    private void createChannel(Guild guild, MessageReceivedEvent event, int categoryIndex, Category category, int channelIndex) {
        List<String> names = CATEGORIES.get(categoryIndex).channels();
        if (channelIndex >= names.size()) {
            createCategory(guild, event, categoryIndex + 1);
            return;
        }
        String name = names.get(channelIndex);
        boolean voiceCategory = CATEGORIES.get(categoryIndex).name().startsWith("🔊");
        boolean exists = voiceCategory
            ? guild.getVoiceChannels().stream().anyMatch(c -> c.getName().equalsIgnoreCase(name) && Objects.equals(c.getParentCategoryId(), category.getId()))
            : guild.getTextChannels().stream().anyMatch(c -> c.getName().equalsIgnoreCase(name) && Objects.equals(c.getParentCategoryId(), category.getId()));

        if (exists) {
            createChannel(guild, event, categoryIndex, category, channelIndex + 1);
            return;
        }

        if (voiceCategory) {
            category.createVoiceChannel(name).queue(
                ignored -> createChannel(guild, event, categoryIndex, category, channelIndex + 1),
                error -> {
                    event.getChannel().sendMessage("⚠️ Error creando " + name + ": " + error.getMessage()).queue();
                    createChannel(guild, event, categoryIndex, category, channelIndex + 1);
                }
            );
        } else {
            category.createTextChannel(name).queue(
                ignored -> createChannel(guild, event, categoryIndex, category, channelIndex + 1),
                error -> {
                    event.getChannel().sendMessage("⚠️ Error creando " + name + ": " + error.getMessage()).queue();
                    createChannel(guild, event, categoryIndex, category, channelIndex + 1);
                }
            );
        }
    }

    private void log(Guild guild, String text) {
        String channelId = System.getenv("BOTZI_LOG_CHANNEL_ID");
        if (channelId == null || channelId.isBlank()) return;
        var channel = guild.getTextChannelById(channelId);
        if (channel != null) {
            channel.sendMessage("🧾 **BOTZI** · " + text).queue();
        }
    }

    private record CategorySpec(String name, List<String> channels) {}
}