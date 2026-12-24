import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import { useLanguageConfig } from 'features/lang';

import { CompanyDto } from 'features/domain/company';
import {
    CreateContactPersonDto,
    useContactPersonCreateMutation,
} from 'features/domain/contact-person';
import { LocationDto } from 'features/domain/location';
import { buildUserName } from 'features/domain/user';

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

    const { lang } = useLanguageConfig();
    const { t } = useTranslation('contactPerson', {
        keyPrefix: 'modal.create',
    });
    const { mutateAsync: createContactPerson, isPending: loading } =
        useContactPersonCreateMutation({ errorTitle: () => t('error') });

    const onFinish = async ({
        credentials,
        ...createContactPersonDto
    }: CreateContactPersonDto) => {
        const dto = {
            ...createContactPersonDto,
            credentials:
                credentials && credentials.registrationType !== 'NONE'
                    ? {
                          ...credentials,
                          email: createContactPersonDto.email,
                      }
                    : undefined,
        };
        const resultDto = await createContactPerson(dto);
        notification.success({
            description: t('success', {
                fullName: buildUserName(resultDto, lang),
            }),
        });
    };

    return useContactPersonFormModal<CreateContactPersonDto>({
        defaultCompany,
        defaultLocations,
        defaultValue: {
            company: defaultCompany,
            locations: defaultLocations,
        },
        credentialsActionType: 'create',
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
