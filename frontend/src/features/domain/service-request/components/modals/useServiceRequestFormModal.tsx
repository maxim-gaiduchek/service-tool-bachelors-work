import { Form, FormModalFormProps, FormProps } from 'components/forms';

import {
    CustomFieldsFormModalProps,
    useCustomFieldsFormModal,
} from 'features/domain/custom-field';
import { useServiceRequestFormItems } from 'features/domain/service-request';
import {
    toTypeToUnitsMap,
    UnitBaseInfoDto,
    UnitDto,
} from 'features/domain/unit';

interface ExpectedServiceRequestDto {
    units?: (UnitDto | UnitBaseInfoDto)[];
}

type ServiceRequestFormParams<T extends ExpectedServiceRequestDto> = T & {
    truck?: UnitDto | UnitBaseInfoDto;
    attachment?: UnitDto | UnitBaseInfoDto;
};

export const useServiceRequestFormModal = <
    T extends ExpectedServiceRequestDto,
>({
    formProps: { onFinish: defaultOnFinish, ...formProps } = {},
    modalProps,
    defaultValue,
    entityId,
}: CustomFieldsFormModalProps<T>) => {
    const [form] = Form.useForm<ServiceRequestFormParams<T>>();

    const unitsMap = toTypeToUnitsMap(defaultValue?.units);

    const formItems: FormProps<ServiceRequestFormParams<T>>['formItemsProps'] =
        useServiceRequestFormItems({
            form,
            defaultUnits: defaultValue?.units,
        });

    const onFinish: FormModalFormProps<
        ServiceRequestFormParams<T>
    >['onFinish'] = ({ truck, attachment, ...values }) => {
        const units = [
            ...(truck ? [truck] : []),
            ...(attachment ? [attachment] : []),
        ];
        return defaultOnFinish?.({
            ...values,
            units: units.length ? units : undefined,
        } as T);
    };

    return useCustomFieldsFormModal<ServiceRequestFormParams<T>>({
        entityType: 'SERVICE_REQUEST',
        entityId,
        defaultValue: defaultValue && {
            ...defaultValue,
            truck: unitsMap.get('TRUCK')?.[0],
            attachment: unitsMap.get('ATTACHMENT')?.[0],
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
