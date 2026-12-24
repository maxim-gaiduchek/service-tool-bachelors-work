import { useEffect, useMemo } from 'react';

import { LockOutlined } from '@ant-design/icons';
import { Select } from 'antd';
import { useTranslation } from 'react-i18next';

import { Form, FormItemsProps, FormProps, NamePath } from 'components/forms';

import {
    USER_REGISTRATION_TYPES,
    UserDtoWithCredentials,
} from 'features/domain/user';

import { useUserCredentialsCreationByAuthorityFormItemRows } from './useUserCredentialsCreationByAuthorityFormItemRows';
import { useUserCredentialsCreationByUserFormItemRows } from './useUserCredentialsCreationByUserFormItemRows';

export interface UseUserCredentialsCreationFormItemRowsProps<T> {
    form?: FormProps<T>['form'];
}

export const useUserCredentialsCreationFormItemRows = <
    T extends UserDtoWithCredentials,
>({
    form,
}: UseUserCredentialsCreationFormItemRowsProps<T>): FormItemsProps['rows'] => {
    const { t } = useTranslation('user', {
        keyPrefix: 'modal.credentials.create',
    });

    const registrationTypeNamePath = [
        'credentials',
        'registrationType',
    ] as NamePath<T>;

    const registrationType = Form.useWatch(registrationTypeNamePath, form);

    const registrationTypeSelectOptions = USER_REGISTRATION_TYPES.map(
        (option) => ({
            value: option,
            label: t(`option.${option}`),
        }),
    );

    useEffect(() => {
        if (!form || registrationType !== undefined) {
            return;
        }
        form.setFieldValue(registrationTypeNamePath, 'NONE');
    }, [form, registrationType]);

    const userRegistrationFormItems =
        useUserCredentialsCreationByUserFormItemRows<T>({ form });

    const authorityRegistrationFormItems =
        useUserCredentialsCreationByAuthorityFormItemRows<T>({ form });

    const credentialsFormItems = useMemo(() => {
        if (registrationType === 'USER_REGISTRATION') {
            return userRegistrationFormItems;
        }
        if (registrationType === 'AUTHORITY_REGISTRATION') {
            return authorityRegistrationFormItems;
        }
        return [];
    }, [
        authorityRegistrationFormItems,
        registrationType,
        userRegistrationFormItems,
    ]);

    return [
        {
            title: t('title'),
            icon: <LockOutlined />,
            cols: [
                {
                    span: 6,
                    items: [
                        {
                            field: 'registrationType',
                            name: registrationTypeNamePath,
                            label: false,
                            children: (
                                <Select
                                    options={registrationTypeSelectOptions}
                                    defaultValue="NONE"
                                />
                            ),
                        },
                    ],
                },
            ],
        },
        ...(credentialsFormItems ?? []),
    ];
};
