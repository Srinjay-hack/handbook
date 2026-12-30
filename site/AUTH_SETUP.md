# Secure sign-in and private study progress — optional setup

The handbook is a **public GitHub Pages website**. Its 486 interview questions remain public. This feature protects **personal learning progress**, not the public course content.

## What works immediately

Visit [My Study Progress](../site/study-progress.md). Mark any interview question **Not Started**, **In Progress** or **Completed**. A completion bar, topic progress, resume link and JSON backup work in your current browser without a login. No progress data is committed into GitHub. The state lives in localStorage under `handbook-study-v1`, so it is **not shared across browsers/devices** and clearing site data will erase it. You can export a JSON backup.

## Enable optional account sign-in and cross-device sync

**Requires a Supabase project controlled by the repository owner.** These steps are not complete until you configure them. Do not call the site authenticated while the config remains blank.

1. Create a project at [Supabase](https://supabase.com/). In its dashboard, enable **Authentication → Providers → Email** (magic link). Configure SMTP appropriately for your users and apply email rate limits. For a private handbook you can restrict signups in the auth provider rather than letting arbitrary emails enroll.
2. In Supabase **Authentication → URL Configuration**, set Site URL to `https://srinjay-hack.github.io/handbook/` and allow redirect URL `https://srinjay-hack.github.io/handbook/study-progress/`. Configure the actual custom domain instead if one is used.
3. Run [`site/sql/study_progress.sql`](sql/study_progress.sql) in Supabase's SQL editor. This creates two personal-data tables with **row-level security** (RLS), and policies requiring `auth.uid() = user_id` for every read or write. Confirm RLS is enabled and test with **two distinct authenticated users**: A must be unable to read, update or delete B's rows even by guessing B's UUID.
4. Edit `site/assets/javascripts/progress-config.js`. Set `supabaseUrl` to your project URL and `supabasePublishableKey` to its **public publishable key** (or public anon key). These are designed to be browser-visible; RLS protects the data. **Never place a service-role key, database password, private OAuth client secret, or signing secret in the repo.**
5. Commit the config, wait for the **Publish Handbook Website** GitHub Actions build/deploy, then open **My Study Progress** and enter an email. Click the passwordless sign-in link received by email. Your progress is then stored under your authenticated user ID in Postgres and available on other signed-in devices.

If email sign-in shows an error, check redirect allowlists, provider/email delivery settings, browser console and Supabase logs. This project loads the public Supabase JavaScript library from jsDelivr when the integration is enabled. Network/CSP restrictions can prevent the import; local progress remains usable.

## Authentication and authorization model

- **Authentication:** Supabase Auth owns email magic-link identity and session renewal. Passwords are **never collected by the handbook code**. Do not trust an email string typed in the frontend as an authenticated identity.
- **Authorization:** PostgreSQL **RLS**, not the browser JavaScript, controls whose rows can be queried/updated. The public client supplies an access token; DB policies derive the owner from `auth.uid()`. Grant only the required table privileges to the `authenticated` role.
- **Tenant isolation:** Each table's primary key includes `user_id` and the policies apply to `select`, `insert`, `update` and `delete`. The frontend cannot bypass these policies with a different URL or request body.
- **Data isolation:** The default browser-only state and the authenticated account state remain separate. After signing in, click **Import browser progress into account** to explicitly copy device statuses; otherwise cloud status is the source of truth. Signing out restores local-only mode.
- **Scope:** This implementation does not lock the public handbook behind authentication, prevent users copying public text, or protect arbitrary future app endpoints. If you want the **entire site private**, replace GitHub Pages with an authenticated host or reverse proxy before treating course content as private.

## Security checks before inviting other learners

Verify Supabase RLS policies are enabled, user A cannot read B's data, REST calls without JWT return no personal rows, and invalid/expired sessions are handled. Confirm magic-link redirects only allow your actual site. Avoid putting access tokens in logs or committing user progress into public GitHub files. Restrict signup and apply appropriate project quotas. Review auth security configuration after any Supabase SDK upgrade.

## Functional study flow

The **Continue where I left off** button is based on the last visited question heading (not a guess). Each question's status is editable in place, with an aggregate 486-question progress bar. A JSON backup lets a user preserve local data before browser storage is cleared. Mark **Completed** only when you can explain the topic and answer a follow-up without reading the notes.
