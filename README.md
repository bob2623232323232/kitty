# Obey

Client-side Fabric mod for Minecraft **1.21.11**. Pick friends from your server's player list; when one of them says
**sit**, **lay down**, **jump**, **spin**... in chat, your player does it.

Open the panel with **O** (rebind in Controls > Misc > "Open Obey").

## How it works
- **Friends tab**: click players that are online to pick them, or type a name and press Add. Only picked friends are obeyed.
- **Commands tab**: rules are "phrase -> action". Defaults: sit / sit down, lay down / lie down / lay, stand up / get up / stand.
  Add your own phrases, switch rules off, or press Test.
- **Settings tab**: wait time, optional trigger word (e.g. `obey`), plugin-chat reading, notice, theme, and optional server commands.

Actions: **Sit**, **Lay down**, **Stand up**, plus **Command** (run any chat command) and **Say**.
The mod adds `/sit`, `/lay` and `/stand` itself, so no server plugin is needed. Sit bends your legs and lowers your model, Lay
lays your player flat; both also hold your crouch. This is client side: **you** see the full pose (press F5 for third person),
other players just see you crouching. The pose ends when a friend says stand up or you press a movement key.
Optional: if your server has real /sit, /lay or /stand (GSit...), put them in Settings > Server commands and friends' orders use those.

Normal chat is trusted by sender. For chat that server plugins format ("[VIP] Alex: sit") the line must start with the
friend's name (after rank tags), so other players can't fake it by typing a friend's name mid-message.

## Building
`gradle build` (Java 21, Loom 1.14, Mojang names). The jar is `build/libs/obey.jar`. The GitHub Action in
`.github/workflows/build.yml` builds it on every push and uploads the jar as an artifact.
Config is saved to `config/obey.json`.
