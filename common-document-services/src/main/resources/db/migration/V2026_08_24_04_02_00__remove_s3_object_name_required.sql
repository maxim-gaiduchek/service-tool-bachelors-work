alter table document
    alter column s3_object_name
        drop not null;
