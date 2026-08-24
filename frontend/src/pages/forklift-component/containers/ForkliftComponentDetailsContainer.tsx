import React from 'react';

import {
    ForkliftComponentContractInfoCard,
    ForkliftComponentDetailsCard,
    ForkliftComponentDto,
    ForkliftComponentForkliftInfoCard,
    ForkliftComponentGeneralInfoCard,
    ForkliftComponentLocationDetailsCard,
} from 'features/domain/forklift-component';

import { GridContainer } from 'components/containers';

interface ForkliftComponentDetailsContainerProps {
    forkliftComponent: ForkliftComponentDto;
}

export const ForkliftComponentDetailsContainer: React.FC<
    ForkliftComponentDetailsContainerProps
> = ({ forkliftComponent }) => (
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
                                    <ForkliftComponentGeneralInfoCard
                                        forkliftComponent={forkliftComponent}
                                    />
                                ),
                            },
                            {
                                key: 'forklift-info',
                                children: (
                                    <ForkliftComponentForkliftInfoCard
                                        forkliftComponent={forkliftComponent}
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
                                    <ForkliftComponentLocationDetailsCard
                                        forkliftComponent={forkliftComponent}
                                    />
                                ),
                            },
                            {
                                key: 'contract-info',
                                children: (
                                    <ForkliftComponentContractInfoCard
                                        forkliftComponent={forkliftComponent}
                                    />
                                ),
                            },
                        ],
                    },
                    {
                        key: 'technical-info',
                        items: [
                            {
                                key: 'location-detail-info',
                                children: (
                                    <ForkliftComponentDetailsCard
                                        forkliftComponent={forkliftComponent}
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
