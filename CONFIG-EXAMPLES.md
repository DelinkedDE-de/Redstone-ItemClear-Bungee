# BungeeCord Plugin - Config Beispiele

## Standard Config

```yaml
# BungeeCord Plugin Config
webpanel:
  enabled: true
  api-url: "https://delinkedde.de/api/minecraft"
  api-key: ""  # Automatisch generiert beim ersten Start

# Server Discovery Settings
server-discovery:
  check-interval: 60       # Server-Check alle 60 Sekunden
  heartbeat-timeout: 120   # Server offline nach 120s ohne Heartbeat

# Liste der überwachten Server (leer = alle Server)
monitored-servers: []
```

---

## Monitored Servers

### Alle Server überwachen (Standard)

```yaml
monitored-servers: []
```

**Bedeutung:** BungeeCord überwacht ALLE Backend-Server die in der `config.yml` definiert sind.

---

### Nur bestimmte Server überwachen

```yaml
monitored-servers:
  - lobby
  - skyblock
  - creative
```

**Bedeutung:** Nur diese Server werden für WebPanel-Zugriff registriert.

**Wichtig:** Die Namen müssen EXAKT mit den Server-Namen in der BungeeCord `config.yml` übereinstimmen!

---

## Server Discovery Settings

### Check Interval

```yaml
server-discovery:
  check-interval: 60
```

**Bedeutung:** BungeeCord prüft alle 60 Sekunden welche Backend-Server registriert sind.

**Empfohlene Werte:**
- **Standard:** `60` (1 Minute)
- **Schnelle Updates:** `30` (30 Sekunden)
- **Weniger Last:** `120` (2 Minuten)

---

### Heartbeat Timeout

```yaml
server-discovery:
  heartbeat-timeout: 120
```

**Bedeutung:** Server gilt als offline wenn 120 Sekunden kein Heartbeat empfangen wurde.

**Empfohlene Werte:**
- **Standard:** `120` (2 Minuten)
- **Schnelle Detection:** `90` (1.5 Minuten)
- **Langsames Netzwerk:** `180` (3 Minuten)

**Wichtig:** Sollte mindestens 3x länger sein als das Heartbeat-Intervall vom Paper Plugin (30s)!

---

## Vollständige Beispiel-Config

### Setup für kleines Network (3 Server)

```yaml
webpanel:
  enabled: true
  api-url: "https://delinkedde.de/api/minecraft"
  api-key: ""  # Auto-generated

server-discovery:
  check-interval: 60
  heartbeat-timeout: 120

monitored-servers:
  - lobby
  - survival
  - creative
```

---

### Setup für großes Network (10+ Server)

```yaml
webpanel:
  enabled: true
  api-url: "https://delinkedde.de/api/minecraft"
  api-key: ""  # Auto-generated

server-discovery:
  check-interval: 90    # Weniger häufige Checks
  heartbeat-timeout: 180

# Nur wichtige Server überwachen
monitored-servers:
  - lobby
  - skyblock1
  - skyblock2
  - survival
  - creative
  - minigames
```

---

### Development/Testing Setup

```yaml
webpanel:
  enabled: true
  api-url: "http://localhost:3000/api/minecraft"  # Lokale API
  api-key: ""  # Auto-generated

server-discovery:
  check-interval: 30     # Schnellere Updates
  heartbeat-timeout: 90  # Kürzerer Timeout

monitored-servers: []  # Alle Server
```

---

## BungeeCord config.yml Integration

### Beispiel: BungeeCord config.yml

```yaml
# BungeeCord config.yml
servers:
  lobby:
    motd: '&aLobby Server'
    address: localhost:25566
    restricted: false

  survival:
    motd: '&eSurvival Server'
    address: localhost:25567
    restricted: false

  creative:
    motd: '&bCreative Server'
    address: localhost:25568
    restricted: false
```

### Entsprechende Paper Plugin Configs:

**Lobby Server (`lobby/plugins/Redstone-ItemClear/config.yml`):**
```yaml
webpanel:
  hostname: "play.delinkedde.de"
  bungee-name: "lobby"     # ← Muss mit BungeeCord config.yml übereinstimmen!
  display-name: ""         # Leer = "Lobby" (auto-generiert)
```

**Survival Server (`survival/plugins/Redstone-ItemClear/config.yml`):**
```yaml
webpanel:
  hostname: "play.delinkedde.de"
  bungee-name: "survival"  # ← Muss mit BungeeCord config.yml übereinstimmen!
  display-name: ""         # Leer = "Survival" (auto-generiert)
```

**Creative Server (`creative/plugins/Redstone-ItemClear/config.yml`):**
```yaml
webpanel:
  hostname: "play.delinkedde.de"
  bungee-name: "creative"  # ← Muss mit BungeeCord config.yml übereinstimmen!
  display-name: ""         # Leer = "Creative" (auto-generiert)
```

---

## Troubleshooting

### Server wird nicht erkannt

**Problem:** `/ricbungee list` zeigt Server nicht an

**Lösung:**

1. Prüfe `monitored-servers` Liste (leer oder Server enthalten?)
2. Prüfe Paper Plugin `bungee-name` stimmt mit BungeeCord Server-Name überein
3. Prüfe Paper Plugin sendet Plugin Messages (Check Paper logs)
4. Restart Backend-Server

**Beispiel Log (erfolgreich):**
```
[INFO] ✓ Backend-Server registriert: lobby
[INFO] ✓ Backend-Server registriert: survival
```

---

### Heartbeat Timeout

**Problem:** Server wird als offline markiert obwohl online

**Lösung:**

1. Erhöhe `heartbeat-timeout` in config.yml:
   ```yaml
   server-discovery:
     heartbeat-timeout: 180  # 3 Minuten
   ```

2. Prüfe Netzwerk-Latenz zwischen BungeeCord und Backend

3. Check Backend-Server Logs für Heartbeat-Messages

---

### API Key fehlt

**Problem:** "BungeeCord API key missing" Error

**Lösung:**

1. Lass das Plugin beim Start automatisch registrieren
2. Check `api-key` in config.yml wurde generiert
3. Bei Problemen: Lösche `api-key` und starte neu

**Beispiel Log (erfolgreich):**
```
[INFO] ✓ BungeeCord registered with API successfully
[INFO] API Key: abc123...
```

---

## Migration von Standalone Setup

### Von: Einzelne Server → Zu: BungeeCord Network

**Schritt 1:** BungeeCord Plugin installieren
```
BungeeCord/
  plugins/
    Redstone-ItemClear-Bungee.jar
```

**Schritt 2:** Backend-Server Configs aktualisieren
```yaml
# Vorher (Standalone):
webpanel:
  hostname: "play.delinkedde.de"
  display-name: "Mein Server"

# Nachher (BungeeCord):
webpanel:
  hostname: "play.delinkedde.de"
  bungee-name: "lobby"      # NEU!
  display-name: ""          # Leer lassen für Auto-Generation
```

**Schritt 3:** User müssen sich NEU verifizieren
- Alte Verifizierungen bleiben gültig
- Neue Verifizierung via `/ricbungee verify <code>` gilt für ALLE Server

---

## Best Practices

### ✅ Empfohlen:

1. **Monitored Servers:**
   - Leer lassen für kleine Networks (< 5 Server)
   - Explizit definieren für große Networks (> 10 Server)

2. **Heartbeat Timeout:**
   - Mindestens 3x das Backend Heartbeat-Intervall (30s → 90s minimum)
   - Erhöhe bei langsamen Netzwerken

3. **Server-Namen:**
   - Kurze, eindeutige Namen (lobby, survival, creative)
   - Keine Sonderzeichen oder Leerzeichen
   - Konsistent zwischen BungeeCord und Paper Configs

4. **Permissions:**
   - Nutze LuckPerms mit Sync über Backend-Server
   - Permission `redstoneitemclear.webpanel` auf ALLEN Servern vergeben

### ❌ Vermeiden:

1. **Zu kurze Timeouts:**
   ```yaml
   heartbeat-timeout: 30  # ❌ ZU KURZ! Backend hat 30s Intervall
   ```

2. **Ungenaue Server-Namen:**
   ```yaml
   # BungeeCord config.yml
   servers:
     lobby-server:  # ← Name in BungeeCord

   # Paper config.yml
   bungee-name: "lobby"  # ❌ FALSCH! Muss "lobby-server" sein
   ```

3. **API URL ändern ohne Grund:**
   ```yaml
   api-url: "http://..."  # ❌ Nur für Development/Self-Hosting
   ```

---

## Support

Bei Problemen:
- GitHub Issues: https://github.com/DelinkedDE-de/Redstone-ItemClear
- Discord: DelinkedDE
- Website: https://delinkedde.de
