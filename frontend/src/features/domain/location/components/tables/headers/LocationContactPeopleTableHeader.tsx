import React from 'react';

import { PlusOutlined } from '@ant-design/icons';
import { Button, Space, Typography } from 'antd';
import { useContactPersonCreationModal } from 'features/domain/contact-person';
import { LocationDto } from 'features/domain/location';
import { useTranslation } from 'react-i18next';

import { StretchedFlex } from 'components/containers';

interface LocationContactPeopleTableHeaderProps {
    location: LocationDto;
}

export const LocationContactPeopleTableHeader: React.FC<
    LocationContactPeopleTableHeaderProps
> = ({ location }) => {
    const { t } = useTranslation();
    const ns = 'location.page.detail.contactPerson.table.header';

    const {
        modal: contactPersonCreationModal,
        show: showContactPersonCreationModal,
    } = useContactPersonCreationModal({ defaultLocations: [location] });

    return (
        <StretchedFlex byWidth justify="space-between">
            <Typography.Title level={3}>{t(`${ns}.title`)}</Typography.Title>
            <Space size="middle">
                <Button
                    type="primary"
                    icon={<PlusOutlined />}
                    onClick={showContactPersonCreationModal}
                >
                    {t(`${ns}.addButton`)}
                </Button>
            </Space>
            {contactPersonCreationModal}
        </StretchedFlex>
    );
};
