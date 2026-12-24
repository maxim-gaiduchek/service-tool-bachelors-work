import React from 'react';

import { PlusOutlined } from '@ant-design/icons';
import { Tooltip } from 'antd';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';

import { useEquipmentTypeCreationModal } from 'features/domain/equipment-type';
import { UnitType } from 'features/domain/unit';
import { REFERENCE_DATA_MANAGEMENT_ROLES } from 'features/domain/user';

interface EquipmentTypeCreateButtonProps {
    defaultUnitType?: UnitType;
}

export const EquipmentTypeCreateButton: React.FC<
    EquipmentTypeCreateButtonProps
> = ({ defaultUnitType }) => {
    const {
        modal: equipmentTypeCreateModal,
        show: showEquipmentTypeCreateModal,
    } = useEquipmentTypeCreationModal({
        defaultUnitType,
    });

    const { t } = useTranslation('unit', {
        keyPrefix: 'page.general.root.equipmentType',
    });

    return (
        <>
            <Tooltip title={t('addButton')}>
                <GuardedButton
                    roles={REFERENCE_DATA_MANAGEMENT_ROLES}
                    onClick={showEquipmentTypeCreateModal}
                    icon={<PlusOutlined />}
                    size="small"
                    style={{
                        border: 'none',
                        backgroundColor: 'inherit',
                    }}
                />
            </Tooltip>
            {equipmentTypeCreateModal}
        </>
    );
};
