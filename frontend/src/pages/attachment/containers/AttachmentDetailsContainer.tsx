import React from 'react';

import { GridContainer } from 'components/containers';

import {
    AttachmentContractInfoCard,
    AttachmentDetailsCard,
    AttachmentDto,
    AttachmentGeneralInfoCard,
    AttachmentLocationDetailsCard,
    AttachmentTruckInfoCard,
} from 'features/domain/attachment';
import { CustomFieldsCard } from 'features/domain/custom-field';

interface AttachmentDetailsContainerProps {
    attachment: AttachmentDto;
}

export const AttachmentDetailsContainer: React.FC<
    AttachmentDetailsContainerProps
> = ({ attachment }) => (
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
                                    <AttachmentGeneralInfoCard
                                        attachment={attachment}
                                    />
                                ),
                            },
                            {
                                key: 'truck-info',
                                children: (
                                    <AttachmentTruckInfoCard
                                        attachment={attachment}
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
                                    <AttachmentLocationDetailsCard
                                        attachment={attachment}
                                    />
                                ),
                            },
                            {
                                key: 'contract-info',
                                children: (
                                    <AttachmentContractInfoCard
                                        attachment={attachment}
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
                                    <AttachmentDetailsCard
                                        attachment={attachment}
                                    />
                                ),
                            },
                            {
                                key: 'custom-fields',
                                children: (
                                    <CustomFieldsCard
                                        entityType="UNIT"
                                        entityId={attachment.id}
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
