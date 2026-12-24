import { FormProps } from 'components/forms';

import { IdDto } from 'features/common';

import {
    CustomFieldsFormModalProps,
    useCustomFieldsFormModal,
} from 'features/domain/custom-field';
import { useLocationFormItems } from 'features/domain/location';

interface ExpectedLocationDto {
    region: IdDto;
    company: IdDto;
}

export const useLocationFormModal = <T extends ExpectedLocationDto>(
    formModalProps: CustomFieldsFormModalProps<T>,
) => {
    const ns = 'location:modal.form';

    const locationFormItems: FormProps<T>['formItemsProps'] =
        useLocationFormItems({
            ns,
            defaultRegion: formModalProps.defaultValue?.region,
            defaultCompany: formModalProps.defaultValue?.company,
        });

    return useCustomFieldsFormModal<T>({
        ...formModalProps,
        entityType: 'LOCATION',
        formProps: {
            layout: 'vertical',
            ...formModalProps.formProps,
            formItemsProps: locationFormItems,
        },
    });
};
