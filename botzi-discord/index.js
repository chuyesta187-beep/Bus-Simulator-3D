require("dotenv").config();
const {
  Client, GatewayIntentBits, ChannelType, PermissionFlagsBits
} = require("discord.js");

const token = process.env.DISCORD_TOKEN;
if (!token) {
  console.error("Falta DISCORD_TOKEN en el archivo .env");
  process.exit(1);
}

const client = new Client({
  intents: [GatewayIntentBits.Guilds, GatewayIntentBits.GuildMessages, GatewayIntentBits.MessageContent]
});

const categories = [
  { name: "📌 INFORMACIÓN", channels: ["📢・anuncios", "📌・información", "📜・reglas", "🆕・actualizaciones", "📡・estado-de-botzi"] },
  { name: "🤖 BOTZI", channels: ["💬・chat-general", "❓・preguntas", "💡・sugerencias", "🐛・reportar-errores", "🎨・mostrar-tu-bot"] },
  { name: "💻 DESARROLLO", channels: ["📚・tutoriales", "🧩・recursos", "💻・ayuda-código", "🔧・soporte-técnico"] },
  { name: "🎫 SOPORTE", channels: ["🎫・crear-ticket", "📋・mis-tickets"] },
  { name: "🔊 VOZ", voice: true, channels: ["🔊・General", "💻・Desarrollo", "🎮・Comunidad"] },
  { name: "🔐 STAFF", channels: ["🔐・staff-chat", "📋・registros", "🚨・moderación", "⚙️・gestión-botzi"] },
  { name: "🤝 ALIANZAS", channels: ["🤝・allies", "📋・template-canales", "📢・anuncios-aliados", "💬・chat-aliados"] }
];

const roles = [
  "👑・Founder", "💎・Co-Founder", "⚙️・Administrador", "🛡️・Moderador",
  "🔧・Soporte", "🤖・BOTZI Team", "🌟・BOTZI Premium", "🚀・Creador",
  "💻・Desarrollador", "🎨・Diseñador", "👤・Miembro", "🆕・Nuevo",
  "🏆・Partner", "💜・Early Supporter", "🎁・Donador", "✅・Verificado",
  "📢・Anuncios", "🆕・Actualizaciones", "🎉・Eventos",
  "🤝・ALLYZ", "👑・ALLY MANAGER", "⭐・ALLY PARTNER", "BOTZI", "Bots de usuarios"
];

client.once("ready", () => {
  console.log(`BOTZI conectado como ${client.user.tag}`);
  client.user.setActivity("!botzi-setup");
});

client.on("messageCreate", async (message) => {
  if (!message.guild || message.author.bot || message.content.trim() !== "!botzi-setup") return;

  const guild = message.guild;
  if (!message.member.permissions.has(PermissionFlagsBits.ManageChannels) ||
      !message.member.permissions.has(PermissionFlagsBits.ManageRoles)) {
    return message.reply("Necesitas los permisos **Gestionar canales** y **Gestionar roles**.");
  }

  const me = await guild.members.fetchMe();
  if (!me.permissions.has(PermissionFlagsBits.ManageChannels) ||
      !me.permissions.has(PermissionFlagsBits.ManageRoles)) {
    return message.reply("BOTZI necesita los permisos **Gestionar canales** y **Gestionar roles**.");
  }

  if (process.env.BOTZI_GUILD_ID && process.env.BOTZI_GUILD_ID !== guild.id) {
    return message.reply("Este servidor no está autorizado para ejecutar la configuración.");
  }

  await message.reply("🤖 Empezando la configuración. Crearé lo que falte y no borraré nada existente.");

  let createdRoles = 0;
  let createdChannels = 0;

  for (const roleName of roles) {
    if (guild.roles.cache.some(role => role.name === roleName)) continue;
    try {
      await guild.roles.create({ name: roleName, reason: "Configuración inicial de BOTZI" });
      createdRoles++;
    } catch (error) {
      console.error("Error creando rol", roleName, error);
    }
  }

  for (const spec of categories) {
    let category = guild.channels.cache.find(
      channel => channel.type === ChannelType.GuildCategory && channel.name === spec.name
    );
    if (!category) {
      try {
        category = await guild.channels.create({
          name: spec.name,
          type: ChannelType.GuildCategory,
          reason: "Configuración inicial de BOTZI"
        });
      } catch (error) {
        console.error("Error creando categoría", spec.name, error);
        continue;
      }
    }

    for (const channelName of spec.channels) {
      const type = spec.voice ? ChannelType.GuildVoice : ChannelType.GuildText;
      const exists = guild.channels.cache.some(
        channel => channel.parentId === category.id && channel.name === channelName && channel.type === type
      );
      if (exists) continue;

      try {
        await guild.channels.create({
          name: channelName,
          type,
          parent: category.id,
          reason: "Configuración inicial de BOTZI"
        });
        createdChannels++;
      } catch (error) {
        console.error("Error creando canal", channelName, error);
      }
    }
  }

  const summary = `✅ Configuración finalizada. Roles nuevos: **${createdRoles}** · Canales nuevos: **${createdChannels}**. Revisa manualmente la privacidad y permisos de STAFF y ALIANZAS.`;
  await message.channel.send(summary);

  const logChannelId = process.env.BOTZI_LOG_CHANNEL_ID;
  if (logChannelId) {
    const logChannel = await guild.channels.fetch(logChannelId).catch(() => null);
    if (logChannel && logChannel.isTextBased()) {
      await logChannel.send(`🧾 BOTZI terminó la configuración en **${guild.name}**. ${summary}`).catch(console.error);
    }
  }
});

client.login(token);
