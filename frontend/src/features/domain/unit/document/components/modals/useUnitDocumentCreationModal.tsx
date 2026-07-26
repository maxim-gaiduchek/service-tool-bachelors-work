import { App } from 'antd';
import { UnitDto } from 'features/domain/unit';
import {
    CreateUnitDocumentDto,
    useUnitDocumentCreateMutation,
} from 'features/domain/unit/document';
import { useTranslation } from 'react-i18next';

import { useUnitDocumentFormModal } from './useUnitDocumentFormModal';

interface UseUnitDocumentCreationModalHook {
    unit: UnitDto;
}

export const useUnitDocumentCreationModal = ({
    unit,
}: UseUnitDocumentCreationModalHook) => {
    const { notification } = App.useApp();
    const { mutateAsync: createUnitDocument, isPending: loading } =
        useUnitDocumentCreateMutation();

    const { t } = useTranslation();
    const ns = 'unit.page.detail.document.modal.create';

    const onFinish = async ({ files, ...dto }: CreateUnitDocumentDto) => {
        try {
            const fileObj = files?.[0]?.originFileObj;
            if (!fileObj) {
                return createUnitDocument({
                    unitId: unit.id,
                    dto,
                }).then(() => {
                    notification.success({
                        description: t(`${ns}.success`),
                    });
                });
            }
            const file =
                fileObj instanceof File
                    ? fileObj
                    : new File([fileObj], files[0]?.name ?? 'document', {
                          type: (fileObj as Blob).type,
                      });
            return createUnitDocument({ unitId: unit.id, dto, file }).then(
                () => {
                    notification.success({
                        description: t(`${ns}.success`),
                    });
                },
            );
        } catch (e) {
            notification.error({
                description: t(`${ns}.error`),
            });
            throw e;
        }
    };

    return useUnitDocumentFormModal<CreateUnitDocumentDto>({
        modalProps: {
            title: t(`${ns}.title`),
            confirmLoading: loading,
        },
        formProps: {
            onFinish,
            disabled: loading,
        },
    });
};
