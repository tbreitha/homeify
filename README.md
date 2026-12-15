# Homeify – your Home Assistant dashboard in Android Auto

Shows your **Home Assistant dashboard** on the **Android Auto** car display – in **split screen next to Google Maps**.
The app only stores the server address and your login; dashboard, theme, cards and views come **live from Home
Assistant**. Change something in Home Assistant and you see it in the car right away – no app update needed.

![Homeify: Home Assistant dashboard in Android Auto next to the map](docs/auto-zuhause.png)

**Download:** [latest release](https://github.com/tbreitha/homeify/releases/latest) (`Homeify-<version>.apk`) ·
Installation for the car: [see below](#installation-für-android-auto) ·
Sister project: [Watchify – IPTV & Jellyfin for Android Auto](https://github.com/tbreitha/watchify-aa)

## About (English)

- **Your dashboard, unchanged:** default dashboard of your Home Assistant user, including custom cards (Mushroom,
  ApexCharts, card-mod …), themes and animated backgrounds. The sidebar is hidden in the car; ☰ opens it.
- **Split screen** next to Google Maps (Android Auto projection app, like Fermata Auto / Watchify).
- **Only address + login in the app:** the login is done on Home Assistant's own login page; the app keeps only the
  session that Home Assistant issues (no password is stored). *Log out* removes it.
- Dead spot? The app shows a notice and retries automatically.
- **Built-in updates from GitHub**, handed straight to KingInstaller so the app stays visible in the car.
- Not an official Home Assistant app. Operate the dashboard only while parked or let a passenger do it.

*Keywords: Home Assistant Android Auto, Home Assistant dashboard car, Lovelace Android Auto, smart home Android Auto,
Android Auto split screen, Android Auto WebView, Kotlin.*

---

## Deutsch

**Homeify** zeigt dein Home-Assistant-Dashboard im Auto – im geteilten Bildschirm neben der Karte.

| Zuhause | Klima | Energie |
| --- | --- | --- |
| ![Übersicht](docs/auto-zuhause.png) | ![Klima](docs/auto-klima.png) | ![Energie](docs/auto-energie.png) |

*(Beispiel-Dashboard; persönliche Angaben unkenntlich gemacht.)*

### Funktionen

- **Alles kommt aus Home Assistant:** Standard-Dashboard deines HA-Benutzers mit allen Ansichten, Karten (auch HACS-
  Karten wie Mushroom, ApexCharts, card-mod), Theme und Animated Background. Änderungen in HA sind sofort im Auto zu
  sehen.
- **In der App stehen nur Adresse und Anmeldung.** Angemeldet wird auf der Login-Seite von Home Assistant; die App
  behält nur die Sitzung, die Home Assistant ausstellt – kein Passwort. *Abmelden* löscht sie.
- **Geteilter Bildschirm** neben Google Maps; die HA-Seitenleiste ist im Auto ausgeblendet (☰ öffnet sie).
- **Funkloch:** Hinweis und automatischer neuer Versuch nach 10 Sekunden; das HA-Frontend verbindet sich selbst neu.
- **Updates von GitHub:** *Nach Updates suchen* (und automatisch alle 12 Stunden beim Start). Die neue APK wird
  geladen, per SHA-256 geprüft und direkt an **KingInstaller** übergeben – so bleibt die App im Auto sichtbar.

### Einrichten

1. APK aus den [Releases](https://github.com/tbreitha/homeify/releases/latest) mit KingInstaller installieren (siehe unten).
2. Homeify am Handy öffnen, die **Home-Assistant-Adresse** eintragen – am besten die, die auch unterwegs erreichbar
   ist (z. B. `https://ha.example.de` über Nabu Casa oder einen eigenen Reverse Proxy).
3. **Anmelden** tippen und auf der HA-Login-Seite mit „Angemeldet bleiben“ anmelden.
4. In Android Auto unter **Launcher anpassen** „Homeify“ einschalten.

Welches Dashboard angezeigt wird, stellst du in Home Assistant ein: *Profil → Standard-Dashboard* (oder systemweit
unter *Einstellungen → Dashboards*). Für das Auto eignen sich große Kacheln und das Sections-Layout.

### Installation für Android Auto

Android Auto zeigt Projektions-Apps, die nicht aus dem Play Store kommen, per Kabel und mit den meisten Funkadaptern
**nur**, wenn als Installationsquelle der Play Store eingetragen ist. Das „Unbekannte Quellen“ in den
Android-Auto-Entwickleroptionen reicht dafür nicht.

- Ohne Root geht das mit **[KingInstaller](https://github.com/fcaronte/KingInstaller)** über
  **[Shizuku](https://github.com/RikkaApps/Shizuku)** (auf neuen Android-Versionen
  [Shizuku-Next](https://github.com/rushiranpise/Shizuku-Next/releases)).
- Ausführliche Schritt-für-Schritt-Anleitung (gilt für Homeify genauso):
  [Watchify – ANDROID-AUTO.md](https://github.com/tbreitha/watchify-aa/blob/main/ANDROID-AUTO.md).
- **Updates immer über die App** (*Nach Updates suchen*) bzw. KingInstaller installieren. Ein normales Installieren
  (Datei antippen, anderer Store) macht den Eintrag kaputt – dann fehlt die App im Auto, bis sie wieder mit
  KingInstaller installiert wird.
- Die App zeigt selbst an, ob sie richtig installiert ist („✓ Richtig installiert“ bzw. „⚠ Normal installiert“).

### Hinweise

- Kein offizielles Home-Assistant-Projekt.
- Bitte während der Fahrt nicht selbst bedienen – das Dashboard ist zum Ablesen gedacht; Schalten im Stand oder
  durch Mitfahrer.
- Der Android-Auto-Teil nutzt die Projektions-Schnittstelle (`aauto.aar`), wie [Fermata Auto](https://github.com/AndreyPavlenko/Fermata).

### Selbst bauen

```
REV=<n> packaging/baue-apk.sh     # signierte APK nach out/ (Signaturschlüssel in ~/.android-keys)
```

Kotlin, keine weiteren Abhängigkeiten außer AndroidX Core/WebKit/AppCompat.

## Lizenz

[GPL-3.0](LICENSE)
