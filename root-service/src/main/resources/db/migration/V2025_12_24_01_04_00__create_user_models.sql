create table if not exists contact_person
(
    user_id    bigint not null primary key,

    company_id bigint not null
);

alter table contact_person
    drop constraint if exists fk_contact_person_user;
alter table contact_person
    add constraint fk_contact_person_user
        foreign key (user_id)
            references ust_user;

alter table contact_person
    drop constraint if exists fk_contact_person_company;
alter table contact_person
    add constraint fk_contact_person_company
        foreign key (company_id)
            references company;

create table if not exists worker
(
    user_id bigint not null primary key
);

create table if not exists worker_to_region
(
    worker_id bigserial not null,
    region_id bigserial not null,
    primary key (worker_id, region_id)
);

alter table worker
    drop constraint if exists fk_worker_user;
alter table worker
    add constraint fk_worker_user
        foreign key (user_id)
            references ust_user;

alter table worker_to_region
    drop constraint if exists fk_worker_to_region_worker;
alter table worker_to_region
    add constraint fk_worker_to_region_worker
        foreign key (worker_id)
            references worker;

alter table worker_to_region
    drop constraint if exists fk_worker_to_region_region;
alter table worker_to_region
    add constraint fk_worker_to_region_region
        foreign key (region_id)
            references region;
