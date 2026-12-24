import { useMemo } from 'react';

import { FormProps } from 'components/forms';

import { UserBaseInfoDto, UserCredentialsDto } from 'features/domain/user';

import { useUserCredentialsCreationFormItemRows } from './create';
import { useUserCredentialsUpdateFormItemRows } from './update';

type UserCredentialsActionType = 'create' | 'update';

export interface UseUserCredentialsFormItemsProps<T> {
    form?: FormProps<T>['form'];
    credentialsActionType: UserCredentialsActionType;
}

export type UserDtoWithCredentials = UserBaseInfoDto & {
    credentials?: UserCredentialsDto;
};

export const useUserCredentialsFormItems = <T extends UserDtoWithCredentials>({
    form,
    credentialsActionType,
}: UseUserCredentialsFormItemsProps<T>): FormProps<T>['formItemsProps'] => {
    const credentialsCreationFormItemRows =
        useUserCredentialsCreationFormItemRows<T>({
            form,
        });
    const credentialsUpdateFormItemRows =
        useUserCredentialsUpdateFormItemRows();

    const credentialsFormItems = useMemo(() => {
        if (credentialsActionType === 'create') {
            return credentialsCreationFormItemRows ?? [];
        }
        if (credentialsActionType === 'update') {
            return credentialsUpdateFormItemRows ?? [];
        }
        return [];
    }, [
        credentialsActionType,
        credentialsCreationFormItemRows,
        credentialsUpdateFormItemRows,
    ]);

    return {
        ns: 'user:modal.credentials.form',
        rows: credentialsFormItems,
    };
};
