import React from 'react';

import { PlusOutlined } from '@ant-design/icons';
import { Tooltip } from 'antd';
import { useManufacturerCreationModal } from 'features/domain/manufacturer';
import { UnitType } from 'features/domain/unit';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';

interface ManufacturerCreateButtonProps {
    defaultUnitType?: UnitType;
}

export const ManufacturerCreateButton: React.FC<
    ManufacturerCreateButtonProps
> = ({ defaultUnitType }) => {
    const {
        modal: manufacturerCreateModal,
        show: showManufacturerCreateModal,
    } = useManufacturerCreationModal({
        defaultUnitType,
    });

    const { t } = useTranslation();
    const ns = 'unit.page.general.root.manufacturer';

    return (
        <>
            <Tooltip title={t(`${ns}.addButton`)}>
                <GuardedButton
                    roles={['ROLE_ADMIN']}
                    onClick={showManufacturerCreateModal}
                    icon={<PlusOutlined />}
                    size="small"
                    style={{
                        border: 'none',
                        backgroundColor: 'inherit',
                    }}
                />
            </Tooltip>
            {manufacturerCreateModal}
        </>
    );
};
