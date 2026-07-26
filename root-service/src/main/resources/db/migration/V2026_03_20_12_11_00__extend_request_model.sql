alter table service_request
    add column if not exists preferred_execution_time time;
