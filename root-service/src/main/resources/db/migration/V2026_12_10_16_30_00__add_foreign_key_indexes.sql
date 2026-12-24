create index if not exists idx_avatar_user_id
    on public.avatar (user_id);

create index if not exists idx_avatar_item_avatar_id
    on public.avatar_item (avatar_id);

create index if not exists idx_avatar_item_document_id
    on public.avatar_item (document_id);

create index if not exists idx_contact_person_company_id
    on public.contact_person (company_id);

create index if not exists idx_contact_person_to_location_location_id
    on public.contact_person_to_location (location_id);

create index if not exists idx_contract_company_id
    on public.contract (company_id);

create index if not exists idx_history_created_by
    on public.history (created_by);

create index if not exists idx_location_company_id
    on public.location (company_id);

create index if not exists idx_location_region_id
    on public.location (region_id);

create index if not exists idx_service_request_created_by_contact_person_id
    on public.service_request (created_by_contact_person_id);

create index if not exists idx_service_request_service_request_status_id
    on public.service_request (service_request_status_id);

create index if not exists idx_service_request_service_request_type_id
    on public.service_request (service_request_type_id);

create index if not exists idx_service_request_to_unit_unit_id
    on public.service_request_to_unit (unit_id);

create index if not exists idx_truck_to_attachment_attachment_id
    on public.truck_to_attachment (attachment_id);

create index if not exists idx_unit_contract_id
    on public.unit (contract_id);

create index if not exists idx_unit_equipment_type_id
    on public.unit (equipment_type_id);

create index if not exists idx_unit_manufacturer_id
    on public.unit (manufacturer_id);

create index if not exists idx_unit_document_document_id
    on public.unit_document (document_id);

create index if not exists idx_unit_document_unit_id
    on public.unit_document (unit_id);

create index if not exists idx_unit_to_location_location_id
    on public.unit_to_location (location_id);

create index if not exists idx_worker_to_region_region_id
    on public.worker_to_region (region_id);
