alter table security.user_auth
    add constraint unique_user_id
        unique (user_id);

insert into security.user_auth (user_id, created_at, updated_at, login, password)
values (1, now(), now(), '123', '123')
on conflict (user_id) do update set login = '123', password = '123', updated_at = now();
