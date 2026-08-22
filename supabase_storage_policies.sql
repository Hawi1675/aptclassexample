-- Run this in Supabase SQL Editor after creating the admin_photos bucket.
create policy "Authenticated users can view admin photos"
on storage.objects for select
to authenticated
using (bucket_id = 'admin_photos');

create policy "Primary admin can upload admin photos"
on storage.objects for insert
to authenticated
with check (bucket_id = 'admin_photos' and (auth.jwt() ->> 'email') = 'wenwahawi@gmail.com');

create policy "Primary admin can update admin photos"
on storage.objects for update
to authenticated
using (bucket_id = 'admin_photos' and (auth.jwt() ->> 'email') = 'wenwahawi@gmail.com')
with check (bucket_id = 'admin_photos' and (auth.jwt() ->> 'email') = 'wenwahawi@gmail.com');

create policy "Primary admin can delete admin photos"
on storage.objects for delete
to authenticated
using (bucket_id = 'admin_photos' and (auth.jwt() ->> 'email') = 'wenwahawi@gmail.com');
