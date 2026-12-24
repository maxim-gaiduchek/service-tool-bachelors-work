import React, { useState } from 'react';

import { Flex } from 'antd';
import { useTranslation } from 'react-i18next';

import { CollapsableContainer } from 'components/containers';

import { ManufacturerSelect } from 'features/domain/manufacturer';
import { ModelCreateButton, ModelsTable } from 'features/domain/model';
import { UnitType } from 'features/domain/unit';

import styles from './ModelsContainer.module.scss';

interface ModelsContainerProps {
    unitType: UnitType;
}

export const ModelsContainer: React.FC<ModelsContainerProps> = ({
    unitType,
}) => {
    const [manufacturerId, setManufacturerId] = useState<number>();
    const { t } = useTranslation('unit', {
        keyPrefix: 'page.general.root.model',
    });

    return (
        <CollapsableContainer
            title={t('title')}
            extra={
                <ModelCreateButton
                    unitType={unitType}
                    defaultManufacturerId={manufacturerId}
                />
            }
        >
            <Flex vertical gap="middle">
                <ManufacturerSelect
                    className={styles.manufacturerFilter}
                    unitTypes={[unitType]}
                    value={manufacturerId}
                    onChange={(value) =>
                        setManufacturerId(
                            typeof value === 'number' ? value : undefined,
                        )
                    }
                    placeholder={t('manufacturerFilter')}
                    allowClear
                />
                <ModelsTable
                    unitType={unitType}
                    manufacturerIds={
                        manufacturerId ? [manufacturerId] : undefined
                    }
                />
            </Flex>
        </CollapsableContainer>
    );
};
