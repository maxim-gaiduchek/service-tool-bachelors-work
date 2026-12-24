update document
set document_type = 'FILE'
where document_type = 'DOCUMENT';

alter table document
    add column if not exists content_type varchar(255);

alter table document
    add column if not exists duration double precision;

alter table document
    add column if not exists s3_upload_id varchar(1023);

alter table document
    add column if not exists poster_document_id bigint references document (id) on delete set null;
