import {
    ContactsOutlined,
    EditOutlined,
    InfoCircleOutlined,
    MailOutlined,
    PhoneOutlined,
    TeamOutlined,
} from '@ant-design/icons';
import { Input } from 'antd';
import { CompanyDto, CompanySelect } from 'features/domain/company';
import { LocationDto, LocationTableSelect } from 'features/domain/location';
import { SexSelect, useUserCredentialsFormItems } from 'features/domain/user';
import { useTranslation } from 'react-i18next';

import { FormProps } from 'components/forms';
import { PHONE_PATTERN } from 'utils/patterns';

interface UseWorkerFormItemsProps<T> {
    form: FormProps<T>['form'];
    ns: string;
    createCredentials?: boolean;
    updateCredentials?: boolean;
    defaultCompany?: CompanyDto;
    defaultLocations?: LocationDto[];
}

export const useContactPersonFormItems = <T,>({
    form,
    ns,
    createCredentials,
    updateCredentials,
    defaultCompany,
    defaultLocations,
}: UseWorkerFormItemsProps<T>): FormProps<T>['formItemsProps'] => {
    const { t } = useTranslation();

    const userCredentialsItems = useUserCredentialsFormItems({
        form,
        createCredentials,
        updateCredentials,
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
                                        allowClear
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
                                        allowClear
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
                                        allowClear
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
                                        allowClear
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
                                        allowClear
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
                                        allowClear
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
                                field: 'company',
                                name: ['company', 'id'],
                                rules: [
                                    {
                                        required: true,
                                        message: t(
                                            `${ns}.fields.company.validation.required`,
                                        ),
                                    },
                                ],
                                children: (
                                    <CompanySelect
                                        placeholder={t(
                                            `${ns}.fields.company.placeholder`,
                                        )}
                                        disabled={!!defaultCompany}
                                        allowClear
                                    />
                                ),
                            },
                            {
                                field: 'locations',
                                children: (
                                    <LocationTableSelect
                                        multiple
                                        valueType="idDto"
                                        placeholder={t(
                                            `${ns}.fields.locations.placeholder`,
                                        )}
                                        disabled={!!defaultLocations?.length}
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
