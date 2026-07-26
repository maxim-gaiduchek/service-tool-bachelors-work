import { App } from 'antd';
import {
    ContactPersonDto,
    UpdateContactPersonDto,
    useContactPersonUpdateMutation,
} from 'features/domain/contact-person';
import { buildUserName } from 'features/domain/user';
import { useLanguageConfig } from 'features/lang';
import { useTranslation } from 'react-i18next';

import { useContactPersonFormModal } from './useContactPersonFormModal';

interface UseContactPersonUpdateModalProps {
    contactPerson: ContactPersonDto;
}

export const useContactPersonUpdateModal = ({
    contactPerson,
}: UseContactPersonUpdateModalProps) => {
    const { notification } = App.useApp();
    const { mutateAsync: updateContactPerson, isPending: loading } =
        useContactPersonUpdateMutation();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation();
    const ns = 'contactPerson.modal.update';

    const onFinish = async (dto: UpdateContactPersonDto) => {
        try {
            const resultDto = await updateContactPerson({
                id: contactPerson.id,
                entity: dto,
            });
            notification.success({
                description: t(`${ns}.success`, {
                    fullName: buildUserName(resultDto, lang),
                }),
            });
        } catch (e) {
            notification.error({
                description: t(`${ns}.error`),
            });
            throw e;
        }
    };

    return useContactPersonFormModal<UpdateContactPersonDto>({
        defaultValue: contactPerson,
        updateCredentials: true,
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
