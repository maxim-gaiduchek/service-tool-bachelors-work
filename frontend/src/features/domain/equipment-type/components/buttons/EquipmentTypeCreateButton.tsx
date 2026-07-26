import React from 'react';

import { PlusOutlined } from '@ant-design/icons';
import { Tooltip } from 'antd';
import { useEquipmentTypeCreationModal } from 'features/domain/equipment-type';
import { UnitType } from 'features/domain/unit';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';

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

    const { t } = useTranslation();
    const ns = 'unit.page.general.root.equipmentType';

    return (
        <>
            <Tooltip title={t(`${ns}.addButton`)}>
                <GuardedButton
                    roles={['ROLE_ADMIN']}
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
