import {
    ContactsOutlined,
    EditOutlined,
    InfoCircleOutlined,
    MailOutlined,
    PhoneOutlined,
    TeamOutlined,
} from '@ant-design/icons';
import { Input } from 'antd';
import { useTranslation } from 'react-i18next';

import { hasAccess } from 'components/buttons';
import { FormProps } from 'components/forms';
import { PHONE_PATTERN } from 'utils/patterns';

import { useUser } from 'features/auth';

import { RegionSelect } from 'features/domain/region';
import {
    ADMIN_MANAGEMENT_ROLES,
    RoleSelect,
    SexSelect,
    UserDtoWithCredentials,
    useUserCredentialsFormItems,
    UseUserCredentialsFormItemsProps,
    WORKER_ROLES,
} from 'features/domain/user';

export interface UseWorkerFormItemsProps<T> {
    form: FormProps<T>['form'];
    ns: string;
    credentialsActionType: UseUserCredentialsFormItemsProps<T>['credentialsActionType'];
}

export const useWorkerFormItems = <T extends UserDtoWithCredentials>({
    form,
    ns,
    credentialsActionType,
}: UseWorkerFormItemsProps<T>): FormProps<T>['formItemsProps'] => {
    const { t } = useTranslation();
    const { user } = useUser();

    const grantableRoles = hasAccess(user, ADMIN_MANAGEMENT_ROLES)
        ? WORKER_ROLES
        : WORKER_ROLES.filter((role) => role !== 'ROLE_ADMIN');

    const userCredentialsItems = useUserCredentialsFormItems({
        form,
        credentialsActionType,
    });

    return {
        ns,
        rows: [
            {
                gutter: 16,
                cols: [
                    {
                        span: 8,
                        section: 'general',
                        icon: <InfoCircleOutlined />,
                        items: [
                            {
                                field: 'firstName',
                                rules: [
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.fields.firstName.validation.required`,
                                        ),
                                    },
                                    {
                                        max: 255,
                                        message: t(
                                            `${ns}.fields.firstName.validation.max`,
                                            { max: 255 },
                                        ),
                                    },
                                ],
                                children: (
                                    <Input
                                        prefix={<EditOutlined />}
                                        placeholder={t(
                                            `${ns}.fields.firstName.placeholder`,
                                        )}
                                        type="text"
                                        showCount
                                        maxLength={255}
                                    />
                                ),
                            },
                            {
                                field: 'lastName',
                                rules: [
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.fields.lastName.validation.required`,
                                        ),
                                    },
                                    {
                                        max: 255,
                                        message: t(
                                            `${ns}.fields.lastName.validation.max`,
                                            { max: 255 },
                                        ),
                                    },
                                ],
                                children: (
                                    <Input
                                        prefix={<EditOutlined />}
                                        placeholder={t(
                                            `${ns}.fields.lastName.placeholder`,
                                        )}
                                        type="text"
                                        showCount
                                        maxLength={255}
                                    />
                                ),
                            },
                            {
                                field: 'middleName',
                                rules: [
                                    {
                                        max: 255,
                                        message: t(
                                            `${ns}.fields.middleName.validation.max`,
                                            { max: 255 },
                                        ),
                                    },
                                ],
                                children: (
                                    <Input
                                        prefix={<EditOutlined />}
                                        placeholder={t(
                                            `${ns}.fields.middleName.placeholder`,
                                        )}
                                        type="text"
                                        showCount
                                        maxLength={255}
                                    />
                                ),
                            },
                            {
                                field: 'sex',
                                rules: [
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.fields.sex.validation.required`,
                                        ),
                                    },
                                ],
                                children: (
                                    <SexSelect
                                        placeholder={t(
                                            `${ns}.fields.sex.placeholder`,
                                        )}
                                    />
                                ),
                            },
                        ],
                    },
                    {
                        span: 8,
                        section: 'contact',
                        icon: <ContactsOutlined />,
                        items: [
                            {
                                field: 'email',
                                rules: [
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.fields.email.validation.required`,
                                        ),
                                    },
                                    {
                                        max: 1023,
                                        message: t(
                                            `${ns}.fields.email.validation.max`,
                                            { max: 1023 },
                                        ),
                                    },
                                ],
                                children: (
                                    <Input
                                        prefix={<MailOutlined />}
                                        placeholder={t(
                                            `${ns}.fields.email.placeholder`,
                                        )}
                                        type="email"
                                        showCount
                                        maxLength={1023}
                                    />
                                ),
                            },
                            {
                                field: 'phone',
                                rules: [
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.fields.phone.validation.required`,
                                        ),
                                    },
                                    {
                                        max: 1023,
                                        message: t(
                                            `${ns}.fields.phone.validation.max`,
                                            { max: 1023 },
                                        ),
                                    },
                                    {
                                        pattern: PHONE_PATTERN,
                                        message: t(
                                            `${ns}.fields.phone.validation.pattern`,
                                        ),
                                    },
                                ],
                                children: (
                                    <Input
                                        prefix={<PhoneOutlined />}
                                        placeholder={t(
                                            `${ns}.fields.phone.placeholder`,
                                        )}
                                        type="text"
                                        showCount
                                        maxLength={1023}
                                    />
                                ),
                            },
                        ],
                    },
                    {
                        span: 8,
                        section: 'work',
                        icon: <TeamOutlined />,
                        items: [
                            {
                                field: 'regions',
                                rules: [
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.fields.regions.validation.required`,
                                        ),
                                    },
                                ],
                                children: (
                                    <RegionSelect
                                        multiple
                                        valueType="idDto"
                                        allowClear
                                        placeholder={t(
                                            `${ns}.fields.regions.placeholder`,
                                        )}
                                    />
                                ),
                            },
                            {
                                field: 'roles',
                                rules: [
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.fields.roles.validation.required`,
                                        ),
                                    },
                                ],
                                children: (
                                    <RoleSelect
                                        mode="multiple"
                                        allowClear
                                        placeholder={t(
                                            `${ns}.fields.roles.placeholder`,
                                        )}
                                        rolesOptions={grantableRoles}
                                    />
                                ),
                            },
                        ],
                    },
                ],
            },
            ...(userCredentialsItems?.rows ?? []),
        ],
    };
};
