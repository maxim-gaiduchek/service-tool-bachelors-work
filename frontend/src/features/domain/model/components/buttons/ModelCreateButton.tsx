import React from 'react';

import { PlusOutlined } from '@ant-design/icons';
import { Tooltip } from 'antd';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';

import { useModelCreationModal } from 'features/domain/model';
import { UnitType } from 'features/domain/unit';
import { REFERENCE_DATA_MANAGEMENT_ROLES } from 'features/domain/user';

interface ModelCreateButtonProps {
    unitType?: UnitType;
    defaultManufacturerId?: number;
}

export const ModelCreateButton: React.FC<ModelCreateButtonProps> = ({
    unitType,
    defaultManufacturerId,
}) => {
    const { modal, show } = useModelCreationModal({
        unitType,
        defaultManufacturerId,
    });

    const { t } = useTranslation('unit', {
        keyPrefix: 'page.general.root.model',
    });

    return (
        <>
            <Tooltip title={t('addButton')}>
                <GuardedButton
                    roles={REFERENCE_DATA_MANAGEMENT_ROLES}
                    onClick={show}
                    icon={<PlusOutlined />}
                    size="small"
                    style={{
                        border: 'none',
                        backgroundColor: 'inherit',
                    }}
                />
            </Tooltip>
            {modal}
        </>
    );
};
