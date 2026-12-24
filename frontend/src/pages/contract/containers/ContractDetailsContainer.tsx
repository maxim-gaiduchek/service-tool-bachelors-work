import React from 'react';

import { GridContainer } from 'components/containers';

import { ContractDto, ContractGeneralInfoCard } from 'features/domain/contract';
import {
    CustomFieldsCard,
    useVisibleCustomFields,
} from 'features/domain/custom-field';

interface ContractDetailsContainerProps {
    contract: ContractDto;
}

export const ContractDetailsContainer: React.FC<
    ContractDetailsContainerProps
> = ({ contract }) => {
    const { visible: customFieldsVisible } = useVisibleCustomFields({
        entityType: 'CONTRACT',
        entityId: contract.id,
    });

    const customFieldsCols = customFieldsVisible
        ? [
              {
                  key: 'custom-fields',
                  items: [
                      {
                          key: 'custom-fields',
                          children: (
                              <CustomFieldsCard
                                  entityType="CONTRACT"
                                  entityId={contract.id}
                              />
                          ),
                      },
                  ],
              },
          ]
        : [];

    return (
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
                        ...customFieldsCols,
                    ],
                },
            ]}
        />
    );
};
