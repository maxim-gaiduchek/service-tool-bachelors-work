import React from 'react';

import { Checkbox, Form } from 'antd';
import { useTranslation } from 'react-i18next';

import { Role } from 'features/domain/user';

import styles from './CustomFieldsInput.module.scss';

export const CLIENT_ROLE: Role = 'ROLE_COMPANY_CONTACT_PERSON';

interface VisibleRolesCheckboxProps {
    id?: string;
    value?: Role[];
    onChange?: (roles: Role[]) => void;
}

const VisibleRolesCheckbox: React.FC<VisibleRolesCheckboxProps> = ({
    id,
    value = [],
    onChange,
}) => {
    const { t } = useTranslation('customField', { keyPrefix: 'input' });

    const onClientVisibilityChange = (visible: boolean) => {
        const otherRoles = value.filter((role) => role !== CLIENT_ROLE);
        onChange?.(visible ? [...otherRoles, CLIENT_ROLE] : otherRoles);
    };

    return (
        <Checkbox
            id={id}
            checked={value.includes(CLIENT_ROLE)}
            onChange={(e) => onClientVisibilityChange(e.target.checked)}
        >
            {t('visibleToClients')}
        </Checkbox>
    );
};

interface CustomFieldVisibilityCheckboxProps {
    name: number;
    hidden?: boolean;
}

export const CustomFieldVisibilityCheckbox: React.FC<
    CustomFieldVisibilityCheckboxProps
> = ({ name, hidden }) => (
    <Form.Item
        name={[name, 'visibleRoles']}
        className={styles.formItem}
        hidden={hidden}
    >
        <VisibleRolesCheckbox />
    </Form.Item>
);
