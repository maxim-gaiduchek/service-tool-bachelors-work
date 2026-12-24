import React, { PropsWithChildren, useCallback, useState } from 'react';

import { Modal, ModalProps } from 'antd';

import { ignoreRequestError } from 'features/errors';

export interface UseModalProps extends PropsWithChildren<
    Omit<ModalProps, 'onOk'>
> {
    autoClose?: boolean;
    onOk?: (e: React.MouseEvent<HTMLButtonElement>) => Promise<void> | void;
}

export interface UseModalHook {
    open: boolean;
    show: () => void;
    hide: () => void;
    toggle: () => void;
    setOpen: React.Dispatch<React.SetStateAction<boolean>>;
    onOk:
        | ((e: React.MouseEvent<HTMLButtonElement>) => Promise<void> | void)
        | undefined;
    modal: React.ReactNode;
}

export const useModal = ({
    autoClose = true,
    onOk,
    confirmLoading,
    children,
    onCancel,
    ...modalProps
}: UseModalProps = {}): UseModalHook => {
    const [open, setOpen] = useState(false);
    const [loading, setLoading] = useState(false);

    const show = useCallback(() => {
        setOpen(true);
    }, []);

    const hide = useCallback(() => {
        setOpen(false);
    }, []);

    const toggle = useCallback(() => {
        setOpen((prev) => !prev);
    }, []);

    const handleOk: ModalProps['onOk'] = async (e) => {
        setLoading(true);
        try {
            await onOk?.(e);
            if (autoClose) {
                hide();
            }
        } catch (error) {
            ignoreRequestError(error);
        } finally {
            setLoading(false);
        }
    };

    const modal = (
        <Modal
            {...modalProps}
            open={open}
            confirmLoading={confirmLoading || loading}
            onOk={handleOk}
            onCancel={(e) => {
                hide();
                onCancel?.(e);
            }}
        >
            {children}
        </Modal>
    );

    return {
        open,
        show,
        hide,
        toggle,
        setOpen,
        onOk: handleOk,
        modal,
    };
};

export { type UseModalProps as ModalProps };
