import React, { ReactNode, useState } from 'react';

import { Popconfirm } from 'antd';
import { useUser } from 'features/auth';

import { GuardedButton, GuardedButtonProps, hasAccess } from './GuardedButton';

interface GuardedConfirmationButtonProps extends Omit<
    GuardedButtonProps,
    'title'
> {
    title: ReactNode;
    description?: ReactNode;
    onConfirm?: () => Promise<void>;
}

export const GuardedConfirmationButton: React.FC<
    GuardedConfirmationButtonProps
> = (props) => {
    const { title, description, onConfirm, ...guardedButtonProps } = props;
    const {
        roles,
        guardingStrategy = 'HIDE',
        ...buttonProps
    } = guardedButtonProps;

    const { user } = useUser();
    const access = hasAccess(user, roles);

    const [open, setOpen] = useState(false);
    const [confirmLoading, setConfirmLoading] = useState(false);

    if (!access && guardingStrategy === 'HIDE') {
        return null;
    }

    const showPopconfirm = () => {
        if (!access || confirmLoading) {
            return;
        }
        setOpen(true);
    };

    const handleOk = async () => {
        if (!access) {
            return;
        }

        if (!onConfirm) {
            setOpen(false);
            return;
        }

        try {
            setConfirmLoading(true);
            await onConfirm();
            setOpen(false);
        } finally {
            setConfirmLoading(false);
        }
    };

    const handleOpenChange = (nextOpen: boolean) => {
        if (!access || confirmLoading) {
            return;
        }
        setOpen(nextOpen);
    };

    return (
        <Popconfirm
            title={title}
            description={description}
            open={open}
            onConfirm={handleOk}
            onOpenChange={handleOpenChange}
            okButtonProps={{ loading: confirmLoading }}
            cancelButtonProps={{ disabled: confirmLoading }}
        >
            <GuardedButton
                {...buttonProps}
                roles={roles}
                guardingStrategy={guardingStrategy}
                onClick={showPopconfirm}
            />
        </Popconfirm>
    );
};
