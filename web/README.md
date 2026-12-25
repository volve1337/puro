# puro web companion

This folder is a Vercel-ready static download page plus two serverless API functions.

## Vercel setup

Set the Vercel project root to `web`. Create a Supabase project, run `schema.sql`, then add these server-only environment variables in Vercel:

- `SUPABASE_URL`
- `SUPABASE_SERVICE_ROLE_KEY`
- `ADMIN_TOKEN`

The service-role key is used only by the server functions. Never expose it in `NEXT_PUBLIC_*` variables or client JavaScript.

`/api/heartbeat` stores only an opt-in random install ID, app version, platform, and last-seen timestamp. `/admin.html` requires the `ADMIN_TOKEN` header and shows aggregate counts.

Before deployment, replace `OWNER/puro` in `index.html` with the actual GitHub repository. Connect the GitHub repository in Vercel so pushes create preview deployments and the production branch deploys automatically.

For Android release builds, set `GITHUB_REPOSITORY=OWNER/puro` and
`TELEMETRY_URL=https://your-vercel-domain.vercel.app/api/heartbeat` in
`local.properties` or the release workflow environment. Telemetry is opt-in in
the app and disabled by default.
