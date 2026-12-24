import React, { PropsWithChildren } from 'react';

import { CopyOutlined } from '@ant-design/icons';

import { GuardedButton } from 'components/buttons';

import { TruckDto, useTruckCreationModal } from 'features/domain/truck';
import { UNIT_MANAGEMENT_ROLES } from 'features/domain/user';

interface TruckCopyButtonProps {
    truck: TruckDto;
}

export const TruckCopyButton: React.FC<
    TruckCopyButtonProps & PropsWithChildren
> = ({ truck, children }) => {
    const { modal, show } = useTruckCreationModal({ copyFrom: truck });

    return (
        <>
            <GuardedButton
                roles={UNIT_MANAGEMENT_ROLES}
                icon={<CopyOutlined />}
                hint="copy"
                onClick={show}
            >
                {children}
            </GuardedButton>
            {modal}
        </>
    );
};
