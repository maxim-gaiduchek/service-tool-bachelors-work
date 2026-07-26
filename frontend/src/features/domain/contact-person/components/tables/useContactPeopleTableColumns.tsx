import { CompanyLink } from 'features/domain/company';
import {
    ContactPersonDto,
    ContactPersonTableColumnsActionButtons,
} from 'features/domain/contact-person';
import { LocationsLinksCol } from 'features/domain/location';
import { UserBadge } from 'features/domain/user';

import { useTableColumns, UseTableColumnsParams } from 'components/tables';

export const useContactPeopleTableColumns = (
    params: Pick<
        UseTableColumnsParams<ContactPersonDto>,
        'sortBy' | 'sortDirection' | 'excludeSorter'
    >,
) =>
    useTableColumns<ContactPersonDto>({
        ns: 'contactPerson.table',
        columns: [
            {
                key: 'fullName',
                fixed: 'start',
                width: 300,
                render: (contactPerson) => (
                    <UserBadge user={contactPerson} showAvatar={false} />
                ),
                sortKey: 'fullName',
            },
            {
                key: 'email',
                dataIndex: 'email',
                sortKey: 'email',
            },
            {
                key: 'phone',
                dataIndex: 'phone',
                sortKey: 'phone',
            },
            {
                key: 'company',
                dataIndex: 'company',
                render: (company) => <CompanyLink company={company} />,
                sortKey: 'company',
            },
            {
                key: 'locations',
                dataIndex: 'locations',
                render: (locations) => (
                    <LocationsLinksCol locations={locations} />
                ),
                sortKey: 'location',
            },
            {
                key: 'actions',
                title: false,
                align: 'center',
                fixed: 'end',
                render: (contactPerson) => (
                    <ContactPersonTableColumnsActionButtons
                        contactPerson={contactPerson}
                    />
                ),
            },
        ],
        ...params,
    });
