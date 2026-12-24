import { LockOutlined, UnlockOutlined } from '@ant-design/icons';
import { Checkbox } from 'antd';
import { useTranslation } from 'react-i18next';

import { FormItemsProps } from 'components/forms';
import { EntityBadge } from 'components/text';

export const useUserCredentialsUpdateFormItemRows =
    (): FormItemsProps['rows'] => {
        const { t } = useTranslation('user', {
            keyPrefix: 'modal.credentials.update',
        });

        return [
            {
                title: t('title'),
                icon: <LockOutlined />,
                cols: [
                    {
                        span: 24,
                        items: [
                            {
                                field: 'authEnabled',
                                name: ['credentials', 'authEnabled'],
                                label: false,
                                valuePropName: 'checked',
                                children: (
                                    <Checkbox>
                                        <EntityBadge icon={<UnlockOutlined />}>
                                            {t('form.fields.authEnabled.label')}
                                        </EntityBadge>
                                    </Checkbox>
                                ),
                            },
                        ],
                    },
                ],
            },
        ];
    };
