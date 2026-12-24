import React from 'react';

import { TruckOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { useApp } from 'components/antd';
import { hasAccess } from 'components/buttons';
import { SectionHeader } from 'components/text';

import { useUser } from 'features/auth';
import { IdDto } from 'features/common';

import {
    ContractDto,
    isContractEnded,
    useContractUpdateUnitsMutation,
} from 'features/domain/contract';
import { TruckDto, TruckTableSelectButton } from 'features/domain/truck';
import { COMPANY_MANAGEMENT_ROLES } from 'features/domain/user';

interface ContractTrucksTableHeaderProps {
    contract: ContractDto;
}

export const ContractTrucksTableHeader: React.FC<
    ContractTrucksTableHeaderProps
> = ({ contract }) => {
    const { id, units } = contract;
    const { notification } = useApp();
    const { user } = useUser();
    const canUpdateUnits =
        hasAccess(user, COMPANY_MANAGEMENT_ROLES) && !isContractEnded(contract);
    const { t } = useTranslation('contract', {
        keyPrefix: 'page.detail.truck.table.header',
    });

    const { mutateAsync: updateContractUnits } = useContractUpdateUnitsMutation(
        { errorTitle: () => t('add.error') },
    );

    const { trucks, otherUnits } = units?.reduce(
        (acc, { id: unitId, type: unitType }) => {
            if (unitType === 'TRUCK') {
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

    const handleOnEntitiesSelect = async (newTrucks: TruckDto[]) => {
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
            description: t('add.success', {
                contractNumber: resultDto.contractNumber,
            }),
        });
    };

    return (
        <SectionHeader
            title={t('title')}
            icon={<TruckOutlined />}
            extra={
                canUpdateUnits && (
                    <TruckTableSelectButton
                        value={trucks}
                        onEntitiesSelect={handleOnEntitiesSelect}
                        type="primary"
                    >
                        {t('add.button')}
                    </TruckTableSelectButton>
                )
            }
        />
    );
};
