import { CompanyDto } from 'features/domain/company';
import { useContactPersonFormItems } from 'features/domain/contact-person';
import { LocationDto } from 'features/domain/location';

import {
    Form,
    FormProps,
    useFormModal,
    UseFormModalProps,
} from 'components/forms';

interface UseContactPersonFormModalProps<T> extends UseFormModalProps<T> {
    createCredentials?: boolean;
    updateCredentials?: boolean;
    defaultCompany?: CompanyDto;
    defaultLocations?: LocationDto[];
}

export const useContactPersonFormModal = <T,>({
    createCredentials,
    updateCredentials,
    defaultCompany,
    defaultLocations,
    ...formModalProps
}: UseContactPersonFormModalProps<T>) => {
    const ns = 'contactPerson.modal.form';

    const [form] = Form.useForm<T>();

    const contactPersonFormItems: FormProps<T>['formItemsProps'] =
        useContactPersonFormItems({
            form,
            ns,
            createCredentials,
            updateCredentials,
            defaultCompany,
            defaultLocations,
        });

    return useFormModal<T>({
        ...formModalProps,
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
