alter table public.company
    add column if not exists address varchar(1023);

update public.company c
set address = (select l.address
               from company c1
                        join public.location l on l.id = c1.location_id);

update public.company c
set address = 'No address applied'
where address is null;

alter table public.company
    alter column address
        set not null;

alter table public.company
    drop column if exists location_id;
