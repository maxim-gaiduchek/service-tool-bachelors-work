import React, { ReactNode } from 'react';

import {
    DeleteOutlined,
    EditOutlined,
    EyeInvisibleOutlined,
    EyeOutlined,
    PlusOutlined,
    SwapOutlined,
} from '@ant-design/icons';
import { Flex, Typography } from 'antd';
import { useTranslation } from 'react-i18next';

import { isJsonObject, JsonValue } from 'features/json';

import { HistoryDto, HistoryTextValue } from 'features/domain/history';

import styles from './CustomFieldsHistoryChanges.module.scss';

const CUSTOM_FIELDS_FIELD = 'customFields';
const CLIENT_ROLE = 'ROLE_COMPANY_CONTACT_PERSON';

interface CustomFieldHistoryValue {
    id?: number;
    key?: string;
    value?: string;
    visibleRoles?: string[];
}

interface CustomFieldsHistoryLine {
    key: string;
    icon: ReactNode;
    content: ReactNode;
}

const toCustomFields = (value: JsonValue | undefined) =>
    (Array.isArray(value) ? value : [])
        .filter(isJsonObject)
        .map((item) => item as CustomFieldHistoryValue);

const isVisibleToClients = (customField: CustomFieldHistoryValue) =>
    customField.visibleRoles?.includes(CLIENT_ROLE);

interface CustomFieldsHistoryChangesProps {
    history: HistoryDto;
}

export const CustomFieldsHistoryChanges: React.FC<
    CustomFieldsHistoryChangesProps
> = ({ history }) => {
    const { t } = useTranslation('customField', { keyPrefix: 'history' });

    const change = history.changes?.find(
        (item) => item.fieldName === CUSTOM_FIELDS_FIELD,
    );
    const oldFields = toCustomFields(change?.oldValue);
    const newFields = toCustomFields(change?.newValue);
    const oldById = new Map(oldFields.map((field) => [field.id, field]));
    const newById = new Map(newFields.map((field) => [field.id, field]));

    const renderField = (field: CustomFieldHistoryValue, old = false) => (
        <Flex vertical>
            <Typography.Text strong type={old ? 'secondary' : undefined}>
                {field.key}
            </Typography.Text>
            <HistoryTextValue value={field.value ?? ''} old={old} />
        </Flex>
    );

    const lines: CustomFieldsHistoryLine[] = [];
    newFields
        .filter((field) => !oldById.has(field.id))
        .forEach((field) =>
            lines.push({
                key: `added-${field.id}`,
                icon: <PlusOutlined />,
                content: (
                    <>
                        <Typography.Text>{t('added')}</Typography.Text>
                        {renderField(field)}
                    </>
                ),
            }),
        );
    newFields.forEach((newField) => {
        const oldField = oldById.get(newField.id);
        if (!oldField) {
            return;
        }
        if (
            oldField.key !== newField.key ||
            oldField.value !== newField.value
        ) {
            lines.push({
                key: `changed-${newField.id}`,
                icon: <EditOutlined />,
                content: (
                    <>
                        <Typography.Text>{t('changed')}</Typography.Text>
                        {renderField(oldField, true)}
                        {renderField(newField)}
                    </>
                ),
            });
        }
        const oldVisible = isVisibleToClients(oldField);
        const newVisible = isVisibleToClients(newField);
        if (
            oldField.visibleRoles &&
            newField.visibleRoles &&
            oldVisible !== newVisible
        ) {
            lines.push({
                key: `visibility-${newField.id}`,
                icon: newVisible ? <EyeOutlined /> : <EyeInvisibleOutlined />,
                content: (
                    <Typography.Text>
                        {t(
                            newVisible ? 'shownToClients' : 'hiddenFromClients',
                            {
                                name: newField.key,
                            },
                        )}
                    </Typography.Text>
                ),
            });
        }
    });
    oldFields
        .filter((field) => !newById.has(field.id))
        .forEach((field) =>
            lines.push({
                key: `removed-${field.id}`,
                icon: <DeleteOutlined />,
                content: (
                    <>
                        <Typography.Text>{t('removed')}</Typography.Text>
                        {renderField(field, true)}
                    </>
                ),
            }),
        );
    const oldOrder = oldFields
        .filter((field) => newById.has(field.id))
        .map((field) => field.id);
    const newOrder = newFields
        .filter((field) => oldById.has(field.id))
        .map((field) => field.id);
    if (oldOrder.some((id, index) => id !== newOrder[index])) {
        lines.push({
            key: 'reordered',
            icon: <SwapOutlined />,
            content: <Typography.Text>{t('reordered')}</Typography.Text>,
        });
    }

    if (!lines.length) {
        return null;
    }
    return (
        <Flex vertical gap="small">
            {lines.map((line) => (
                <Flex key={line.key} gap="small" align="start">
                    <span className={styles.icon}>{line.icon}</span>
                    <Flex vertical className={styles.content}>
                        {line.content}
                    </Flex>
                </Flex>
            ))}
        </Flex>
    );
};
