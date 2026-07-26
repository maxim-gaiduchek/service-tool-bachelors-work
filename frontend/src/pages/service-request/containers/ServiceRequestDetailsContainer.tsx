import React from 'react';

import {
    ServiceRequestChatInfoCard,
    ServiceRequestContactInfoCard,
    ServiceRequestDto,
    ServiceRequestIssueInfoCard,
    ServiceRequestPreferredDateTimeCard,
    ServiceRequestStatusInfoCard,
} from 'features/domain/service-request';

import { GridContainer } from 'components/containers';

interface ServiceRequestDetailsContainerProps {
    serviceRequest: ServiceRequestDto;
}

export const ServiceRequestDetailsContainer: React.FC<
    ServiceRequestDetailsContainerProps
> = ({ serviceRequest }) => (
    <GridContainer
        rows={[
            {
                key: 'main',
                cols: [
                    {
                        key: 'contact-date-info',
                        items: [
                            {
                                key: 'contact-info',
                                children: (
                                    <ServiceRequestContactInfoCard
                                        serviceRequest={serviceRequest}
                                    />
                                ),
                            },
                            {
                                key: 'preferred-date-time-info',
                                children: (
                                    <ServiceRequestPreferredDateTimeCard
                                        serviceRequest={serviceRequest}
                                    />
                                ),
                            },
                        ],
                    },
                    {
                        key: 'issue-info',
                        items: [
                            {
                                key: 'issue-description-info',
                                children: (
                                    <ServiceRequestIssueInfoCard
                                        serviceRequest={serviceRequest}
                                    />
                                ),
                            },
                            {
                                key: 'chat-info',
                                children: (
                                    <ServiceRequestChatInfoCard
                                        serviceRequest={serviceRequest}
                                    />
                                ),
                            },
                        ],
                    },
                    {
                        key: 'result-info',
                        items: [
                            {
                                key: 'issue-description-info',
                                children: (
                                    <ServiceRequestStatusInfoCard
                                        serviceRequest={serviceRequest}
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
