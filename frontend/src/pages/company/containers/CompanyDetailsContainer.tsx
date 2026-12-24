import React from 'react';

import { GridContainer } from 'components/containers';

import { CompanyDto, CompanyGeneralInfoCard } from 'features/domain/company';
import {
    CustomFieldsCard,
    useVisibleCustomFields,
} from 'features/domain/custom-field';

interface CompanyDetailsContainerProps {
    company: CompanyDto;
}

export const CompanyDetailsContainer: React.FC<
    CompanyDetailsContainerProps
> = ({ company }) => {
    const { visible: customFieldsVisible } = useVisibleCustomFields({
        entityType: 'COMPANY',
        entityId: company.id,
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
                                  entityType="COMPANY"
                                  entityId={company.id}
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
                                        <CompanyGeneralInfoCard
                                            company={company}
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
