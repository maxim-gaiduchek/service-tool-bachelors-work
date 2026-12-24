import React from 'react';

import { PlusOutlined } from '@ant-design/icons';
import { Tooltip } from 'antd';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';

import { useManufacturerCreationModal } from 'features/domain/manufacturer';
import { UnitType } from 'features/domain/unit';
import { REFERENCE_DATA_MANAGEMENT_ROLES } from 'features/domain/user';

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

    const { t } = useTranslation('unit', {
        keyPrefix: 'page.general.root.manufacturer',
    });

    return (
        <>
            <Tooltip title={t('addButton')}>
                <GuardedButton
                    roles={REFERENCE_DATA_MANAGEMENT_ROLES}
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
