import React from 'react';

import {
    ForkliftContractInfoCard,
    ForkliftDetailsCard,
    ForkliftDto,
    ForkliftGeneralInfoCard,
    ForkliftLocationDetailsCard,
} from 'features/domain/forklift';

import { GridContainer } from 'components/containers';

interface ForkliftDetailsContainerProps {
    forklift: ForkliftDto;
}

export const ForkliftDetailsContainer: React.FC<
    ForkliftDetailsContainerProps
> = ({ forklift }) => (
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
                                    <ForkliftGeneralInfoCard
                                        forklift={forklift}
                                    />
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
                                    <ForkliftLocationDetailsCard
                                        forklift={forklift}
                                    />
                                ),
                            },
                            {
                                key: 'contract-info',
                                children: (
                                    <ForkliftContractInfoCard
                                        forklift={forklift}
                                    />
                                ),
                            },
                        ],
                    },
                    {
                        key: 'technical-info',
                        items: [
                            {
                                key: 'technical-detail-info',
                                children: (
                                    <ForkliftDetailsCard forklift={forklift} />
                                ),
                            },
                        ],
                    },
                ],
            },
        ]}
    />
);
