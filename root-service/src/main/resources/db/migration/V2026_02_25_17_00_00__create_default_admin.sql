alter table public.user_role
    add constraint unique_user_id_role
        unique (user_id, role);

insert into public.ust_user (id, created_at, updated_at, first_name, last_name, middle_name, email, phone,
                             current_user_role, sex)
values (1, now(), now(), 'Max', 'Gaidumax', 'Андрійович',
        'gaidumax@cvut.cz', '+420607777777777', 'ROLE_ADMIN', 'MALE')
on conflict do nothing;

insert into public.region (id, created_at, updated_at, name, description, deleted)
values (1, now(), now(), 'Admin Test', 'Test region for admin', false)
on conflict do nothing;

insert into public.location (id, created_at, updated_at, name, description, deleted, region_id, address)
values (1, now(), now(), 'Admin Test', 'Test location for admin', false, 1, '-')
on conflict do nothing;

insert into public.company (id, created_at, updated_at, name, description, deleted, location_id)
values (1, now(), now(), 'Admin Test', 'Test company for admin', false, 1)
on conflict do nothing;

insert into public.worker (user_id)
values (1)
on conflict do nothing;

insert into public.user_role (user_id, role)
values (1, 'ROLE_ADMIN')
on conflict do nothing;

insert into public.user_role (user_id, role)
values (1, 'ROLE_SERVICE_COORDINATOR')
on conflict do nothing;

insert into public.user_role (user_id, role)
values (1, 'ROLE_SERVICE_MANAGER')
on conflict do nothing;

select nextval('ust_user_id_seq');

select nextval('region_id_seq');

select nextval('location_id_seq');

select nextval('company_id_seq');
