import { useServiceRequestFormItems } from 'features/domain/service-request';
import {
    toTypeToUnitsMap,
    UnitBaseInfoDto,
    UnitDto,
} from 'features/domain/unit';

import {
    Form,
    FormModalFormProps,
    FormProps,
    useFormModal,
    UseFormModalProps,
} from 'components/forms';

interface ExpectedServiceRequestDto {
    units?: (UnitDto | UnitBaseInfoDto)[];
}

type ServiceRequestFormParams<T extends ExpectedServiceRequestDto> = T & {
    forklift?: UnitDto | UnitBaseInfoDto;
    forkliftComponent?: UnitDto | UnitBaseInfoDto;
};

export const useServiceRequestFormModal = <
    T extends ExpectedServiceRequestDto,
>({
    formProps: { onFinish: defaultOnFinish, ...formProps } = {},
    modalProps,
    defaultValue,
}: UseFormModalProps<T>) => {
    const [form] = Form.useForm<ServiceRequestFormParams<T>>();

    const unitsMap = toTypeToUnitsMap(defaultValue?.units);

    const formItems: FormProps<ServiceRequestFormParams<T>>['formItemsProps'] =
        useServiceRequestFormItems({
            form,
            defaultUnits: defaultValue?.units,
        });

    const onFinish: FormModalFormProps<
        ServiceRequestFormParams<T>
    >['onFinish'] = ({ forklift, forkliftComponent, ...values }) => {
        const units = [
            ...(forklift ? [forklift] : []),
            ...(forkliftComponent ? [forkliftComponent] : []),
        ];
        return defaultOnFinish?.({
            ...values,
            units: units.length ? units : undefined,
        } as T);
    };

    return useFormModal<ServiceRequestFormParams<T>>({
        defaultValue: defaultValue && {
            ...defaultValue,
            forklift: unitsMap.get('FORKLIFT')?.[0],
            forkliftComponent: unitsMap.get('FORKLIFT_COMPONENT')?.[0],
        },
        modalProps: {
            ...modalProps,
            style: {
                minWidth: '80vw',
                ...modalProps?.style,
            },
        },
        formProps: {
            layout: 'vertical',
            ...formProps,
            form,
            onFinish,
            formItemsProps: formItems,
        },
    });
};
