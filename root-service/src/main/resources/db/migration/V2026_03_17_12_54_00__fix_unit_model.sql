alter table forklift
    drop constraint if exists fk_forklift_forklift_class;

alter table forklift
    drop column if exists forklift_class_id;

alter table forklift
    drop constraint if exists fk_forklift_company;

alter table forklift
    drop column if exists company_id;

alter table forklift
    drop constraint if exists fk_forklift_location;

alter table forklift
    drop column if exists location_id;
