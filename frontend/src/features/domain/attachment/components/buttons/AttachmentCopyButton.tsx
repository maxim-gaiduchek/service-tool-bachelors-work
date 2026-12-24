import React, { PropsWithChildren } from 'react';

import { CopyOutlined } from '@ant-design/icons';

import { GuardedButton } from 'components/buttons';

import {
    AttachmentDto,
    useAttachmentCreationModal,
} from 'features/domain/attachment';
import { UNIT_MANAGEMENT_ROLES } from 'features/domain/user';

interface AttachmentCopyButtonProps {
    attachment: AttachmentDto;
}

export const AttachmentCopyButton: React.FC<
    AttachmentCopyButtonProps & PropsWithChildren
> = ({ attachment, children }) => {
    const { modal, show } = useAttachmentCreationModal({
        copyFrom: attachment,
    });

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
