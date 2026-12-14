# Hazri (حاضری)

A very simple Android app for a shop or workshop owner who can't read: daily attendance of
employees and the pocket money given to them. Everything is pictures, colours, numbers and
sounds, in Urdu or English, with light and dark modes.

## Install

Every push to `main` builds the app on GitHub Actions. Open the **Releases** page of this repo,
download `Hazri.apk` from **Hazri (latest build)** and open it on the phone. Allow "Install
unknown apps" when Android asks. New builds install over the old one and keep all records.

The repo is private, so you need to be signed in to GitHub to download. To put it on the
owner's phone, download it on yours and send the file (for example on WhatsApp as a document).

## What it does

- **Attendance (حاضری):** each employee's face with a big green ✓ and red ✗. "All present" marks
  everyone left. Past days can be viewed; changing them is locked unless allowed in Settings.
- **Pocket money (جیب خرچ):** tap a face, tap banknote buttons (10 to 5,000) or type another
  amount, then the big green ✓. Undo and delete everywhere.
- **Month (حساب):** per employee, a coloured calendar of present and absent days and the pocket
  money total.
- **Employees (ملازمین):** add with a photo (camera or gallery) or a drawn face; delete goes to
  the trash, where they can be restored or deleted forever.
- **Settings (ترتیبات):** language, light/dark, sound, past-day lock, extra money buttons,
  Google Drive backup.
- Sounds on every tap, and spoken Urdu when the phone has an Urdu voice in its speech engine.

## Google Drive backup: one-time setup

Hazri saves a zip of everything to a "Hazri backups" folder in the owner's Drive every day and a
few minutes after each change, and can restore it on a new phone. It only sees the files it
made (the `drive.file` permission). Google needs to know the app once:

1. Open [Google Cloud Console](https://console.cloud.google.com/) and create a project (or use
   the one you made for Daur).
2. **APIs & Services › Library:** enable **Google Drive API**.
3. **Google Auth Platform (OAuth consent screen):** External, app name "Hazri", your email.
   Under **Data access** add the scope `.../auth/drive.file`. Under **Audience**, press
   **Publish app** (drive.file needs no review), or add the owner's Gmail as a test user.
4. **Clients › Create client › Android:**
   - Package name: `com.hazri.app`
   - SHA-1: `AB:20:02:C3:B7:7B:78:04:38:D9:66:27:51:5F:D6:64:D3:63:E5:0B`

That's all. In the app: Settings › Connect Google Drive. Until this is done, the app shows
"code 10" when connecting; everything else works. Android's own automatic backup to the phone's
Google account is on as well.

## Build

Kotlin, Jetpack Compose. `./gradlew assembleDebug` with JDK 17. The signing key
(`app/hazri.keystore`) is kept in this repo so updates install over each other: keep the repo
private.

Fonts: Noto Nastaliq Urdu and Rubik, SIL Open Font License (`app/src/main/assets/*-OFL.txt`).
