import React from 'react';

import { GridContainer } from 'components/containers';

import { CustomFieldsCard } from 'features/domain/custom-field';
import {
    TruckContractInfoCard,
    TruckDetailsCard,
    TruckDto,
    TruckGeneralInfoCard,
    TruckLocationDetailsCard,
} from 'features/domain/truck';

interface TruckDetailsContainerProps {
    truck: TruckDto;
}

export const TruckDetailsContainer: React.FC<TruckDetailsContainerProps> = ({
    truck,
}) => (
    <GridContainer
        rows={[
            {
                key: 'main',
                cols: [
                    {
                        key: 'info',
                        items: [
                            {
                                key: 'general-info',
                                children: (
                                    <TruckGeneralInfoCard truck={truck} />
                                ),
                            },
                        ],
                    },
                    {
                        key: 'location-info',
                        items: [
                            {
                                key: 'location-detail-info',
                                children: (
                                    <TruckLocationDetailsCard truck={truck} />
                                ),
                            },
                            {
                                key: 'contract-info',
                                children: (
                                    <TruckContractInfoCard truck={truck} />
                                ),
                            },
                        ],
                    },
                    {
                        key: 'technical-info',
                        items: [
                            {
                                key: 'technical-detail-info',
                                children: <TruckDetailsCard truck={truck} />,
                            },
                            {
                                key: 'custom-fields',
                                children: (
                                    <CustomFieldsCard
                                        entityType="UNIT"
                                        entityId={truck.id}
                                    />
                                ),
                            },
                        ],
                    },
                ],
            },
        ]}
    />
);
