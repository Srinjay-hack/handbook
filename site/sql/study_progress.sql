-- Execute in your Supabase project's SQL editor.
-- The public GitHub Pages frontend never receives a database credential or service-role key.
-- Authentication is handled by Supabase Auth; user-specific progress is protected by RLS.
create table if not exists public.study_progress (
  user_id uuid not null references auth.users(id) on delete cascade,
  question_id integer not null check (question_id between 1 and 486),
  status text not null check (status in ('not_started', 'in_progress', 'completed')),
  updated_at timestamptz not null default now(),
  primary key (user_id, question_id)
);
create table if not exists public.study_resume (
  user_id uuid primary key references auth.users(id) on delete cascade,
  question_id integer not null check (question_id between 1 and 486),
  last_path text not null check (length(last_path) <= 350),
  last_anchor text not null check (length(last_anchor) <= 180),
  updated_at timestamptz not null default now()
);

alter table public.study_progress enable row level security;
alter table public.study_resume enable row level security;

-- Authenticated users may access only their own rows. Anonymous visitors
-- cannot query or write user data. RLS is enforced in PostgreSQL, not the UI.
revoke all on public.study_progress from anon;
revoke all on public.study_resume from anon;
grant select, insert, update, delete on public.study_progress to authenticated;
grant select, insert, update, delete on public.study_resume to authenticated;

create policy "progress owner select"
on public.study_progress for select to authenticated
using ((select auth.uid()) = user_id);
create policy "progress owner insert"
on public.study_progress for insert to authenticated
with check ((select auth.uid()) = user_id);
create policy "progress owner update"
on public.study_progress for update to authenticated
using ((select auth.uid()) = user_id)
with check ((select auth.uid()) = user_id);
create policy "progress owner delete"
on public.study_progress for delete to authenticated
using ((select auth.uid()) = user_id);

create policy "resume owner select"
on public.study_resume for select to authenticated
using ((select auth.uid()) = user_id);
create policy "resume owner insert"
on public.study_resume for insert to authenticated
with check ((select auth.uid()) = user_id);
create policy "resume owner update"
on public.study_resume for update to authenticated
using ((select auth.uid()) = user_id)
with check ((select auth.uid()) = user_id);
create policy "resume owner delete"
on public.study_resume for delete to authenticated
using ((select auth.uid()) = user_id);
