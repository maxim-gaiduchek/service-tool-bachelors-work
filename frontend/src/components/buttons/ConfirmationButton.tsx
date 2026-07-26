import React, { PropsWithChildren, ReactNode, useState } from 'react';

import { Button, ButtonProps, Popconfirm } from 'antd';

interface ConfirmationButtonProps {
    title: ReactNode;
    description?: ReactNode;
    onConfirm?: () => Promise<void>;
}

export const ConfirmationButton: React.FC<
    ConfirmationButtonProps & ButtonProps & PropsWithChildren
> = (props) => {
    const [open, setOpen] = useState(false);
    const [confirmLoading, setConfirmLoading] = useState(false);
    const { children, title, description, onConfirm, ...buttonProps } = props;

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
            <Button {...buttonProps} onClick={showPopconfirm}>
                {children}
            </Button>
        </Popconfirm>
    );
};
