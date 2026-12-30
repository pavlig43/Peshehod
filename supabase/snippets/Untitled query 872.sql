-- Приватный бакет
insert into storage.buckets (id, name, public)
values ('avatars', 'avatars', false);

-- Доступ только к своей аватарке
create policy "Users manage their own avatar"
on storage.objects
for all
to authenticated
using (
    bucket_id = 'avatars'
    and name = (select auth.uid())::text || '/avatar.jpg'
)
with check (
    bucket_id = 'avatars'
    and name = (select auth.uid())::text || '/avatar.jpg'
);