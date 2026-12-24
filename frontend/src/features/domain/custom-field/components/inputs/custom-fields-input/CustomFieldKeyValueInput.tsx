import React from 'react';

import { Form, Input } from 'antd';
import { useTranslation } from 'react-i18next';

import {
    CUSTOM_FIELD_KEY_MAX_LENGTH,
    CUSTOM_FIELD_VALUE_MAX_LENGTH,
} from 'features/domain/custom-field/types';

import styles from './CustomFieldsInput.module.scss';

interface CustomFieldKeyValueInputProps {
    name: number;
}

export const CustomFieldKeyValueInput: React.FC<
    CustomFieldKeyValueInputProps
> = ({ name }) => {
    const { t } = useTranslation('customField', { keyPrefix: 'input' });
    return (
        <div className={styles.keyValue}>
            <Form.Item
                name={[name, 'key']}
                className={styles.formItem}
                rules={[
                    {
                        required: true,
                        whitespace: true,
                        message: t('key.validation.required'),
                    },
                    {
                        max: CUSTOM_FIELD_KEY_MAX_LENGTH,
                        message: t('key.validation.max', {
                            max: CUSTOM_FIELD_KEY_MAX_LENGTH,
                        }),
                    },
                ]}
            >
                <Input
                    placeholder={t('key.placeholder')}
                    aria-label={t('key.label')}
                    maxLength={CUSTOM_FIELD_KEY_MAX_LENGTH}
                    showCount
                />
            </Form.Item>
            <Form.Item
                name={[name, 'value']}
                className={styles.formItem}
                rules={[
                    {
                        required: true,
                        whitespace: true,
                        message: t('value.validation.required'),
                    },
                    {
                        max: CUSTOM_FIELD_VALUE_MAX_LENGTH,
                        message: t('value.validation.max', {
                            max: CUSTOM_FIELD_VALUE_MAX_LENGTH,
                        }),
                    },
                ]}
            >
                <Input.TextArea
                    placeholder={t('value.placeholder')}
                    aria-label={t('value.label')}
                    maxLength={CUSTOM_FIELD_VALUE_MAX_LENGTH}
                    autoSize={{ minRows: 1, maxRows: 6 }}
                    showCount
                />
            </Form.Item>
        </div>
    );
};
