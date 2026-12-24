import React, { useState } from 'react';

import {
    EditOutlined,
    EyeInvisibleOutlined,
    EyeOutlined,
    ProfileOutlined,
} from '@ant-design/icons';
import { Tooltip } from 'antd';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { InfoCard, InfoCardProps } from 'components/containers';

import {
    CustomFieldDto,
    CustomFieldEntity,
    getCustomFieldsManagementRoles,
    useVisibleCustomFields,
} from 'features/domain/custom-field';
import { useCustomFieldsUpdateModal } from 'features/domain/custom-field/components/modals';

import styles from './CustomFieldsCard.module.scss';

const NO_CUSTOM_FIELDS: CustomFieldDto[] = [];

export const CustomFieldsCard: React.FC<CustomFieldEntity> = (entity) => {
    const { entityType, entityId } = entity;
    const { t } = useTranslation('customField', { keyPrefix: 'card' });

    const { query, visible } = useVisibleCustomFields({ entityType, entityId });
    const {
        data: customFields,
        isPending,
        isFetching,
        isError,
        refetch,
    } = query;

    const [editedCustomFields, setEditedCustomFields] =
        useState(NO_CUSTOM_FIELDS);
    const { modal, show } = useCustomFieldsUpdateModal({
        entity: { entityType, entityId },
        customFields: editedCustomFields,
    });

    const onEditClick = async () => {
        const { data: latestCustomFields, isSuccess } = await refetch();
        if (isSuccess) {
            setEditedCustomFields(latestCustomFields);
            show();
        }
    };

    if (!visible) {
        return null;
    }

    const renderVisibilityIcon = ({ visibleRoles }: CustomFieldDto) => {
        if (!visibleRoles) {
            return undefined;
        }
        const visibleToClients = visibleRoles.includes(
            'ROLE_COMPANY_CONTACT_PERSON',
        );
        return (
            <Tooltip
                title={t(
                    visibleToClients ? 'visibleToClients' : 'hiddenFromClients',
                )}
            >
                {visibleToClients ? <EyeOutlined /> : <EyeInvisibleOutlined />}
            </Tooltip>
        );
    };

    const items: InfoCardProps['listItems'] = customFields?.map(
        (customField) => ({
            icon: renderVisibilityIcon(customField),
            title: <span className={styles.key}>{customField.key}:</span>,
            value: <span className={styles.value}>{customField.value}</span>,
        }),
    );

    return (
        <>
            <InfoCard
                title={t('title')}
                icon={<ProfileOutlined />}
                loading={isPending}
                listItems={items}
                empty={!customFields?.length && (isError ? t('error') : true)}
                cardExtra={
                    <GuardedButton
                        roles={getCustomFieldsManagementRoles(entityType)}
                        type="text"
                        icon={<EditOutlined />}
                        aria-label={t('editButton')}
                        title={t('editButton')}
                        disabled={isPending || isError}
                        loading={isFetching && !isPending}
                        onClick={onEditClick}
                    />
                }
            />
            {modal}
        </>
    );
};
