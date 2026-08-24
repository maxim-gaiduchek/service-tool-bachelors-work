import React from 'react';

import { Space } from 'antd';
import { useUser } from 'features/auth';
import { ChatDto } from 'features/domain/chat';
import { CompanyLink } from 'features/domain/company';
import { ContactPersonLink } from 'features/domain/contact-person';
import {
    ServiceRequestBadge,
    ServiceRequestLink,
} from 'features/domain/service-request';

import { Separator } from 'components/text';

interface ServiceRequestChatTitleProps {
    chat: ChatDto;
    fullInfo?: boolean;
}

export const ServiceRequestChatTitle: React.FC<
    ServiceRequestChatTitleProps
> = ({ chat: { serviceRequest }, fullInfo = false }) => {
    const { user } = useUser();

    if (!serviceRequest) {
        return <ServiceRequestBadge strong />;
    }

    const { id: requestId, createdByContactPerson: contactPerson } =
        serviceRequest;

    if (!fullInfo) {
        return <ServiceRequestBadge requestId={requestId} strong />;
    }
    if (!contactPerson || user?.id === contactPerson.id) {
        return <ServiceRequestLink requestId={requestId} />;
    }
    return (
        <Space align="center">
            <ServiceRequestLink requestId={requestId} target="_blank" />
            <Separator />
            <ContactPersonLink contactPerson={contactPerson} target="_blank" />
            <Separator />
            <CompanyLink company={contactPerson.company} target="_blank" />
        </Space>
    );
};
