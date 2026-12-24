import React from 'react';

import { GridContainer } from 'components/containers';

import {
    CustomFieldsCard,
    useVisibleCustomFields,
} from 'features/domain/custom-field';
import {
    RegionDto,
    RegionGeneralInfoCard,
    RegionServiceCoordinatorsList,
    RegionServiceManagersList,
} from 'features/domain/region';

interface RegionDetailsContainerProps {
    region: RegionDto;
}

export const RegionDetailsContainer: React.FC<RegionDetailsContainerProps> = ({
    region,
}) => {
    const { visible: customFieldsVisible } = useVisibleCustomFields({
        entityType: 'REGION',
        entityId: region.id,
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
                                  entityType="REGION"
                                  entityId={region.id}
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
                                        <RegionGeneralInfoCard
                                            region={region}
                                        />
                                    ),
                                },
                            ],
                        },
                        ...customFieldsCols,
                    ],
                },
                {
                    key: 'workers',
                    minCols: 1,
                    maxCols: 2,
                    cols: [
                        {
                            key: 'service-coordinators',
                            items: [
                                {
                                    key: 'service-coordinators',
                                    children: (
                                        <RegionServiceCoordinatorsList
                                            region={region}
                                        />
                                    ),
                                },
                            ],
                        },
                        {
                            key: 'service-managers',
                            items: [
                                {
                                    key: 'service-managers',
                                    children: (
                                        <RegionServiceManagersList
                                            region={region}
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
};
