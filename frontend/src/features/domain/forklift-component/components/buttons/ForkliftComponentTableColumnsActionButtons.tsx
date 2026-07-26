import React from 'react';

import { EditOutlined } from '@ant-design/icons';
import { Space } from 'antd';
import {
    ForkliftComponentDto,
    useForkliftComponentUpdateModal,
} from 'features/domain/forklift-component';

import { GuardedButton } from 'components/buttons';

import { ForkliftComponentDeleteButton } from './ForkliftComponentDeleteButton';

interface ForkliftComponentTableColumnsActionButtonsProps {
    forkliftComponent: ForkliftComponentDto;
}

export const ForkliftComponentTableColumnsActionButtons: React.FC<
    ForkliftComponentTableColumnsActionButtonsProps
> = ({ forkliftComponent }) => {
    const {
        modal: forkliftComponentUpdateModal,
        show: showForkliftComponentUpdateModal,
    } = useForkliftComponentUpdateModal({ forkliftComponent });

    return (
        <Space style={{ margin: 10 }}>
            <GuardedButton
                roles={[
                    'ROLE_ADMIN',
                    'ROLE_SERVICE_MANAGER',
                    'ROLE_SERVICE_COORDINATOR',
                ]}
                icon={<EditOutlined />}
                onClick={showForkliftComponentUpdateModal}
            />
            <ForkliftComponentDeleteButton
                forkliftComponent={forkliftComponent}
            />
            {forkliftComponentUpdateModal}
        </Space>
    );
};
