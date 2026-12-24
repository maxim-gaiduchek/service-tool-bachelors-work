alter table if exists forklift_component
    rename to attachment;

alter table if exists forklift
    rename to truck;

alter table if exists forklift_to_forklift_component
    rename to truck_to_attachment;

alter table if exists truck_to_attachment
    rename column forklift_id to truck_id;

alter table if exists truck_to_attachment
    rename column forklift_component_id to attachment_id;

alter table if exists attachment
    rename constraint fk_forklift_component_unit to fk_attachment_unit;

alter table if exists truck
    rename constraint fk_forklift_unit to fk_truck_unit;

alter table if exists truck_to_attachment
    rename constraint fk_forklift_to_forklift_component_forklift
        to fk_truck_to_attachment_truck;

alter table if exists truck_to_attachment
    rename constraint fk_forklift_to_forklift_component_forklift_component
        to fk_truck_to_attachment_attachment;

update unit
set type = 'TRUCK'
where type = 'FORKLIFT';

update unit
set type = 'ATTACHMENT'
where type = 'FORKLIFT_COMPONENT';

update manufacturer
set unit_type = 'TRUCK'
where unit_type = 'FORKLIFT';

update manufacturer
set unit_type = 'ATTACHMENT'
where unit_type = 'FORKLIFT_COMPONENT';

update equipment_type
set unit_type = 'TRUCK'
where unit_type = 'FORKLIFT';

update equipment_type
set unit_type = 'ATTACHMENT'
where unit_type = 'FORKLIFT_COMPONENT';

update history
set entity_type = 'TRUCK'
where entity_type = 'FORKLIFT';

update history
set entity_type = 'ATTACHMENT'
where entity_type = 'FORKLIFT_COMPONENT';

update history
set linked_entity_type = 'TRUCK'
where linked_entity_type = 'FORKLIFT';

update history
set linked_entity_type = 'ATTACHMENT'
where linked_entity_type = 'FORKLIFT_COMPONENT';

update history
set action = case action
                 when 'CREATE_FORKLIFT' then 'CREATE_TRUCK'
                 when 'UPDATE_FORKLIFT' then 'UPDATE_TRUCK'
                 when 'DELETE_FORKLIFT' then 'DELETE_TRUCK'
                 when 'ATTACH_COMPONENTS_TO_FORKLIFT' then 'ATTACH_ATTACHMENTS_TO_TRUCK'

                 when 'CREATE_FORKLIFT_COMPONENT' then 'CREATE_ATTACHMENT'
                 when 'UPDATE_FORKLIFT_COMPONENT' then 'UPDATE_ATTACHMENT'
                 when 'DELETE_FORKLIFT_COMPONENT' then 'DELETE_ATTACHMENT'
                 when 'ATTACH_COMPONENT_TO_FORKLIFT' then 'ATTACH_ATTACHMENT_TO_TRUCK'
                 when 'DETACH_COMPONENT_FROM_FORKLIFT' then 'DETACH_ATTACHMENT_FROM_TRUCK'

                 when 'CREATE_CONTRACT_FOR_FORKLIFT' then 'CREATE_CONTRACT_FOR_TRUCK'
                 when 'UPDATE_CONTRACT_FOR_FORKLIFT' then 'UPDATE_CONTRACT_FOR_TRUCK'
                 when 'DELETE_CONTRACT_FOR_FORKLIFT' then 'DELETE_CONTRACT_FOR_TRUCK'
                 when 'END_CONTRACT_FOR_FORKLIFT' then 'END_CONTRACT_FOR_TRUCK'

                 when 'CREATE_CONTRACT_FOR_FORKLIFT_COMPONENT' then 'CREATE_CONTRACT_FOR_ATTACHMENT'
                 when 'UPDATE_CONTRACT_FOR_FORKLIFT_COMPONENT' then 'UPDATE_CONTRACT_FOR_ATTACHMENT'
                 when 'DELETE_CONTRACT_FOR_FORKLIFT_COMPONENT' then 'DELETE_CONTRACT_FOR_ATTACHMENT'
                 when 'END_CONTRACT_FOR_FORKLIFT_COMPONENT' then 'END_CONTRACT_FOR_ATTACHMENT'

                 when 'ATTACH_FORKLIFT_TO_CONTRACT' then 'ATTACH_TRUCK_TO_CONTRACT'
                 when 'DETACH_FORKLIFT_FROM_CONTRACT' then 'DETACH_TRUCK_FROM_CONTRACT'

                 when 'ATTACH_FORKLIFT_COMPONENT_TO_CONTRACT' then 'ATTACH_ATTACHMENT_TO_CONTRACT'
                 when 'DETACH_FORKLIFT_COMPONENT_FROM_CONTRACT' then 'DETACH_ATTACHMENT_FROM_CONTRACT'

                 when 'CREATE_SERVICE_REQUEST_FOR_FORKLIFT' then 'CREATE_SERVICE_REQUEST_FOR_TRUCK'
                 when 'CREATE_EMERGENCE_SERVICE_REQUEST_FOR_FORKLIFT'
                     then 'CREATE_EMERGENCE_SERVICE_REQUEST_FOR_TRUCK'
                 when 'UPDATE_SERVICE_REQUEST_FOR_FORKLIFT' then 'UPDATE_SERVICE_REQUEST_FOR_TRUCK'
                 when 'CLOSE_SERVICE_REQUEST_FOR_FORKLIFT' then 'CLOSE_SERVICE_REQUEST_FOR_TRUCK'

                 when 'CREATE_SERVICE_REQUEST_FOR_FORKLIFT_COMPONENT'
                     then 'CREATE_SERVICE_REQUEST_FOR_ATTACHMENT'
                 when 'CREATE_EMERGENCE_SERVICE_REQUEST_FOR_FORKLIFT_COMPONENT'
                     then 'CREATE_EMERGENCE_SERVICE_REQUEST_FOR_ATTACHMENT'
                 when 'UPDATE_SERVICE_REQUEST_FOR_FORKLIFT_COMPONENT'
                     then 'UPDATE_SERVICE_REQUEST_FOR_ATTACHMENT'
                 when 'CLOSE_SERVICE_REQUEST_FOR_FORKLIFT_COMPONENT'
                     then 'CLOSE_SERVICE_REQUEST_FOR_ATTACHMENT'

                 else action
    end
where action in (
                 'CREATE_FORKLIFT',
                 'UPDATE_FORKLIFT',
                 'DELETE_FORKLIFT',
                 'ATTACH_COMPONENTS_TO_FORKLIFT',
                 'CREATE_FORKLIFT_COMPONENT',
                 'UPDATE_FORKLIFT_COMPONENT',
                 'DELETE_FORKLIFT_COMPONENT',
                 'ATTACH_COMPONENT_TO_FORKLIFT',
                 'DETACH_COMPONENT_FROM_FORKLIFT',
                 'CREATE_CONTRACT_FOR_FORKLIFT',
                 'UPDATE_CONTRACT_FOR_FORKLIFT',
                 'DELETE_CONTRACT_FOR_FORKLIFT',
                 'END_CONTRACT_FOR_FORKLIFT',
                 'CREATE_CONTRACT_FOR_FORKLIFT_COMPONENT',
                 'UPDATE_CONTRACT_FOR_FORKLIFT_COMPONENT',
                 'DELETE_CONTRACT_FOR_FORKLIFT_COMPONENT',
                 'END_CONTRACT_FOR_FORKLIFT_COMPONENT',
                 'ATTACH_FORKLIFT_TO_CONTRACT',
                 'DETACH_FORKLIFT_FROM_CONTRACT',
                 'ATTACH_FORKLIFT_COMPONENT_TO_CONTRACT',
                 'DETACH_FORKLIFT_COMPONENT_FROM_CONTRACT',
                 'CREATE_SERVICE_REQUEST_FOR_FORKLIFT',
                 'CREATE_EMERGENCE_SERVICE_REQUEST_FOR_FORKLIFT',
                 'UPDATE_SERVICE_REQUEST_FOR_FORKLIFT',
                 'CLOSE_SERVICE_REQUEST_FOR_FORKLIFT',
                 'CREATE_SERVICE_REQUEST_FOR_FORKLIFT_COMPONENT',
                 'CREATE_EMERGENCE_SERVICE_REQUEST_FOR_FORKLIFT_COMPONENT',
                 'UPDATE_SERVICE_REQUEST_FOR_FORKLIFT_COMPONENT',
                 'CLOSE_SERVICE_REQUEST_FOR_FORKLIFT_COMPONENT'
    );
