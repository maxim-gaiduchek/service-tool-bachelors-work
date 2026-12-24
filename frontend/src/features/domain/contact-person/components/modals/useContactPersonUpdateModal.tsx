import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import { useLanguageConfig } from 'features/lang';

import {
    ContactPersonDto,
    UpdateContactPersonDto,
    useContactPersonUpdateMutation,
} from 'features/domain/contact-person';
import { buildUserName } from 'features/domain/user';

import { useContactPersonFormModal } from './useContactPersonFormModal';

interface UseContactPersonUpdateModalProps {
    contactPerson: ContactPersonDto;
}

export const useContactPersonUpdateModal = ({
    contactPerson,
}: UseContactPersonUpdateModalProps) => {
    const { notification } = App.useApp();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation('contactPerson', {
        keyPrefix: 'modal.update',
    });
    const { mutateAsync: updateContactPerson, isPending: loading } =
        useContactPersonUpdateMutation({ errorTitle: () => t('error') });

    const onFinish = async (dto: UpdateContactPersonDto) => {
        const resultDto = await updateContactPerson({
            id: contactPerson.id,
            entity: dto,
        });
        notification.success({
            description: t('success', {
                fullName: buildUserName(resultDto, lang),
            }),
        });
    };

    return useContactPersonFormModal<UpdateContactPersonDto>({
        entityId: contactPerson.id,
        defaultValue: contactPerson,
        credentialsActionType: 'update',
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
