create table if not exists public.contact_person_to_location
(
    contact_person_id bigint not null,
    location_id       bigint not null,
    primary key (contact_person_id, location_id)
);

alter table public.contact_person_to_location
    drop constraint if exists fk_contact_person_to_location_contact_person;
alter table public.contact_person_to_location
    add constraint fk_contact_person_to_location_contact_person
        foreign key (contact_person_id)
            references public.contact_person;

alter table public.contact_person_to_location
    drop constraint if exists fk_contact_person_to_location_location;
alter table public.contact_person_to_location
    add constraint fk_contact_person_to_location_location
        foreign key (location_id)
            references public.location;
