import React from 'react';

import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import { useFormModal } from 'components/forms';

import {
    CustomFieldDto,
    CustomFieldEntity,
    UpdateCustomFieldsDto,
    useCustomFieldsUpdateMutation,
} from 'features/domain/custom-field';
import { CustomFieldsInput } from 'features/domain/custom-field/components/inputs';

interface UseCustomFieldsUpdateModalProps {
    entity: CustomFieldEntity;
    customFields: CustomFieldDto[];
}

export const useCustomFieldsUpdateModal = ({
    entity,
    customFields,
}: UseCustomFieldsUpdateModalProps) => {
    const { notification } = App.useApp();
    const { t } = useTranslation('customField', { keyPrefix: 'modal.update' });
    const { mutateAsync: updateCustomFields, isPending: loading } =
        useCustomFieldsUpdateMutation(entity, {
            errorTitle: () => t('error'),
        });

    const onFinish = async (dto: UpdateCustomFieldsDto) => {
        await updateCustomFields({ customFields: dto.customFields ?? [] });
        notification.success({ description: t('success') });
    };

    return useFormModal<UpdateCustomFieldsDto>({
        defaultValue: { customFields },
        modalProps: {
            title: t('title'),
            width: 900,
            confirmLoading: loading,
            children: <CustomFieldsInput name="customFields" />,
        },
        formProps: {
            onFinish,
            disabled: loading,
        },
    });
};
