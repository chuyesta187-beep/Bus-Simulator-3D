# BOTZI Discord Setup (Java)

Este proyecto es un bot de Discord independiente, guardado en la carpeta `botzi-discord/` para no alterar el simulador Bus Simulator 3D que está en la raíz del repositorio.

## Requisitos
- Java 21
- Maven 3.9+
- Bot creado en Discord Developer Portal

## Configurar y ejecutar
1. Crea un bot en https://discord.com/developers/applications.
2. Copia su token y guárdalo como variable de entorno `DISCORD_TOKEN`. No publiques el token.
3. Activa **Message Content Intent** en la sección Bot del Developer Portal.
4. Invita BOTZI al servidor con permisos **Manage Channels**, **Manage Roles**, **View Channels** y **Send Messages**.
5. Asegúrate de que el rol de BOTZI esté por encima de los roles que debe crear.
6. Desde esta carpeta ejecuta:
   ```bash
   mvn package
   java -jar target/botzi-discord-setup-1.0.0.jar
   ```
7. En el servidor escribe `!botzi-setup`.

## Qué crea
- 7 categorías.
- 27 canales (24 de texto y 3 de voz).
- 24 roles.

El comando es idempotente en lo básico: omite nombres que ya existen y no borra canales ni roles. Los roles se crean sin permisos elevados para evitar conceder privilegios automáticamente. Configura manualmente permisos de STAFF, ALIANZAS y jerarquía en Discord antes de abrir el servidor.

## Variables opcionales
- `BOTZI_LOG_CHANNEL_ID`: canal donde enviar un aviso de finalización (por defecto, el ID indicado en el proyecto).
- `BOTZI_GUILD_ID`: limita el comando a un servidor específico.
