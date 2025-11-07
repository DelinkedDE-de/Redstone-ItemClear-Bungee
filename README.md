# Redstone ItemClear - BungeeCord Plugin

## 🎯 Übersicht

BungeeCord Plugin für **Multi-Server WebPanel Support**. Ermöglicht:
- ✅ **Eine Verifizierung** für ALLE Backend-Server
- ✅ Automatische Server-Erkennung
- ✅ Zentrale Permission-Verwaltung
- ✅ Two-Way Communication mit Backend-Servern

---

## 📋 Voraussetzungen

### BungeeCord Setup:
```yaml
# BungeeCord config.yml
online_mode: true  # ✅ MUSS AUF TRUE SEIN!
ip_forward: true   # ✅ Für UUID-Forwarding
```

### Backend Server:
```yaml
# Backend Server spigot.yml
settings:
  bungeecord: true  # ✅ MUSS AUF TRUE SEIN

# Backend Server server.properties
online-mode=false  # ✅ MUSS AUF FALSE SEIN (Auth läuft auf BungeeCord)
```

---

## 🔧 Installation



### 1. Installation

1. JAR in `plugins/` Ordner von BungeeCord kopieren
2. BungeeCord neu starten
3. Config wird automatisch erstellt

### 2. Backend Server

Stelle sicher dass **alle** Backend-Server das **Redstone-ItemClear Paper Plugin** installiert haben!

**Backend Server Config (`config.yml`):**
```yaml
webpanel:
  hostname: "play.delinkedde.de"
  # BungeeCord Server Name - MUSS mit BungeeCord config.yml übereinstimmen!
  bungee-name: "lobby"    # Für Lobby-Server
  # bungee-name: "survival"  # Für Survival-Server
  # bungee-name: "creative"  # Für Creative-Server
  display-name: ""  # Leer lassen = automatisch aus bungee-name generiert
```

**Wichtig:** Der `bungee-name` muss EXAKT mit dem Server-Namen in der BungeeCord `config.yml` übereinstimmen!

---

## ⚙️ Konfiguration

### `plugins/Redstone-ItemClear-Bungee/config.yml`

```yaml
webpanel:
  enabled: true
  api-url: "https://delinkedde.de/api/minecraft"
  api-key: ""  # Auto-generated

server-discovery:
  check-interval: 60       # Server-Check alle 60 Sekunden
  heartbeat-timeout: 120   # Server offline nach 120s ohne Heartbeat

monitored-servers: []  # Leer = alle Server überwachen
# Optional: Nur bestimmte Server:
# monitored-servers:
#   - lobby
#   - skyblock
#   - creative
```

---

## 🎮 Commands

### Für Spieler:

| Command | Beschreibung | Permission |
|---------|--------------|------------|
| `/ricbungee verify <code>` | Code verifizieren (für ALLE Server!) | - |
| `/ricbungee list` | Zeigt registrierte Backend-Server | - |
| `/ricbungee info` | Zeigt Account-Info & Anleitung | - |
| `/ricbungee help` | Zeigt Hilfe | - |

### Für Admins:

| Command | Beschreibung | Permission |
|---------|--------------|------------|
| `/ricbungee reload` | Config neu laden | `redstoneitemclear.admin` |

### Aliases:
- `/bungeewebpanel`
- `/bpanel`

**Wichtig:** Die Verifizierung über `/ricbungee verify` funktioniert auf **jedem** Backend-Server im Network und gilt dann automatisch für **alle** Server wo der Spieler die Permission `redstoneitemclear.webpanel` hat!

---

## 📡 Plugin Messaging

### Channels:

Das BungeeCord Plugin kommuniziert mit Backend-Servern über Plugin Messages:

**Backend → BungeeCord:**
- `redstone:register` - Server registriert sich beim Start
- `redstone:unregister` - Server deregistriert sich beim Stoppen
- `redstone:heartbeat` - Server sendet Heartbeat (alle 30s)

**BungeeCord → Backend:**
- Noch keine direkten Messages (zukünftig für Permission-Queries)

---

## 🔄 Workflow

### User Login Flow:

1. **User geht auf:** `https://delinkedde.de/minecraft-login.html`

2. **Username eingeben:** z.B. `DelinkedDE`

3. **Code erhalten:** z.B. `AB12CD`

4. **In Minecraft eingeben (auf IRGENDEINEM Server):**
   ```
   /ricbungee verify AB12CD
   ```

5. **BungeeCord macht:**
   - Verifiziert Code mit API
   - Checkt ALLE Backend-Server
   - Findet Server wo User Permission `redstoneitemclear.webpanel` hat
   - Registriert User für ALLE diese Server
   - Übermittelt `server_id` und `bungee_name` Mapping an API

6. **User wird eingeloggt und sieht:**
   - Dashboard mit ALLEN Servern wo er Permission hat (nach `display-name`/`bungee-name`)
   - Live TPS von allen Servern
   - Problem Zones von allen Servern
   - Server-Namen werden automatisch aus `bungee-name` generiert (z.B. "lobby" → "Lobby")

---

## 🏗️ Architektur

```
User → BungeeCord (online_mode: true)
         ↓
   [BungeeCord Plugin]
         ↓
   ┌─────┴─────┬─────────┬─────────┐
   ↓           ↓         ↓         ↓
Backend 1  Backend 2  Backend 3  Backend 4
(offline)  (offline)  (offline)  (offline)
   ↓           ↓         ↓         ↓
[Paper]    [Paper]   [Paper]   [Paper]
[Plugin]   [Plugin]  [Plugin]  [Plugin]
   ↓           ↓         ↓         ↓
Heartbeat  Heartbeat Heartbeat Heartbeat
   └─────┬─────┴─────────┴─────────┘
         ↓
   [BungeeCord]
         ↓
    [Web API]
```

---

## 🔒 Security

### Online Mode Check:

Beim Start prüft das Plugin automatisch ob BungeeCord `online_mode: true` hat.

**Bei `online_mode: false`:**
```
═══════════════════════════════════════════
  FEHLER: Unsichere Konfiguration!
═══════════════════════════════════════════
BungeeCord online_mode ist FALSE!

Das MUSS so sein:
  online_mode: true in config.yml

Sonst können Spieler UUIDs faken!
Plugin wird DEAKTIVIERT!
═══════════════════════════════════════════
```

---

## 📊 Features

### ✅ Implementiert:

- ✅ Auto-Detection von Backend-Servern mit Plugin
- ✅ Heartbeat-System (erkennt Servercrash)
- ✅ Zentrale Code-Verifizierung (Ein Login für alle Server!)
- ✅ Multi-Server Registration mit `bungee_name` Mapping
- ✅ Auto Display-Name Generation aus `bungee-name`
- ✅ Config Reload
- ✅ Security Check (Online Mode)
- ✅ Plugin Messaging (Register/Unregister/Heartbeat)
- ✅ Server List Command
- ✅ Server ID Resolution (Backend `server_id` ↔ BungeeCord `server-name`)

### 🔜 Geplant (zukünftig):

- Permission-Check via Plugin Messages
- Detaillierte Server-Status
- TPS-Aggregation über BungeeCord
- Cross-Server Notifications

---

## 🐛 Troubleshooting

### Backend-Server wird nicht erkannt:

**Problem:** `/ricbungee list` zeigt Server nicht an

**Lösung:**
1. Prüfe ob Backend-Server das **Paper Plugin** installiert hat
2. Prüfe `spigot.yml`: `settings.bungeecord: true`
3. Prüfe `server.properties`: `online-mode=false`
4. Restart Backend-Server
5. Check BungeeCord logs für "Backend-Server registriert" Message

### Code-Verifizierung schlägt fehl:

**Problem:** Verification failed trotz gültigem Code

**Mögliche Ursachen:**
1. BungeeCord hat keinen API Key → Check config.yml
2. API nicht erreichbar → Check Network/Firewall
3. Backend-Server haben kein Plugin → Siehe oben

### Heartbeat Timeout:

**Problem:** "Backend-Server timeout" in Logs

**Lösung:**
- Server ist wahrscheinlich abgestürzt oder offline
- Check Backend-Server Status
- Erhöhe `heartbeat-timeout` in config.yml wenn Netzwerk langsam

---

## 📝 Logs

### Wichtige Log-Messages:

```
✓ Backend-Server registriert: skyblock
```
✅ Backend-Server erfolgreich erkannt

```
✗ Backend-Server deregistriert: skyblock
```
ℹ️ Backend-Server normal heruntergefahren

```
⚠ Backend-Server timeout: skyblock
```
⚠️ Server sendet keine Heartbeats mehr (Crash/Offline)

```
✓ BungeeCord registered with API successfully
```
✅ BungeeCord erfolgreich bei Web-API registriert

---

## 🔗 Integration mit Paper Plugin

### Paper Plugin muss:

1. **Plugin Messages senden:**
   ```java
   // onEnable() - Nach erstem Spieler-Join
   ByteArrayDataOutput out = ByteStreams.newDataOutput();
   out.writeUTF(serverName);     // BungeeCord server name
   out.writeUTF(serverId);       // Unique server_id vom Paper Plugin
   sendPluginMessage("redstone:register", out.toByteArray());

   // onDisable()
   sendPluginMessage("redstone:unregister", serverName);

   // Alle 30 Sekunden
   sendPluginMessage("redstone:heartbeat", serverName);
   ```

2. **BungeeCord Mode haben:**
   ```yaml
   # spigot.yml
   settings:
     bungeecord: true
   ```

3. **Offline Mode sein:**
   ```properties
   # server.properties
   online-mode=false
   ```

4. **WebPanel Config:**
   ```yaml
   # config.yml vom Paper Plugin
   webpanel:
     hostname: "play.delinkedde.de"
     bungee-name: "lobby"  # MUSS mit BungeeCord config.yml übereinstimmen!
     display-name: ""      # Optional, auto-generiert aus bungee-name
   ```

---

## 💡 Best Practices

### Empfohlenes Setup:

1. **BungeeCord:**
   - `online_mode: true`
   - `ip_forward: true`
   - Dieses Plugin installiert

2. **Alle Backend-Server:**
   - Paper Plugin installiert
   - `bungeecord: true` in spigot.yml
   - `online-mode=false` in server.properties

3. **Permissions:**
   - Permission `redstoneitemclear.webpanel` auf ALLEN Servern vergeben
   - Am besten via LuckPerms mit Sync über Backend-Server

4. **Monitoring:**
   - Check BungeeCord Logs regelmäßig
   - Beobachte `/ricbungee list` für Server-Status

---

## 🎓 Entwickler-Info

### Klassen-Struktur:

```
RedstoneItemClearBungee (Main Class)
├── ServerManager           - Tracked Backend-Server
├── WebPanelManager        - API Communication
├── PluginMessageListener  - Plugin Messages
└── WebPanelCommand        - Commands
```

### Dependencies:

- **BungeeCord API:** 1.20-R0.2
- **GSON:** 2.10.1 (included in JAR)

### Build System:

- **Gradle 8.8**
- Fat JAR mit Dependencies
- Java 17+

---

## 📞 Support

Bei Problemen:
- GitHub Issues: https://github.com/DelinkedDE-de/Redstone-ItemClear
- Discord: DelinkedDE
- Website: https://delinkedde.de

---

**Entwickelt für professionelle Minecraft Networks mit Multi-Server Setup**

**Copyright © 2025 delinkedde.de - Alle Rechte vorbehalten**

---

## Hinweise zur Backend-Integration (Plugin Messaging)

- Backend-Server (Paper/Spigot) senden Plugin-Messages an BungeeCord:
  - `redstone:register` (bei erstem Spieler online/kurz nach Start)
  - `redstone:heartbeat` (alle 30s, solange mindestens ein Spieler online ist)
  - `redstone:unregister` (bei Server-Stop, wenn ein Spieler online ist)
- Stelle sicher, dass der Backend-Servername dem in der Bungee-Config entspricht:
  - Entweder `server.properties` → `server-name=<BungeeServerName>`
  - Oder im Redstone-ItemClear Server-Plugin optional `bungeecord.server-name` setzen
- Falls die Namen nicht übereinstimmen, kann der Server vom Bungee-Plugin nicht korrekt zugeordnet werden.
