import React from 'react';

import { Col, Row } from 'antd';
import {
    ContactPersonCompanyInfoCard,
    ContactPersonDto,
} from 'features/domain/contact-person';
import {
    UserAvatarContainer,
    UserContactsInfoCard,
} from 'features/domain/user';

interface ContactPersonDetailsContainerProps {
    contactPerson: ContactPersonDto;
}

export const ContactPersonDetailsContainer: React.FC<
    ContactPersonDetailsContainerProps
> = ({ contactPerson }) => (
    <Row gutter={8}>
        <Col flex="20%">
            <UserAvatarContainer avatars={contactPerson.avatars} />
        </Col>
        <Col flex="39%">
            <UserContactsInfoCard user={contactPerson} />
        </Col>
        <Col flex="39%">
            <ContactPersonCompanyInfoCard contactPerson={contactPerson} />
        </Col>
    </Row>
);
