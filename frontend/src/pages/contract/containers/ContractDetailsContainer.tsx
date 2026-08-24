import React from 'react';

import { ContractDto, ContractGeneralInfoCard } from 'features/domain/contract';

import { GridContainer } from 'components/containers';

interface ContractDetailsContainerProps {
    contract: ContractDto;
}

export const ContractDetailsContainer: React.FC<
    ContractDetailsContainerProps
> = ({ contract }) => (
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
                                    <ContractGeneralInfoCard
                                        contract={contract}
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
