# RemoteCam — watch your Android phone's camera from your Mac, over the internet

Install the app on your Android phone, open a small viewer page on your Mac, type
the 4-digit code the phone shows — and you see the phone's camera + hear its audio
**live, even on completely different networks** (phone on mobile data, Mac on WiFi).

- No USB cable.
- No Android Studio on your Mac (the APK is built for you in the cloud).
- Works across different networks (uses free internet signaling + relay).

```
  [ Android phone app ]            internet (WebRTC)            [ Mac browser ]
  camera + mic  ───────▶  free signaling + TURN relay  ───────▶  viewer.html
```

---

## PART 1 — Get the installable APK (built in the cloud, ~5 min)

You'll push this project to a free GitHub repo; GitHub compiles the `.apk` for you.

1. Make a free account at https://github.com (skip if you have one).
2. Click **+ → New repository**. Name it `RemoteCam`, leave everything else default,
   **do not** tick "Add a README". Click **Create repository**.
3. On the new repo page, click **"uploading an existing file"**.
4. Unzip `RemoteCamApp.zip` on your Mac. Open the unzipped folder, select **everything
   inside** it (the `app`, `gradle`, `.github` folders and the `.gradle`/`settings`
   files) and drag them into the GitHub upload box.
   - ⚠️ macOS hides the **`.github`** folder (it starts with a dot). In Finder press
     **Cmd + Shift + .** (period) to reveal hidden folders, then include it. The build
     will NOT run without it.
5. Click **Commit changes**.
6. Go to the **Actions** tab. A job called **Build APK** starts automatically. Wait
   for the green ✓ (about 3–5 min the first time).
7. Click that finished run → scroll to **Artifacts** → download **RemoteCam-apk**.
   It's a zip; unzip it to get **`app-debug.apk`**.

(To rebuild later after any change: re-upload the changed file, or use the Actions
tab → Build APK → **Run workflow**.)

## PART 2 — Install it on the phone (no USB)

1. Send `app-debug.apk` to the phone — Google Drive, WhatsApp to yourself, or email.
2. On the phone, tap the file to install. Android will ask to allow **"install unknown
   apps"** for whatever app you opened it from — allow it, then tap **Install**.
3. Open **RemoteCam**, tap **Allow** for camera, microphone and notifications.
4. You'll see a big **4-digit code** (it stays the same every time — note it down).

### One-time setup so it keeps running in the background / screen-off
5. Tap **"1. Allow background streaming"** → enable RemoteCam on the screen that opens
   (this is Android's "Display over other apps" permission — it's what lets the camera
   keep streaming when the app isn't on screen).
6. Tap **"2. Don't optimise battery"** → allow it (stops Android from killing the
   stream after a while).
7. Come back to the app and tap **Start streaming**.

From now on it runs in the background, survives the screen turning off, and
**restarts automatically when the phone reboots.** A permanent "RemoteCam is live"
notification shows while it's streaming — tap **Stop** there any time to end it.

## PART 3 — Watch from the Mac

1. In the `RemoteCamApp` folder, open the **`MacViewer`** folder.
2. Double-click **`viewer.html`** (it opens in your browser — use **Chrome**).
   Keep `peerjs.min.js` in the same folder.
3. Type the **4-digit code** from the phone, click **Connect**, then click
   **▶ Unmute sound**.
4. You should now see and hear the phone's camera live. Use **Switch front / back**
   on either device to flip cameras.

---

## If it won't connect across two different networks

It connects through a **free, shared** relay (TURN), which is sometimes busy. If the
status stays on "connecting" and never goes "live", give it your own free relay — it
takes 2 minutes and is far more reliable:

1. Go to https://www.metered.ca/tools/openrelay/ and create a free account
   (free tier, 50 GB/month — plenty).
2. It gives you a list of `turn:` URLs with **your** username and credential.
3. Paste that list into the `ICE = [ ... ]` block near the top of **both**
   `app/src/main/assets/sender.html` **and** `MacViewer/viewer.html` (replace the
   `openrelay...` lines). The two lists must match.
4. Re-upload the changed `sender.html` to GitHub to rebuild the APK (Part 1, step 7),
   reinstall it, and reopen `viewer.html`.

Other quick checks:
- Use **Chrome** on the Mac.
- If `viewer.html` opened as a blank page, right-click it → **Open With → Chrome**.
- The phone must have **"Allow background streaming"** on and battery optimisation off
  (Part 2, steps 5–6), or Android will pause the camera when the screen is off.

## Notes
- **Quality:** it requests the phone's 1080p/30fps at up to 8 Mbps. Smoothness depends
  on both networks' upload speed.
- **Background behaviour varies by phone:** keeping a camera alive with the screen off
  is something each manufacturer treats differently (Xiaomi/Oppo/Vivo/Samsung are
  aggressive about killing background apps). If it stops when the screen is off, open
  the phone's **Settings → Battery / App management**, find RemoteCam, and set it to
  **"No restrictions" / "Allow background activity" / lock it in recents.**
- **Reboot auto-start:** on Android 12+ some phones block camera use by an app started
  straight from boot. If the stream doesn't come back by itself after a reboot, opening
  the app once restarts it. Disabling battery optimisation (step 6) helps a lot here.
- **Sharing the camera with another app:** one lens can only be used by one app at a
  time. If another app (e.g. Snapchat) opens a lens RemoteCam is using, RemoteCam
  automatically switches to the other lens and keeps streaming — so on phones that
  support concurrent front+back cameras, both run at once (Snapchat on back, RemoteCam
  on front). If both lenses are taken, RemoteCam waits and resumes the moment one frees.
- **Minimum Android:** 8.0 (API 26).
- **Responsible use:** the app shows a permanent, visible "RemoteCam is live"
  notification and Android shows its own camera/mic dot, so anyone holding the phone can
  see it's streaming. Keep it to your own devices (or devices whose owner knows and agrees).

## Project layout
```
app/                         the Android app
  src/main/assets/sender.html   captures + broadcasts via WebRTC (headless)
  src/main/assets/peerjs.min.js bundled WebRTC/signaling library
  src/main/java/.../MainActivity.kt   permissions + controls + the code
  src/main/java/.../StreamService.kt  background foreground-service that keeps streaming
  src/main/java/.../BootReceiver.kt   auto-start after reboot
  src/main/java/.../CodeStore.kt      stable 4-digit code
.github/workflows/build.yml   cloud build that produces the APK
MacViewer/viewer.html         open this on your Mac to watch
MacViewer/peerjs.min.js       library for the viewer
```
