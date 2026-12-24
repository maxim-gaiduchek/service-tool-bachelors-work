import { Form, FormProps } from 'components/forms';

import { CompanyDto } from 'features/domain/company';
import {
    useContactPersonFormItems,
    UseContactPersonFormItemsProps,
} from 'features/domain/contact-person';
import {
    CustomFieldsFormModalProps,
    useCustomFieldsFormModal,
} from 'features/domain/custom-field';
import { LocationDto } from 'features/domain/location';
import { UserDtoWithCredentials } from 'features/domain/user';

export interface UseContactPersonFormModalProps<
    T,
> extends CustomFieldsFormModalProps<T> {
    credentialsActionType: UseContactPersonFormItemsProps<T>['credentialsActionType'];
    defaultCompany?: CompanyDto;
    defaultLocations?: LocationDto[];
}

export const useContactPersonFormModal = <T extends UserDtoWithCredentials>({
    credentialsActionType,
    defaultCompany,
    defaultLocations,
    ...formModalProps
}: UseContactPersonFormModalProps<T>) => {
    const ns = 'contactPerson:modal.form';

    const [form] = Form.useForm<T>();

    const contactPersonFormItems: FormProps<T>['formItemsProps'] =
        useContactPersonFormItems({
            form,
            ns,
            credentialsActionType,
            defaultCompany,
            defaultLocations,
        });

    return useCustomFieldsFormModal<T>({
        ...formModalProps,
        entityType: 'USER',
        modalProps: {
            ...formModalProps.modalProps,
            style: {
                minWidth: '80vw',
                ...formModalProps.modalProps?.style,
            },
        },
        formProps: {
            layout: 'vertical',
            ...formModalProps.formProps,
            form,
            formItemsProps: contactPersonFormItems,
        },
    });
};
