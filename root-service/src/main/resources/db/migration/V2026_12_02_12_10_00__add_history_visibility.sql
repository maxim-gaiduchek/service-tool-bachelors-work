alter table history
    add column if not exists restricted boolean not null default false;

create table if not exists history_visible_role
(
    history_id bigint       not null,
    role       varchar(255) not null,
    primary key (history_id, role)
);

alter table history_visible_role
    drop constraint if exists fk_history_visible_role_history;
alter table history_visible_role
    add constraint fk_history_visible_role_history
        foreign key (history_id)
            references history;
