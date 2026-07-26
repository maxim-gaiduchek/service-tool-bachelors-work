alter table ust_user
    add column if not exists current_user_role varchar(1023);

update ust_user u
set current_user_role = (select ur.role
                         from user_role ur
                         where ur.user_id = u.id
                         limit 1);

alter table ust_user
    alter column current_user_role
        set not null;
