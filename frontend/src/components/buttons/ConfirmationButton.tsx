import React, { PropsWithChildren, ReactNode, useState } from 'react';

import { Popconfirm } from 'antd';

import { GuardedButton, GuardedButtonProps } from './GuardedButton';

interface ConfirmationButtonProps {
    title: ReactNode;
    description?: ReactNode;
    onConfirm?: () => Promise<void>;
}

export const ConfirmationButton: React.FC<
    ConfirmationButtonProps &
        Omit<GuardedButtonProps, 'title'> &
        PropsWithChildren
> = ({ children, title, description, onConfirm, ...buttonProps }) => {
    const [open, setOpen] = useState(false);
    const [confirmLoading, setConfirmLoading] = useState(false);

    const showPopconfirm = () => {
        setOpen(true);
    };
    const handleOk = () => {
        if (!onConfirm) {
            setOpen(false);
            return;
        }
        setConfirmLoading(true);
        onConfirm().finally(() => {
            setOpen(false);
            setConfirmLoading(false);
        });
    };

    return (
        <Popconfirm
            title={title}
            description={description}
            open={open}
            onConfirm={handleOk}
            okButtonProps={{ loading: confirmLoading }}
            onOpenChange={(o) => !confirmLoading && setOpen(o)}
        >
            <GuardedButton {...buttonProps} onClick={showPopconfirm}>
                {children}
            </GuardedButton>
        </Popconfirm>
    );
};
