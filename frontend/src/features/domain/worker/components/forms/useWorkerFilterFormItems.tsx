import {
    ContactsOutlined,
    MailOutlined,
    PhoneOutlined,
    TeamOutlined,
} from '@ant-design/icons';
import { Input } from 'antd';
import { RegionSelect } from 'features/domain/region';
import { RoleSelect } from 'features/domain/user';
import { WorkersSearchParams } from 'features/domain/worker';
import { useTranslation } from 'react-i18next';

import { FormProps } from 'components/forms';

interface UseWorkerFilterFormItemsProps {
    ns: string;
}

export const useWorkerFilterFormItems = ({
    ns,
}: UseWorkerFilterFormItemsProps): FormProps<WorkersSearchParams>['formItemsProps'] => {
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
                                        type="text"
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
                                name: 'regionIds',
                                field: 'regions',
                                children: (
                                    <RegionSelect
                                        multiple
                                        allowClear
                                        valueType="number"
                                        placeholder={t(
                                            `${ns}.fields.regions.placeholder`,
                                        )}
                                    />
                                ),
                            },
                            {
                                field: 'roles',
                                children: (
                                    <RoleSelect
                                        mode="multiple"
                                        allowClear
                                        rolesOptions={[
                                            'ROLE_ADMIN',
                                            'ROLE_SERVICE_COORDINATOR',
                                            'ROLE_SERVICE_MANAGER',
                                        ]}
                                        placeholder={t(
                                            `${ns}.fields.roles.placeholder`,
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
