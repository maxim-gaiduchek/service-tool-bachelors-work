import React from 'react';

import { Divider, Space, Typography } from 'antd';
import { TextProps } from 'antd/es/typography/Text';
import { useTranslation } from 'react-i18next';

import { AttachmentLink } from 'features/domain/attachment';
import { TruckLink } from 'features/domain/truck';
import { UNIT_TYPES, UnitLinkInfo, UnitType } from 'features/domain/unit';

interface UnitsLinksColProps {
    units?: (UnitLinkInfo & { type: UnitType })[];
    type?: TextProps['type'];
}

export const UnitsLinksCol: React.FC<UnitsLinksColProps> = ({
    units = [],
    type,
}) => {
    const { t } = useTranslation('unit');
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
                        <Typography.Text type={type}>
                            {t(`unitType.${unitType}`)}
                        </Typography.Text>
                        <Divider style={{ margin: '4px 0' }} />
                        {unitsOfType.map((unit) =>
                            unitType === 'TRUCK' ? (
                                <TruckLink key={unit.id} truck={unit} />
                            ) : (
                                <AttachmentLink
                                    key={unit.id}
                                    attachment={unit}
                                />
                            ),
                        )}
                    </Space>
                );
            })}
        </Space>
    );
};
