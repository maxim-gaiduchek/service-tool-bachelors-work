import { IdDto } from 'features/common';
import { useLocationFormItems } from 'features/domain/location';

import { FormProps, useFormModal, UseFormModalProps } from 'components/forms';

interface ExpectedLocationDto {
    region: IdDto;
    company: IdDto;
}

export const useLocationFormModal = <T extends ExpectedLocationDto>(
    formModalProps: UseFormModalProps<T>,
) => {
    const ns = 'location.modal.form';

    const locationFormItems: FormProps<T>['formItemsProps'] =
        useLocationFormItems({
            ns,
            defaultRegion: formModalProps.defaultValue?.region,
            defaultCompany: formModalProps.defaultValue?.company,
        });

    return useFormModal<T>({
        ...formModalProps,
        formProps: {
            layout: 'vertical',
            ...formModalProps.formProps,
            formItemsProps: locationFormItems,
        },
    });
};
