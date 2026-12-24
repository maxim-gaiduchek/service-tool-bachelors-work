import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import { UnitDto } from 'features/domain/unit';
import {
    CreateUnitDocumentDto,
    useUnitDocumentCreateMutation,
} from 'features/domain/unit/document';

import { useUnitDocumentFormModal } from './useUnitDocumentFormModal';

interface UseUnitDocumentCreationModalHook {
    unit: UnitDto;
}

export const useUnitDocumentCreationModal = ({
    unit,
}: UseUnitDocumentCreationModalHook) => {
    const { notification } = App.useApp();

    const { t } = useTranslation('unit', {
        keyPrefix: 'page.detail.document.modal.create',
    });
    const { mutateAsync: createUnitDocument, isPending: loading } =
        useUnitDocumentCreateMutation({ errorTitle: () => t('error') });

    const onFinish = async ({ files, ...dto }: CreateUnitDocumentDto) => {
        const fileObj = files?.[0]?.originFileObj;
        if (!fileObj) {
            return createUnitDocument({
                unitId: unit.id,
                dto,
            }).then(() => {
                notification.success({
                    description: t('success'),
                });
            });
        }
        const file =
            fileObj instanceof File
                ? fileObj
                : new File([fileObj], files[0]?.name ?? 'document', {
                      type: (fileObj as Blob).type,
                  });
        return createUnitDocument({ unitId: unit.id, dto, file }).then(() => {
            notification.success({
                description: t('success'),
            });
        });
    };

    return useUnitDocumentFormModal<CreateUnitDocumentDto>({
        modalProps: {
            title: t('title'),
            confirmLoading: loading,
        },
        formProps: {
            onFinish,
            disabled: loading,
        },
    });
};
