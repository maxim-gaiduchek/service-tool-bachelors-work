import React from 'react';

import { useUser } from 'features/auth';

import { ChatDto } from 'features/domain/chat';
import { CompanyLink } from 'features/domain/company';
import { ContactPersonLink } from 'features/domain/contact-person';
import {
    ServiceRequestBadge,
    ServiceRequestLink,
} from 'features/domain/service-request';

import styles from './ChatTitle.module.scss';

interface ServiceRequestChatTitleProps {
    chat: ChatDto;
    fullInfo?: boolean;
}

export const ServiceRequestChatTitle: React.FC<
    ServiceRequestChatTitleProps
> = ({ chat: { serviceRequest }, fullInfo = false }) => {
    const { user } = useUser();

    if (!serviceRequest) {
        return <ServiceRequestBadge strong ellipsis />;
    }

    const { id: requestId, createdByContactPerson: contactPerson } =
        serviceRequest;

    if (!fullInfo) {
        return <ServiceRequestBadge requestId={requestId} strong ellipsis />;
    }
    return (
        <span className={styles.fullInfo}>
            <ServiceRequestLink requestId={requestId} strong />
            {contactPerson && user?.id !== contactPerson.id && (
                <>
                    <span className={styles.separator}>|</span>
                    <ContactPersonLink contactPerson={contactPerson} />
                    <span className={styles.separator}>|</span>
                    <CompanyLink company={contactPerson.company} />
                </>
            )}
        </span>
    );
};
