import React from 'react';

import { EditOutlined } from '@ant-design/icons';
import { Space } from 'antd';
import {
    ContactPersonDto,
    useContactPersonUpdateModal,
} from 'features/domain/contact-person';

import { GuardedButton } from 'components/buttons';

interface ContactPersonTableColumnsActionButtonsProps {
    contactPerson: ContactPersonDto;
}

export const ContactPersonTableColumnsActionButtons: React.FC<
    ContactPersonTableColumnsActionButtonsProps
> = ({ contactPerson }) => {
    const {
        modal: contactPersonUpdateModal,
        show: showContactPersonUpdateModal,
    } = useContactPersonUpdateModal({ contactPerson });

    return (
        <Space style={{ margin: 10 }}>
            <GuardedButton
                roles={['ROLE_ADMIN', 'ROLE_SERVICE_MANAGER']}
                icon={<EditOutlined />}
                onClick={showContactPersonUpdateModal}
            />
            {contactPersonUpdateModal}
        </Space>
    );
};
