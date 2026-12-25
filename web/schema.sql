create table if not exists public.app_heartbeats (
  install_id text primary key,
  app_version text not null,
  platform text not null default 'android',
  last_seen timestamptz not null default now(),
  created_at timestamptz not null default now()
);

create index if not exists app_heartbeats_last_seen_idx
  on public.app_heartbeats (last_seen desc);

alter table public.app_heartbeats enable row level security;

-- The Vercel server functions use the Supabase service role key and never expose it
-- to the browser. Do not add a public SELECT/INSERT policy for this table.
