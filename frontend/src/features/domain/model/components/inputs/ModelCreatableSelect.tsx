import React, { useState } from 'react';

import { PlusOutlined } from '@ant-design/icons';
import { Button, SelectProps, Tag } from 'antd';
import { useTranslation } from 'react-i18next';

import { hasAccess } from 'components/buttons';
import { CustomSelectSingleProps } from 'components/inputs';
import { joinClassNames } from 'utils/class-names';

import { useUser } from 'features/auth';
import { IdDto } from 'features/common';

import {
    CreateModelDto,
    isNewModel,
    ModelReferenceDto,
    ModelSelect,
    useNewModelModal,
} from 'features/domain/model';
import { UnitType } from 'features/domain/unit';
import { REFERENCE_DATA_MANAGEMENT_ROLES } from 'features/domain/user';

import styles from './ModelCreatableSelect.module.scss';

const NEW_MODEL_OPTION_VALUE = -1;

interface ModelCreatableSelectProps extends Omit<
    CustomSelectSingleProps,
    | 'multiple'
    | 'valueType'
    | 'value'
    | 'onChange'
    | 'open'
    | 'onOpenChange'
    | 'popupRender'
> {
    value?: ModelReferenceDto;
    onChange?: (value: ModelReferenceDto | undefined) => void;
    unitType: UnitType;
    manufacturerId?: number;
    createButtonPlacement?: 'top' | 'bottom';
}

export const ModelCreatableSelect: React.FC<ModelCreatableSelectProps> = ({
    unitType,
    manufacturerId,
    createButtonPlacement = 'bottom',
    value,
    onChange,
    ...selectProps
}) => {
    const { user } = useUser();
    const { t } = useTranslation('model', { keyPrefix: 'input' });

    const [open, setOpen] = useState(false);
    const [search, setSearch] = useState('');
    const [modalDefaultValue, setModalDefaultValue] = useState<
        Partial<CreateModelDto>
    >({});

    const newModel = isNewModel(value) ? value : undefined;

    const { modal, show } = useNewModelModal({
        unitType,
        defaultValue: modalDefaultValue,
        onSubmit: (model) => onChange?.(model),
    });

    const canCreate = hasAccess(user, REFERENCE_DATA_MANAGEMENT_ROLES);
    const searchedName = search.trim();

    const handleCreateClick = () => {
        setModalDefaultValue({
            ...(searchedName ? { name: searchedName } : newModel),
            manufacturer:
                manufacturerId === undefined
                    ? undefined
                    : { id: manufacturerId },
        });
        setOpen(false);
        show();
    };

    const handleChange = (nextValue: number | IdDto | undefined) => {
        const id = typeof nextValue === 'object' ? nextValue.id : nextValue;
        if (id === NEW_MODEL_OPTION_VALUE) {
            return;
        }
        onChange?.(id === undefined ? undefined : { id });
    };

    const renderLabel = (label: React.ReactNode, optionValue: unknown) =>
        optionValue === NEW_MODEL_OPTION_VALUE ? (
            <span className={styles.newModelLabel}>
                <span className={styles.newModelName}>{label}</span>
                <Tag color="processing">{t('new')}</Tag>
            </span>
        ) : (
            label
        );

    const createAction = (
        <div
            className={joinClassNames(
                styles.action,
                styles[createButtonPlacement],
            )}
        >
            <Button
                block
                type="text"
                icon={<PlusOutlined />}
                className={styles.createButton}
                onMouseDown={(event) => event.preventDefault()}
                onClick={handleCreateClick}
            >
                {searchedName
                    ? t('createNamed', { name: searchedName })
                    : t('create')}
            </Button>
        </div>
    );

    const renderPopup: SelectProps['popupRender'] = (menu) => (
        <>
            {createButtonPlacement === 'top' && createAction}
            {menu}
            {createButtonPlacement === 'bottom' && createAction}
        </>
    );

    return (
        <>
            <ModelSelect
                {...selectProps}
                valueType="idDto"
                unitTypes={[unitType]}
                manufacturerIds={
                    manufacturerId === undefined ? undefined : [manufacturerId]
                }
                value={newModel ? NEW_MODEL_OPTION_VALUE : (value as IdDto)}
                onChange={handleChange}
                extraOptions={
                    newModel && [
                        { value: NEW_MODEL_OPTION_VALUE, label: newModel.name },
                    ]
                }
                optionRender={(option) =>
                    renderLabel(option.label, option.value)
                }
                labelRender={(option) =>
                    renderLabel(option.label ?? option.value, option.value)
                }
                open={open}
                onOpenChange={setOpen}
                showSearch={{ optionFilterProp: 'label', onSearch: setSearch }}
                popupRender={canCreate ? renderPopup : undefined}
            />
            {modal}
        </>
    );
};
