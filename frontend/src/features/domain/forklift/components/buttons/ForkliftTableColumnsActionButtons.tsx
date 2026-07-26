import React from 'react';

import { EditOutlined } from '@ant-design/icons';
import { Space } from 'antd';
import { ForkliftDto, useForkliftUpdateModal } from 'features/domain/forklift';

import { GuardedButton } from 'components/buttons';

import { ForkliftDeleteButton } from './ForkliftDeleteButton';

interface ForkliftTableColumnsActionButtonsProps {
    forklift: ForkliftDto;
}

export const ForkliftTableColumnsActionButtons: React.FC<
    ForkliftTableColumnsActionButtonsProps
> = ({ forklift }) => {
    const { modal: forkliftUpdateModal, show: showForkliftUpdateModal } =
        useForkliftUpdateModal({ forklift });

    return (
        <Space style={{ margin: 10 }}>
            <GuardedButton
                roles={[
                    'ROLE_ADMIN',
                    'ROLE_SERVICE_MANAGER',
                    'ROLE_SERVICE_COORDINATOR',
                ]}
                icon={<EditOutlined />}
                onClick={showForkliftUpdateModal}
            />
            <ForkliftDeleteButton forklift={forklift} />
            {forkliftUpdateModal}
        </Space>
    );
};
