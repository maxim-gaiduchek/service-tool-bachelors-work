import { useEffect, useState } from 'react';

import { useQueryClient } from '@tanstack/react-query';
import { FormInstance } from 'antd';

import { useFormModal, UseFormModalProps } from 'components/forms';

import { useUser } from 'features/auth';

import {
    CustomFieldEntityType,
    UpdateCustomFieldsDto,
} from 'features/domain/custom-field';
import { customFieldApi } from 'features/domain/custom-field/api/custom-field.api';
import { customFieldKeysFactory } from 'features/domain/custom-field/api/custom-field.keys';

import { CustomFieldsFormSection } from './CustomFieldsFormSection';

export interface CustomFieldsFormModalProps<
    Values,
> extends UseFormModalProps<Values> {
    entityId?: number;
    copyFromEntityId?: number;
}

interface UseCustomFieldsFormModalProps<
    Values,
> extends CustomFieldsFormModalProps<Values> {
    entityType: CustomFieldEntityType;
}

export type CustomFieldsFormStatus = 'loading' | 'ready' | 'error';

export const useCustomFieldsFormModal = <Values,>({
    entityType,
    entityId,
    copyFromEntityId,
    modalProps,
    formProps,
    ...props
}: UseCustomFieldsFormModalProps<Values>) => {
    const queryClient = useQueryClient();
    const { user } = useUser();
    const sourceId = entityId ?? copyFromEntityId;
    const [status, setStatus] = useState<CustomFieldsFormStatus>(
        sourceId ? 'loading' : 'ready',
    );

    const onFinish = async (values: Values) => {
        await formProps?.onFinish?.(values);
        if (entityId) {
            queryClient.invalidateQueries({
                queryKey: customFieldKeysFactory.entity({
                    entityType,
                    entityId,
                }),
            });
        }
    };

    const formModal = useFormModal<Values>({
        ...props,
        modalProps: {
            ...modalProps,
            okButtonProps: {
                ...modalProps?.okButtonProps,
                disabled:
                    modalProps?.okButtonProps?.disabled ||
                    (!!copyFromEntityId && status === 'loading'),
            },
            children: (
                <>
                    {modalProps?.children}
                    <CustomFieldsFormSection status={status} />
                </>
            ),
        },
        formProps: { ...formProps, onFinish },
    });
    const { open, form } = formModal;

    useEffect(() => {
        if (!open || !sourceId) {
            return undefined;
        }
        let active = true;
        const entity = { entityType, entityId: sourceId };
        queryClient
            .fetchQuery({
                queryKey: customFieldKeysFactory.customFields(
                    entity,
                    user?.currentRole,
                ),
                queryFn: () => customFieldApi.getAll(entity),
                staleTime: 0,
            })
            .then((customFields) => {
                if (active) {
                    (
                        form as unknown as FormInstance<UpdateCustomFieldsDto>
                    ).setFieldsValue({
                        customFields: entityId
                            ? customFields
                            : customFields.map((customField) => ({
                                  ...customField,
                                  id: undefined,
                              })),
                    });
                    setStatus('ready');
                }
            })
            .catch(() => {
                if (active) {
                    setStatus('error');
                }
            });
        return () => {
            active = false;
            setStatus('loading');
        };
    }, [open, entityType, entityId, copyFromEntityId]);

    return formModal;
};
