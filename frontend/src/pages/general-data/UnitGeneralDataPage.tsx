import { ReactNode } from 'react';

import { ToolOutlined, TruckOutlined } from '@ant-design/icons';
import { Tabs, TabsProps } from 'antd';
import { useTranslation } from 'react-i18next';
import { useSearchParams } from 'react-router-dom';

import { CollapsableContainer, StretchedFlex } from 'components/containers';
import { DocumentTitle } from 'components/meta';
import { PageHeader } from 'components/text';

import {
    EquipmentTypeCreateButton,
    EquipmentTypesTable,
} from 'features/domain/equipment-type';
import {
    ManufacturerCreateButton,
    ManufacturersTable,
} from 'features/domain/manufacturer';
import { ModelsContainer } from 'features/domain/model';
import { UNIT_TYPES, UnitType } from 'features/domain/unit';

const unitTypeToIcon: Record<UnitType, ReactNode> = {
    TRUCK: <TruckOutlined />,
    ATTACHMENT: <ToolOutlined />,
};

export const UnitGeneralDataPage = () => {
    const [searchParams, setSearchParams] = useSearchParams();
    const unitTypeParam = searchParams.get('unitType') as UnitType | null;
    const activeUnitType = unitTypeParam ?? UNIT_TYPES[0];

    const { t } = useTranslation('unit');
    const ns = 'page.general.root';

    const handleTabChange = (key: string) => {
        setSearchParams(
            (prev) => {
                const params = new URLSearchParams(prev);
                params.set('unitType', key);
                return params;
            },
            { replace: true },
        );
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
                <ModelsContainer unitType={unitType} />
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
        <>
            <DocumentTitle path={[t(`${ns}.title`)]} />
            <PageHeader title={t(`${ns}.title`)} path />
            <Tabs
                items={items}
                size="large"
                activeKey={activeUnitType}
                onChange={handleTabChange}
            />
        </>
    );
};
