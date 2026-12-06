-- LumaLoop friend boards and private cross-device backup.
-- Run this whole file in Supabase Dashboard > SQL Editor.
create table if not exists public.profiles (
  user_id uuid primary key references auth.users(id) on delete cascade,
  nickname text not null default 'My Space' check (char_length(nickname) between 1 and 24),
  xp integer not null default 0 check (xp >= 0),
  level integer not null default 1 check (level between 1 and 100),
  streak integer not null default 0 check (streak >= 0),
  updated_at timestamptz not null default now()
);
create table if not exists public.user_data (
  user_id uuid primary key references auth.users(id) on delete cascade,
  state jsonb not null default '{}'::jsonb,
  updated_at timestamptz not null default now()
);
create table if not exists public.friendships (
  user_a uuid not null references auth.users(id) on delete cascade,
  user_b uuid not null references auth.users(id) on delete cascade,
  created_at timestamptz not null default now(),
  primary key (user_a,user_b),
  check (user_a < user_b)
);
create index if not exists friendships_b_idx on public.friendships(user_b);
create table if not exists public.friend_invites (
  code text primary key,
  owner uuid not null references auth.users(id) on delete cascade,
  expires_at timestamptz not null,
  used_by uuid references auth.users(id) on delete cascade,
  created_at timestamptz not null default now()
);

alter table public.profiles enable row level security;
alter table public.user_data enable row level security;
alter table public.friendships enable row level security;
alter table public.friend_invites enable row level security;

drop policy if exists "profile self or invited friends read" on public.profiles;
create policy "profile self or invited friends read" on public.profiles for select to authenticated
using (user_id = auth.uid() or exists (
  select 1 from public.friendships f
  where (f.user_a = auth.uid() and f.user_b = profiles.user_id)
     or (f.user_b = auth.uid() and f.user_a = profiles.user_id)
));
drop policy if exists "profile owner insert" on public.profiles;
create policy "profile owner insert" on public.profiles for insert to authenticated
with check (user_id = auth.uid());
drop policy if exists "profile owner update" on public.profiles;
create policy "profile owner update" on public.profiles for update to authenticated
using (user_id = auth.uid()) with check (user_id = auth.uid());

drop policy if exists "private data owner read" on public.user_data;
create policy "private data owner read" on public.user_data for select to authenticated using (user_id = auth.uid());
drop policy if exists "private data owner insert" on public.user_data;
create policy "private data owner insert" on public.user_data for insert to authenticated with check (user_id = auth.uid());
drop policy if exists "private data owner update" on public.user_data;
create policy "private data owner update" on public.user_data for update to authenticated using (user_id = auth.uid()) with check (user_id = auth.uid());

drop policy if exists "friendship members read" on public.friendships;
create policy "friendship members read" on public.friendships for select to authenticated using (auth.uid() = user_a or auth.uid() = user_b);
revoke all on public.friend_invites from anon, authenticated;
grant select, insert, update on public.profiles to authenticated;
grant select, insert, update on public.user_data to authenticated;
grant select on public.friendships to authenticated;

create or replace function public.create_friend_invite()
returns text language plpgsql security definer set search_path = public, pg_temp as $$
declare v_code text;
begin
  if auth.uid() is null then raise exception 'Sign in first'; end if;
  if (select count(*) from public.friend_invites where owner = auth.uid() and expires_at > now() and used_by is null) >= 5 then
    raise exception 'You already have five active invites';
  end if;
  v_code := upper(substr(replace(gen_random_uuid()::text, '-', ''), 1, 16));
  insert into public.friend_invites(code, owner, expires_at) values (v_code, auth.uid(), now() + interval '7 days');
  return v_code;
end;
$$;

create or replace function public.accept_friend_invite(p_code text)
returns text language plpgsql security definer set search_path = public, pg_temp as $$
declare v_invite public.friend_invites%rowtype; v_other uuid; v_nickname text;
begin
  if auth.uid() is null then raise exception 'Sign in first'; end if;
  select * into v_invite from public.friend_invites where code = upper(trim(p_code)) for update;
  if not found or v_invite.expires_at < now() or v_invite.used_by is not null then raise exception 'That invite code is expired or already used'; end if;
  if v_invite.owner = auth.uid() then raise exception 'You cannot accept your own invite'; end if;
  v_other := v_invite.owner;
  insert into public.friendships(user_a,user_b) values (least(auth.uid(),v_other),greatest(auth.uid(),v_other)) on conflict do nothing;
  update public.friend_invites set used_by = auth.uid() where code = v_invite.code;
  select nickname into v_nickname from public.profiles where user_id = v_other;
  return coalesce(v_nickname,'Friend');
end;
$$;
revoke all on function public.create_friend_invite() from public, anon;
revoke all on function public.accept_friend_invite(text) from public, anon;
grant execute on function public.create_friend_invite() to authenticated;
grant execute on function public.accept_friend_invite(text) to authenticated;
