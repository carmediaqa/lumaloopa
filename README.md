# lumaloopa[README.md](https://github.com/user-attachments/files/35942123/README.md)
# LumaLoop

A private-first progress app for daily habits, goals, focus sessions, movement notes, meal notes, a script-based coach, levels, crates, and an optional invite-only friend board.

## Run it

For a quick local preview, open `index.html` in a browser. Local saving works there. To install it as an app and use offline caching, host these files over HTTPS, then:

- **iPhone:** open the app in Safari, tap Share, then **Add to Home Screen**.
- **Android:** open it in Chrome, open the menu, then choose **Install app** or **Add to Home screen**.
- **Laptop:** open the HTTPS link in a recent browser. Chrome and Edge can install it from the address bar/menu.

## Free hosting and account sync

The app works locally with no account. For optional cloud accounts, have a parent/guardian create a free Supabase project, run `supabase-schema.sql` in its SQL Editor, set the Auth **Site URL** to your published HTTPS app address, then copy the project URL and public publishable key into `supabaseUrl` and `supabasePublishableKey` in `config.js` (older projects can use the legacy anon key field). Never put a secret or service-role key there. The friend page uses email sign-in, private per-user progress backup, nickname-only profiles, and one-use invite codes. Friend boards show only nickname, level, XP, and streak. The private backup table has row-level security so each account can read and change only its own record.

For a free static HTTPS host, GitHub Pages can publish from a public repository. Extract this ZIP, create a public repository, upload the files in this folder to the repository root, then open **Settings → Pages → Deploy from a branch → main → /(root)**. The free Pages option means the repository source is public; never put private data or a Supabase service-role key in it. Because you are under 18, ask a parent or guardian to help create and manage online hosting/database accounts and check each provider's age and account terms. The Supabase project owner must be able to accept its terms. Hosting, quotas, account rules, and service availability may change; a Supabase Free project can pause after a week with too little database activity. There is no paid AI API or billing code in this app.

To build the optional Android blocker, upload this folder to that public GitHub repository. The included workflow builds a debug APK when the repository changes; open **Actions → Build Android companion → Run workflow**, then download the completed `lumaloop-focus-debug-apk` artifact.

## Data and safety

Without cloud setup, all app data stays in this browser's local storage. Use **Profile → Export backup** before clearing browser data or switching devices. Cloud sync sends your private app state to your configured Supabase project; invited friends can see only your nickname, level, XP, and streak. Use a nickname and invite people you know.

**Reset this device's data** signs out locally and clears this browser's copy; your cloud backup remains in your Supabase account. To delete the online account and its cloud data, the project owner must delete that user from Supabase Authentication; related LumaLoop rows are set to cascade-delete.

The coach is an offline scripted helper, not a generative AI or professional. Meal notes intentionally avoid calorie targets and food scoring. Movement logs avoid body measurements and appearance ratings. Sound and haptic taps can be turned off in Profile.

## Current limitations

- iPhone and laptop use the built-in focus timer. Android app blocking source is included in `android-companion`; it needs to be built as a separate APK, installed, and granted the Accessibility permission. The build workflow creates an APK artifact after you upload the project to GitHub and run it. The native project has not been compiled in this workspace because it has no Java or Android SDK.
- Food scanning and posture diagnosis are not included. No camera or health permissions are requested.
- Online accounts and friend boards stay off until you create/configure your own Supabase project and run the SQL setup. The app's browser-only XP can be changed by its owner, so the friend board is for friendly motivation rather than a tamper-proof competition.
- XP is granted once for a particular daily step, daily challenge, workout session, focus session, and weekly challenge. This limits repeat-tap farming; there is no daily XP cap.
