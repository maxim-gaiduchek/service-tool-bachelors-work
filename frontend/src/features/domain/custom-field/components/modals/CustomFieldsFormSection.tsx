import React from 'react';

import { ProfileOutlined } from '@ant-design/icons';
import { Skeleton, Typography } from 'antd';
import { useTranslation } from 'react-i18next';

import { SectionHeader } from 'components/text';

import { CustomFieldsInput } from 'features/domain/custom-field/components/inputs';

import type { CustomFieldsFormStatus } from './useCustomFieldsFormModal';

interface CustomFieldsFormSectionProps {
    status: CustomFieldsFormStatus;
}

export const CustomFieldsFormSection: React.FC<
    CustomFieldsFormSectionProps
> = ({ status }) => {
    const { t } = useTranslation('customField', { keyPrefix: 'card' });
    return (
        <>
            <SectionHeader icon={<ProfileOutlined />} title={t('title')} />
            {status === 'loading' && (
                <Skeleton active title={false} paragraph={{ rows: 2 }} />
            )}
            {status === 'error' && (
                <Typography.Text type="danger">{t('error')}</Typography.Text>
            )}
            {status === 'ready' && <CustomFieldsInput name="customFields" />}
        </>
    );
};
