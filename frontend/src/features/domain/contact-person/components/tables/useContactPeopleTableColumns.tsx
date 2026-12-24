import { useTableColumns, UseTableColumnsParams } from 'components/tables';

import { CompanyLink } from 'features/domain/company';
import {
    ContactPersonDto,
    ContactPersonTableColumnsActionButtons,
} from 'features/domain/contact-person';
import { LocationsLinksCol } from 'features/domain/location';
import { USER_MANAGEMENT_ROLES, UserBadge } from 'features/domain/user';

interface UseContactPeopleTableColumnsParams extends Pick<
    UseTableColumnsParams<ContactPersonDto>,
    'sortBy' | 'sortDirection' | 'excludeSorter'
> {
    showActions?: boolean;
}

export const useContactPeopleTableColumns = ({
    showActions = true,
    ...params
}: UseContactPeopleTableColumnsParams) =>
    useTableColumns<ContactPersonDto>({
        ns: 'contactPerson:table',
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
            ...(showActions
                ? [
                      {
                          key: 'actions',
                          roles: USER_MANAGEMENT_ROLES,
                          title: false as const,
                          align: 'center' as const,
                          fixed: 'end' as const,
                          render: (contactPerson: ContactPersonDto) => (
                              <ContactPersonTableColumnsActionButtons
                                  contactPerson={contactPerson}
                              />
                          ),
                      },
                  ]
                : []),
        ],
        ...params,
    });
