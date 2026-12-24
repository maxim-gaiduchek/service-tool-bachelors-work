import { FormProps, useFormModal, UseFormModalProps } from 'components/forms';

import { useModelFormItems } from 'features/domain/model';
import { UnitType } from 'features/domain/unit';

interface UseModelFormModalProps<T> extends UseFormModalProps<T> {
    unitType?: UnitType;
    manufacturerDisabled?: boolean;
}

export const useModelFormModal = <T,>({
    unitType,
    manufacturerDisabled,
    ...formModalProps
}: UseModelFormModalProps<T>) => {
    const modelFormItems: FormProps<T>['formItemsProps'] = useModelFormItems<T>(
        { ns: 'model:modal.form', unitType, manufacturerDisabled },
    );

    return useFormModal<T>({
        ...formModalProps,
        formProps: {
            layout: 'vertical',
            ...formModalProps.formProps,
            formItemsProps: modelFormItems,
        },
    });
};
