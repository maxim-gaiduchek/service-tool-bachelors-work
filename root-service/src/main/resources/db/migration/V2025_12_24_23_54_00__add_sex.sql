alter table ust_user
    add column if not exists sex varchar(255);

update ust_user
set sex = 'UNDEFINED';

alter table ust_user
    alter column sex
        set not null;
