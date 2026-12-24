import React, { PropsWithChildren, useEffect, useRef, useState } from 'react';

import { joinClassNames } from 'utils/class-names';

import { matchesAccept } from 'features/files';

import styles from './FileDropOverlay.module.scss';

export interface FileDropConfig {
    key: string;
    label: React.ReactNode;
    description?: React.ReactNode;
    icon?: React.ReactNode;
    accept?: string;
    disabled?: boolean;
    onDrop: (files: File[]) => void;
}

interface FileDropOverlayProps extends PropsWithChildren {
    configs: FileDropConfig[];
    disabled?: boolean;
}

const hasFiles = (event: DragEvent | React.DragEvent) =>
    !!event.dataTransfer?.types.includes('Files');

export const FileDropOverlay: React.FC<FileDropOverlayProps> = ({
    children,
    configs,
    disabled = false,
}) => {
    const [isDragging, setIsDragging] = useState(false);
    const [activeZone, setActiveZone] = useState<string>();
    const dragCounterRef = useRef(0);

    useEffect(() => {
        if (disabled) {
            return undefined;
        }

        const reset = () => {
            dragCounterRef.current = 0;
            setIsDragging(false);
            setActiveZone(undefined);
        };

        const handleDragEnter = (event: DragEvent) => {
            if (!hasFiles(event)) {
                return;
            }
            event.preventDefault();
            dragCounterRef.current += 1;
            setIsDragging(true);
        };

        const handleDragLeave = (event: DragEvent) => {
            if (!hasFiles(event)) {
                return;
            }
            dragCounterRef.current -= 1;
            if (dragCounterRef.current <= 0 || event.relatedTarget === null) {
                reset();
            }
        };

        const handleDragOver = (event: DragEvent) => {
            if (hasFiles(event)) {
                event.preventDefault();
            }
        };

        const handleDrop = (event: DragEvent) => {
            if (hasFiles(event)) {
                event.preventDefault();
            }
            reset();
        };

        document.addEventListener('dragenter', handleDragEnter);
        document.addEventListener('dragleave', handleDragLeave);
        document.addEventListener('dragover', handleDragOver);
        document.addEventListener('drop', handleDrop);
        window.addEventListener('blur', reset);

        return () => {
            reset();
            document.removeEventListener('dragenter', handleDragEnter);
            document.removeEventListener('dragleave', handleDragLeave);
            document.removeEventListener('dragover', handleDragOver);
            document.removeEventListener('drop', handleDrop);
            window.removeEventListener('blur', reset);
        };
    }, [disabled]);

    const handleZoneDrop =
        ({ accept, disabled: zoneDisabled, onDrop }: FileDropConfig) =>
        (event: React.DragEvent) => {
            event.preventDefault();
            if (zoneDisabled) {
                return;
            }
            const files = Array.from(event.dataTransfer.files).filter((file) =>
                matchesAccept(file, accept),
            );
            if (files.length > 0) {
                onDrop(files);
            }
        };

    const handleZoneDragOver =
        ({ key, disabled: zoneDisabled }: FileDropConfig) =>
        (event: React.DragEvent) => {
            if (!hasFiles(event)) {
                return;
            }
            event.preventDefault();
            // eslint-disable-next-line no-param-reassign
            event.dataTransfer.dropEffect = zoneDisabled ? 'none' : 'copy';
            setActiveZone(zoneDisabled ? undefined : key);
        };

    return (
        <div className={styles.container}>
            {children}

            {isDragging && (
                <div className={styles.backdrop}>
                    <div className={styles.zones}>
                        {configs.map((config) => (
                            <div
                                key={config.key}
                                className={joinClassNames(
                                    styles.zone,
                                    activeZone === config.key &&
                                        styles.zoneActive,
                                    config.disabled && styles.zoneDisabled,
                                )}
                                onDragOver={handleZoneDragOver(config)}
                                onDrop={handleZoneDrop(config)}
                                aria-disabled={config.disabled}
                            >
                                {config.icon && (
                                    <div className={styles.icon}>
                                        {config.icon}
                                    </div>
                                )}
                                <div className={styles.label}>
                                    {config.label}
                                </div>
                                {config.description && (
                                    <div className={styles.description}>
                                        {config.description}
                                    </div>
                                )}
                            </div>
                        ))}
                    </div>
                </div>
            )}
        </div>
    );
};
