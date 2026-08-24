import { useCallback, useState } from 'react';

import { UploadFile } from 'antd';
import axios from 'axios';

import { MessageDocumentDto } from 'features/domain/message';

interface UploadProgress {
    percent: number;
    status: 'waiting' | 'uploading' | 'done' | 'error';
}

type ProgressByUid = Record<string, UploadProgress>;

interface UploadDocumentsParams {
    documents: MessageDocumentDto[];
}

export const useMessageDocumentsUpload = () => {
    const [progressByUid, setProgressByUid] = useState<ProgressByUid>({});
    const [isUploading, setIsUploading] = useState(false);

    const uploadDocuments = useCallback(
        async ({ documents }: UploadDocumentsParams) => {
            const uploadableDocuments = documents.filter(
                (
                    document,
                ): document is MessageDocumentDto & {
                    uploadUrl: string;
                    file: UploadFile & {
                        originFileObj: NonNullable<UploadFile['originFileObj']>;
                    };
                } => !!document.uploadUrl && !!document.file?.originFileObj,
            );

            if (!uploadableDocuments.length) {
                return;
            }

            setIsUploading(true);

            setProgressByUid(
                Object.fromEntries(
                    uploadableDocuments.map((document) => [
                        document.file.uid,
                        {
                            percent: 0,
                            status: 'waiting',
                        },
                    ]),
                ),
            );

            try {
                await uploadableDocuments.reduce<Promise<void>>(
                    async (previousUpload, { file, uploadUrl }) => {
                        await previousUpload;

                        setProgressByUid((prev) => ({
                            ...prev,
                            [file.uid]: {
                                percent: 0,
                                status: 'uploading',
                            },
                        }));

                        try {
                            await axios.put(uploadUrl, file.originFileObj, {
                                onUploadProgress: (event) => {
                                    if (!event.total) {
                                        return;
                                    }

                                    const percent = Math.round(
                                        (event.loaded / event.total) * 100,
                                    );

                                    setProgressByUid((prev) => ({
                                        ...prev,
                                        [file.uid]: {
                                            percent,
                                            status: 'uploading',
                                        },
                                    }));
                                },
                            });

                            setProgressByUid((prev) => ({
                                ...prev,
                                [file.uid]: {
                                    percent: 100,
                                    status: 'done',
                                },
                            }));
                        } catch (error) {
                            setProgressByUid((prev) => ({
                                ...prev,
                                [file.uid]: {
                                    percent: 0,
                                    status: 'error',
                                },
                            }));

                            throw error;
                        }
                    },
                    Promise.resolve(),
                );
            } finally {
                setIsUploading(false);
            }
        },
        [],
    );

    return {
        uploadDocuments,
        progressByUid,
        isUploading,
    };
};
