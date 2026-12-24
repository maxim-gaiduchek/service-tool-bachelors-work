import {
    ContactsOutlined,
    MailOutlined,
    PhoneOutlined,
    TeamOutlined,
} from '@ant-design/icons';
import { Input } from 'antd';
import { useTranslation } from 'react-i18next';

import { FormProps } from 'components/forms';

import { CompanySelect } from 'features/domain/company';
import { ContactPeopleSearchParams } from 'features/domain/contact-person';
import { LocationFilterTableSelect } from 'features/domain/location';

interface UseContactPersonFilterFormItemsProps {
    ns: string;
}

export const useContactPersonFilterFormItems = ({
    ns,
}: UseContactPersonFilterFormItemsProps): FormProps<ContactPeopleSearchParams>['formItemsProps'] => {
    const { t } = useTranslation();
    return {
        ns,
        rows: [
            {
                gutter: 16,
                cols: [
                    {
                        span: 12,
                        section: 'contact',
                        icon: <ContactsOutlined />,
                        items: [
                            {
                                field: 'email',
                                children: (
                                    <Input
                                        prefix={<MailOutlined />}
                                        type="email"
                                        placeholder={t(
                                            `${ns}.fields.email.placeholder`,
                                        )}
                                    />
                                ),
                            },
                            {
                                field: 'phone',
                                children: (
                                    <Input
                                        prefix={<PhoneOutlined />}
                                        type="text"
                                        placeholder={t(
                                            `${ns}.fields.phone.placeholder`,
                                        )}
                                    />
                                ),
                            },
                        ],
                    },
                    {
                        span: 12,
                        section: 'work',
                        icon: <TeamOutlined />,
                        items: [
                            {
                                name: 'companyIds',
                                field: 'company',
                                children: (
                                    <CompanySelect
                                        mode="multiple"
                                        placeholder={t(
                                            `${ns}.fields.company.placeholder`,
                                        )}
                                    />
                                ),
                            },
                            {
                                name: 'locationIds',
                                field: 'locations',
                                children: (
                                    <LocationFilterTableSelect
                                        multiple
                                        placeholder={t(
                                            `${ns}.fields.locations.placeholder`,
                                        )}
                                    />
                                ),
                            },
                        ],
                    },
                ],
            },
        ],
    };
};
