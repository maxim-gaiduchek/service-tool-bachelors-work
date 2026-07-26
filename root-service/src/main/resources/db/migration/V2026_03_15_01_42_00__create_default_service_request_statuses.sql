insert into service_request_status (created_at, updated_at, names, status_group, descriptions, deleted)
values (now(),
        now(),
        jsonb_build_object('EN', 'Pending', 'UA', 'В очікуванні', 'CZ', 'Čeká na zpracování'),
        'PENDING',
        jsonb_build_object(
                'EN', 'Default pending request status',
                'UA', 'Стандартний статус заявки, що очікує обробки',
                'CZ', 'Výchozí stav požadavku čekajícího na zpracování'
        ),
        false);

insert into service_request_status (created_at, updated_at, names, status_group, descriptions, deleted)
values (now(),
        now(),
        jsonb_build_object('EN', 'In Progress', 'UA', 'В процесі', 'CZ', 'V procesu'),
        'IN_PROGRESS',
        jsonb_build_object(
                'EN', 'Default in process request status',
                'UA', 'Стандартний статус заявки, що обробляється',
                'CZ', 'Výchozí stav požadavku ve zpracování'
        ),
        false);

insert into service_request_status (created_at, updated_at, names, status_group, descriptions, deleted)
values (now(),
        now(),
        jsonb_build_object('EN', 'Postponed', 'UA', 'Відкладено', 'CZ', 'Odloženo'),
        'POSTPONED',
        jsonb_build_object(
                'EN', 'Default postponed request status',
                'UA', 'Стандартний статус відкладеної заявки',
                'CZ', 'Výchozí stav odloženého požadavku'
        ),
        false);

insert into service_request_status (created_at, updated_at, names, status_group, descriptions, deleted)
values (now(),
        now(),
        jsonb_build_object('EN', 'Successful', 'UA', 'Успішно завершено', 'CZ', 'Úspěšně dokončeno'),
        'SUCCESSFUL',
        jsonb_build_object(
                'EN', 'Default successful request status',
                'UA', 'Стандартний статус успішно завершеної заявки',
                'CZ', 'Výchozí stav úspěšně dokončeného požadavku'
        ),
        false);

insert into service_request_status (created_at, updated_at, names, status_group, descriptions, deleted)
values (now(),
        now(),
        jsonb_build_object('EN', 'Canceled', 'UA', 'Скасовано', 'CZ', 'Zrušeno'),
        'CANCELED',
        jsonb_build_object(
                'EN', 'Default canceled request status',
                'UA', 'Стандартний статус скасованої заявки',
                'CZ', 'Výchozí stav zrušeného požadavku'
        ),
        false);
