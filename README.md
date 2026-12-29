# Homeify – your Home Assistant dashboard in Android Auto

**[English](#english)** · **[Deutsch](#deutsch)**

Shows your **Home Assistant dashboard** on the **Android Auto** car display – in **split screen next to Google Maps**.
The app only stores the server address and your login; dashboard, theme, cards and views come **live from Home
Assistant**. Change something in Home Assistant and you see it in the car right away – no app update needed.

![Homeify: Home Assistant dashboard in Android Auto next to the map](docs/auto-zuhause.png)

**Download:** [latest release](https://github.com/tbreitha/homeify/releases/latest) (`Homeify-<version>.apk`) ·
Installation for the car: [English](#installation-for-android-auto) / [Deutsch](#installation-für-android-auto) ·
Sister project: [Watchify – IPTV & Jellyfin for Android Auto](https://github.com/tbreitha/watchify-aa)

## English

The app itself is in German; menu names are given in German with the English meaning.

### Features

- **Your dashboard, unchanged:** default dashboard of your Home Assistant user, including custom cards (Mushroom,
  ApexCharts, card-mod …), themes and animated backgrounds. The sidebar is hidden in the car; ☰ opens it.
- **Split screen** next to Google Maps (Android Auto projection app, like Fermata Auto / Watchify).
- **Only address + login in the app:** the login is done on Home Assistant's own login page; the app keeps only the
  session that Home Assistant issues (no password is stored). *Abmelden* (log out) removes it.
- Dead spot? The app shows a notice and retries automatically.
- **Built-in updates from GitHub:** *Nach Updates suchen* (check for updates; also automatically every 12 hours at
  startup). The new APK is downloaded, verified by SHA-256 and handed straight to **KingInstaller** so the app stays
  visible in the car.

### Setup

1. Install the APK from the [releases](https://github.com/tbreitha/homeify/releases/latest) with KingInstaller (see below).
2. Open Homeify on the phone and enter your **Home Assistant address** – ideally one that also works on the road (e.g.
   `https://ha.example.com` via Nabu Casa or your own reverse proxy).
3. Tap **Anmelden** (log in) and sign in on the Home Assistant login page with “Keep me logged in”.
4. In Android Auto, turn on “Homeify” under **Customize launcher**.

You choose which dashboard is shown in Home Assistant: *Profile → Default dashboard* (or for the whole system under
*Settings → Dashboards*). Large tiles and the Sections layout work well in the car.

### Installation for Android Auto

With a cable and most wireless adapters, Android Auto shows projection apps that do not come from the Play Store
**only** if the Play Store is recorded as the installation source. “Unknown sources” in the Android Auto developer
settings is not enough for this. Without root it works with **[KingInstaller](https://github.com/fcaronte/KingInstaller)** via
**[Shizuku](https://github.com/RikkaApps/Shizuku)** (on recent Android versions [Shizuku-Next](https://github.com/rushiranpise/Shizuku-Next)):

1. Install [Shizuku-Next](https://github.com/rushiranpise/Shizuku-Next), turn on “Wireless debugging” in the developer options, then pair and start it.
2. Install [KingInstaller](https://github.com/fcaronte/KingInstaller) and grant it permission in [Shizuku-Next](https://github.com/rushiranpise/Shizuku-Next).
3. Install `Homeify-<version>.apk` with [KingInstaller](https://github.com/fcaronte/KingInstaller): try the classic method first,
   otherwise turn on the “Shizuku Trick” switch.

- Detailed step-by-step guide (applies to Homeify as well):
  [Watchify – ANDROID-AUTO.en.md](https://github.com/tbreitha/watchify-aa/blob/main/ANDROID-AUTO.en.md).
- **Always install updates from within the app** (*Nach Updates suchen*) or with KingInstaller. A normal installation
  (tapping the file, another store) breaks the entry – the app is then missing in the car until it is installed with
  KingInstaller again.
- The app shows whether it is installed correctly (“✓ Richtig installiert” = installed correctly, “⚠ Normal
  installiert” = installed the normal way).

### Please note

- Not an official Home Assistant project.
- Please do not operate it yourself while driving – the dashboard is meant for reading; switch things while parked or
  let a passenger do it.
- The Android Auto part uses the projection interface (`aauto.aar`), like [Fermata Auto](https://github.com/AndreyPavlenko/Fermata).

### Building it yourself

```
REV=<n> packaging/baue-apk.sh     # signed APK in out/ (signing key in ~/.android-keys)
```

Kotlin, no dependencies other than AndroidX Core/WebKit/AppCompat.

*Keywords: Home Assistant Android Auto, Home Assistant dashboard car, Lovelace Android Auto, smart home Android Auto,
Android Auto split screen, Android Auto WebView, Kotlin.*

---

## Deutsch

**Homeify** zeigt dein **Home-Assistant-Dashboard** auf dem Autodisplay mit **Android Auto** – im **geteilten Bildschirm
neben Google Maps**. In der App stehen nur die Serveradresse und deine Anmeldung; Dashboard, Theme, Karten und Ansichten
kommen **live aus Home Assistant**. Änderst du dort etwas, siehst du es sofort im Auto, ganz ohne App-Update.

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

Ohne Root geht das mit **[KingInstaller](https://github.com/fcaronte/KingInstaller)** über **[Shizuku](https://github.com/RikkaApps/Shizuku)**
(auf neuen Android-Versionen [Shizuku-Next](https://github.com/rushiranpise/Shizuku-Next)):

1. [Shizuku-Next](https://github.com/rushiranpise/Shizuku-Next) installieren, in den Entwickleroptionen „Kabelloses Debugging“ einschalten, koppeln und starten.
2. [KingInstaller](https://github.com/fcaronte/KingInstaller) installieren und ihm in [Shizuku-Next](https://github.com/rushiranpise/Shizuku-Next) die Berechtigung erteilen.
3. `Homeify-<version>.apk` mit [KingInstaller](https://github.com/fcaronte/KingInstaller) installieren: zuerst die klassische Methode, sonst mit dem
   Schalter „Shizuku Trick“.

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

## Licence / Lizenz

[GPL-3.0](LICENSE)
