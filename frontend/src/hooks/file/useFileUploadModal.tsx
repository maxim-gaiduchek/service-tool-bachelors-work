import React, { useState } from 'react';

import { UploadFile } from 'antd';

import { CustomFileUploadDragger, CustomUploadProps } from 'components/inputs';
import { ModalProps, useModal } from 'components/modal';

interface UseFileUploadHookProps {
    onFileUpload: (files: UploadFile[]) => Promise<void>;
    customUploadProps?: Omit<CustomUploadProps, 'onFileCustomChange'>;
    modalProps?: Omit<ModalProps, 'children' | 'destroyOnHidden'>;
}

export const useFileUploadModal = ({
    onFileUpload,
    customUploadProps,
    modalProps,
}: UseFileUploadHookProps) => {
    const [files, setFiles] = useState<UploadFile[]>([]);

    return useModal({
        ...modalProps,
        onOk: () => onFileUpload(files),
        afterClose: () => {
            setFiles([]);
            modalProps?.afterClose?.();
        },
        destroyOnHidden: true,
        children: (
            <CustomFileUploadDragger
                onFileCustomChange={({ fileList }) => setFiles(fileList)}
                {...customUploadProps}
            />
        ),
        okButtonProps: {
            ...modalProps?.okButtonProps,
            disabled: files.length === 0 || modalProps?.okButtonProps?.disabled,
        },
    });
};
