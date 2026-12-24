import { useTranslation } from 'react-i18next';

import { CreateModelDto } from 'features/domain/model';
import { UnitType } from 'features/domain/unit';

import { useModelFormModal } from './useModelFormModal';

interface UseNewModelModalProps {
    unitType: UnitType;
    defaultValue: Partial<CreateModelDto>;
    onSubmit: (model: CreateModelDto) => void;
}

export const useNewModelModal = ({
    unitType,
    defaultValue,
    onSubmit,
}: UseNewModelModalProps) => {
    const { t } = useTranslation('model', { keyPrefix: 'modal.new' });

    return useModelFormModal<CreateModelDto>({
        unitType,
        manufacturerDisabled: defaultValue.manufacturer !== undefined,
        defaultValue,
        modalProps: {
            title: t('title'),
            okText: t('ok'),
        },
        formProps: {
            onFinish: ({ name, description, manufacturer }) =>
                onSubmit({ name: name.trim(), description, manufacturer }),
        },
    });
};
