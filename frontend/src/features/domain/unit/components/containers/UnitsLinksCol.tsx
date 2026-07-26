import React from 'react';

import { Divider, Space, Typography } from 'antd';
import { ForkliftLink } from 'features/domain/forklift';
import { ForkliftComponentLink } from 'features/domain/forklift-component';
import { UNIT_TYPES, UnitDto } from 'features/domain/unit';
import { useTranslation } from 'react-i18next';

interface UnitsLinksColProps {
    units?: UnitDto[];
}

export const UnitsLinksCol: React.FC<UnitsLinksColProps> = ({ units = [] }) => {
    const { t } = useTranslation();
    return (
        <Space vertical>
            {UNIT_TYPES.map((unitType) => {
                const unitsOfType = units.filter(
                    (unit) => unit.type === unitType,
                );
                if (unitsOfType.length === 0) {
                    return null;
                }
                return (
                    <Space key={unitType} vertical size={0}>
                        <Typography.Text>
                            {t(`unitType.${unitType}`)}
                        </Typography.Text>
                        <Divider style={{ margin: '4px 0' }} />
                        {unitsOfType.map((unit) =>
                            unitType === 'FORKLIFT' ? (
                                <ForkliftLink key={unit.id} forklift={unit} />
                            ) : (
                                <ForkliftComponentLink
                                    key={unit.id}
                                    forkliftComponent={unit}
                                />
                            ),
                        )}
                    </Space>
                );
            })}
        </Space>
    );
};
