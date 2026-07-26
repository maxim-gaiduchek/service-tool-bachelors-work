import { ReactNode } from 'react';

import { ToolOutlined, TruckOutlined } from '@ant-design/icons';
import { Tabs, TabsProps } from 'antd';
import {
    EquipmentTypeCreateButton,
    EquipmentTypesTable,
} from 'features/domain/equipment-type';
import {
    ManufacturerCreateButton,
    ManufacturersTable,
} from 'features/domain/manufacturer';
import { UNIT_TYPES, UnitType } from 'features/domain/unit';
import { useTranslation } from 'react-i18next';
import { useSearchParams } from 'react-router-dom';

import { CollapsableContainer, StretchedFlex } from 'components/containers';
import { DocumentTitle } from 'components/meta';
import { PageHeader } from 'components/text';

const unitTypeToIcon: Record<UnitType, ReactNode> = {
    FORKLIFT: <TruckOutlined />,
    FORKLIFT_COMPONENT: <ToolOutlined />,
};

export const UnitGeneralDataPage = () => {
    const [searchParams, setSearchParams] = useSearchParams();
    const unitTypeParam = searchParams.get('unitType') as UnitType | null;
    const activeUnitType = unitTypeParam ?? UNIT_TYPES[0];

    const { t } = useTranslation();
    const ns = 'unit.page.general.root';

    const handleTabChange = (key: string) => {
        setSearchParams((prev) => {
            const params = new URLSearchParams(prev);
            params.set('unitType', key);
            return params;
        });
    };

    const items: TabsProps['items'] = UNIT_TYPES.map((unitType) => ({
        key: unitType,
        label: t(`unitType.${unitType}`),
        icon: unitTypeToIcon[unitType],
        children: (
            <StretchedFlex vertical byWidth gap="large">
                <CollapsableContainer
                    title={t(`${ns}.manufacturer.title`)}
                    extra={
                        <ManufacturerCreateButton defaultUnitType={unitType} />
                    }
                >
                    <ManufacturersTable unitType={unitType} />
                </CollapsableContainer>
                <CollapsableContainer
                    title={t(`${ns}.equipmentType.title`)}
                    extra={
                        <EquipmentTypeCreateButton defaultUnitType={unitType} />
                    }
                >
                    <EquipmentTypesTable unitType={unitType} />
                </CollapsableContainer>
            </StretchedFlex>
        ),
    }));

    return (
        <StretchedFlex vertical byWidth gap="large" style={{ padding: 24 }}>
            <DocumentTitle path={[t(`${ns}.title`)]} />
            <PageHeader title={t(`${ns}.title`)} path />
            <Tabs
                items={items}
                size="large"
                activeKey={activeUnitType}
                onChange={handleTabChange}
            />
        </StretchedFlex>
    );
};
