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

    const handleOk = async () => {
        if (!files) {
            throw new Error('No files selected');
        }
        return onFileUpload(files);
    };

    return useModal({
        onOk: () => handleOk(),
        destroyOnHidden: true,
        children: (
            <CustomFileUploadDragger
                onFileCustomChange={({ fileList }) => setFiles(fileList)}
                {...customUploadProps}
            />
        ),
        ...modalProps,
        okButtonProps: {
            ...modalProps?.okButtonProps,
            disabled:
                !files ||
                files.length === 0 ||
                modalProps?.okButtonProps?.disabled,
        },
    });
};
