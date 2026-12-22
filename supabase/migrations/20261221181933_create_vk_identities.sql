create table public.vk_identities (
    vk_user_id text primary key,
    user_id uuid not null unique references auth.users(id) on delete cascade
);

alter table public.vk_identities enable row level security;

revoke all on table public.vk_identities
from public, anon, authenticated, service_role;

grant select, insert on table public.vk_identities
to service_role;
