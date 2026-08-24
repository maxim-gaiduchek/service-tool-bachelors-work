import React from 'react';

import { Typography } from 'antd';
import { IdDto } from 'features/common';
import {
    ContractDto,
    useContractUpdateUnitsMutation,
} from 'features/domain/contract';
import {
    ForkliftDto,
    ForkliftTableSelectButton,
} from 'features/domain/forklift';
import { useTranslation } from 'react-i18next';

import { useApp } from 'components/antd';
import { StretchedFlex } from 'components/containers';

interface ContractTrucksTableHeaderProps {
    contract: ContractDto;
}

export const ContractTrucksTableHeader: React.FC<
    ContractTrucksTableHeaderProps
> = ({ contract: { id, units } }) => {
    const { notification } = useApp();
    const { t } = useTranslation('contract', {
        keyPrefix: 'page.detail.truck.table.header',
    });

    const { mutateAsync: updateContractUnits } =
        useContractUpdateUnitsMutation();

    const { trucks, otherUnits } = units?.reduce(
        (acc, { id: unitId, type: unitType }) => {
            if (unitType === 'FORKLIFT') {
                acc.trucks.push({ id: unitId });
            } else {
                acc.otherUnits.push({ id: unitId });
            }
            return acc;
        },
        {
            trucks: [] as IdDto[],
            otherUnits: [] as IdDto[],
        },
    ) ?? {
        trucks: [],
        otherUnits: [],
    };

    const handleOnEntitiesSelect = async (newTrucks: ForkliftDto[]) => {
        try {
            const resultDto = await updateContractUnits({
                id,
                entity: {
                    units: [
                        ...newTrucks.map(({ id: truckId }) => ({
                            id: truckId,
                        })),
                        ...otherUnits,
                    ],
                },
            });
            notification.success({
                description: t('add.success', { id: resultDto.id }),
            });
        } catch (e) {
            notification.error({
                description: t('add.error'),
            });
            throw e;
        }
    };

    return (
        <StretchedFlex byWidth justify="space-between" align="center">
            <Typography.Title level={3}>{t('title')}</Typography.Title>
            <ForkliftTableSelectButton
                value={trucks}
                onEntitiesSelect={handleOnEntitiesSelect}
                type="primary"
            >
                {t('add.button')}
            </ForkliftTableSelectButton>
        </StretchedFlex>
    );
};
