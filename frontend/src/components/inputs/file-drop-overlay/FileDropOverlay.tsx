import React, { PropsWithChildren, useEffect, useRef, useState } from 'react';

import type { UploadFile, UploadProps } from 'antd';
import { Upload } from 'antd';

import styles from './FileDropOverlay.module.scss';

export interface FileDropConfig extends Omit<UploadProps, 'onDrop'> {
    key: string;
    label: React.ReactNode;
    description?: React.ReactNode;
    icon?: React.ReactNode;
    onDrop: (files: UploadFile[]) => void;
}

interface FileDropOverlayProps extends PropsWithChildren {
    configs: FileDropConfig[];
    disabled?: boolean;
}

export const FileDropOverlay: React.FC<FileDropOverlayProps> = ({
    children,
    configs,
    disabled = false,
}) => {
    const [isDragging, setIsDragging] = useState(false);
    const dragCounterRef = useRef(0);

    useEffect(() => {
        if (disabled) {
            return undefined;
        }

        const handleDragEnter = (event: DragEvent) => {
            if (!event.dataTransfer?.types.includes('Files')) {
                return;
            }

            event.preventDefault();

            dragCounterRef.current += 1;
            setIsDragging(true);
        };

        const handleDragLeave = (event: DragEvent) => {
            if (!event.dataTransfer?.types.includes('Files')) {
                return;
            }

            event.preventDefault();

            dragCounterRef.current -= 1;

            if (dragCounterRef.current <= 0) {
                dragCounterRef.current = 0;
                setIsDragging(false);
            }
        };

        const handleDragOver = (event: DragEvent) => {
            if (!event.dataTransfer?.types.includes('Files')) {
                return;
            }

            event.preventDefault();
        };

        const handleDrop = () => {
            dragCounterRef.current = 0;
            setIsDragging(false);
        };

        document.addEventListener('dragenter', handleDragEnter);
        document.addEventListener('dragleave', handleDragLeave);
        document.addEventListener('dragover', handleDragOver);
        document.addEventListener('drop', handleDrop);

        return () => {
            document.removeEventListener('dragenter', handleDragEnter);
            document.removeEventListener('dragleave', handleDragLeave);
            document.removeEventListener('dragover', handleDragOver);
            document.removeEventListener('drop', handleDrop);
        };
    }, [disabled]);

    const handleChange =
        (onDrop: FileDropConfig['onDrop']): UploadProps['onChange'] =>
        ({ fileList }) => {
            if (fileList.length === 0) {
                return;
            }
            onDrop(fileList);
        };

    return (
        <div className={styles.container}>
            {children}

            {isDragging && (
                <div className={styles.backdrop}>
                    <div className={styles.zones}>
                        {configs.map(
                            ({
                                key,
                                label,
                                description,
                                icon,
                                onDrop,
                                ...uploadProps
                            }) => (
                                <Upload.Dragger
                                    {...uploadProps}
                                    key={key}
                                    className={styles.zone}
                                    showUploadList={false}
                                    beforeUpload={() => false}
                                    onChange={handleChange(onDrop)}
                                >
                                    <div className={styles.icon}>{icon}</div>

                                    <div className={styles.label}>{label}</div>

                                    {description && (
                                        <div className={styles.description}>
                                            {description}
                                        </div>
                                    )}
                                </Upload.Dragger>
                            ),
                        )}
                    </div>
                </div>
            )}
        </div>
    );
};
