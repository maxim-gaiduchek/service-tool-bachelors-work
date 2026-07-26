import { App } from 'antd';
import { CompanyDto } from 'features/domain/company';
import {
    CreateContactPersonDto,
    useContactPersonCreateMutation,
} from 'features/domain/contact-person';
import { LocationDto } from 'features/domain/location';
import { buildUserName } from 'features/domain/user';
import { useLanguageConfig } from 'features/lang';
import { useTranslation } from 'react-i18next';

import { useContactPersonFormModal } from './useContactPersonFormModal';

interface UseContactPersonCreationModalProps {
    defaultCompany?: CompanyDto;
    defaultLocations?: LocationDto[];
}

export const useContactPersonCreationModal = ({
    defaultCompany,
    defaultLocations,
}: UseContactPersonCreationModalProps = {}) => {
    const { notification } = App.useApp();
    const { mutateAsync: createContactPerson, isPending: loading } =
        useContactPersonCreateMutation();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation();
    const ns = 'contactPerson.modal.create';

    const onFinish = async (dto: CreateContactPersonDto) => {
        try {
            const resultDto = await createContactPerson(dto);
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

    return useContactPersonFormModal<CreateContactPersonDto>({
        defaultCompany,
        defaultLocations,
        defaultValue: {
            company: defaultCompany,
            locations: defaultLocations,
        },
        createCredentials: true,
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
