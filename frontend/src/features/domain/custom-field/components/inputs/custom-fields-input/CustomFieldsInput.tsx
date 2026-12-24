import React from 'react';

import { DeleteOutlined, PlusOutlined } from '@ant-design/icons';
import { Button, Form, Input } from 'antd';
import { useTranslation } from 'react-i18next';

import { hasAccess } from 'components/buttons';

import { useUser } from 'features/auth';

import {
    CLIENT_ROLE,
    CustomFieldVisibilityCheckbox,
} from 'features/domain/custom-field';
import { MAX_CUSTOM_FIELDS } from 'features/domain/custom-field/types';
import { WORKER_ROLES } from 'features/domain/user';

import { CustomFieldKeyValueInput } from './CustomFieldKeyValueInput';

import styles from './CustomFieldsInput.module.scss';

interface CustomFieldsInputProps {
    name: string;
}

export const CustomFieldsInput: React.FC<CustomFieldsInputProps> = ({
    name,
}) => {
    const { t } = useTranslation('customField', { keyPrefix: 'input' });
    const { user } = useUser();
    const isWorker = !!hasAccess(user, WORKER_ROLES);
    return (
        <Form.List name={name}>
            {(fields, { add, remove }) => (
                <div className={styles.rows}>
                    {fields.map((field) => (
                        <div key={field.key} className={styles.row}>
                            <Form.Item name={[field.name, 'id']} hidden>
                                <Input />
                            </Form.Item>
                            <CustomFieldKeyValueInput name={field.name} />
                            <div className={styles.actions}>
                                <CustomFieldVisibilityCheckbox
                                    name={field.name}
                                    hidden={!isWorker}
                                />
                                <Button
                                    type="text"
                                    danger
                                    icon={<DeleteOutlined />}
                                    aria-label={t('deleteButton')}
                                    title={t('deleteButton')}
                                    onClick={() => remove(field.name)}
                                />
                            </div>
                        </div>
                    ))}
                    <Button
                        type="dashed"
                        block
                        icon={<PlusOutlined />}
                        disabled={fields.length >= MAX_CUSTOM_FIELDS}
                        onClick={() =>
                            add({
                                key: '',
                                value: '',
                                visibleRoles: isWorker
                                    ? [...WORKER_ROLES]
                                    : [...WORKER_ROLES, CLIENT_ROLE],
                            })
                        }
                    >
                        {t('addButton')}
                    </Button>
                </div>
            )}
        </Form.List>
    );
};
