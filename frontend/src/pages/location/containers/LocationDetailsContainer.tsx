import React from 'react';

import { GridContainer } from 'components/containers';

import {
    CustomFieldsCard,
    useVisibleCustomFields,
} from 'features/domain/custom-field';
import { LocationDto, LocationGeneralInfoCard } from 'features/domain/location';

interface LocationDetailsContainerProps {
    location: LocationDto;
}

export const LocationDetailsContainer: React.FC<
    LocationDetailsContainerProps
> = ({ location }) => {
    const { visible: customFieldsVisible } = useVisibleCustomFields({
        entityType: 'LOCATION',
        entityId: location.id,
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
                                  entityType="LOCATION"
                                  entityId={location.id}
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
                                        <LocationGeneralInfoCard
                                            location={location}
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
