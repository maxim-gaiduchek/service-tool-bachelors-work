alter table ust_user
    add column if not exists deleted boolean not null default false;
