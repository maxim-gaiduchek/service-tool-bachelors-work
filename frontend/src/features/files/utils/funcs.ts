import type { UploadFile } from 'antd';

type RcFile = NonNullable<UploadFile['originFileObj']>;

export const getBase64FromFile = (file: Blob): Promise<string> =>
    new Promise((resolve, reject) => {
        const reader = new FileReader();
        reader.readAsDataURL(file);
        reader.onload = () => resolve(reader.result as string);
        reader.onerror = () => reject(new Error('File read error'));
    });

export const getImageDimensions = (
    file: File,
): Promise<{ width: number; height: number }> =>
    new Promise((resolve, reject) => {
        const image = new Image();
        const url = URL.createObjectURL(file);

        image.onload = () => {
            resolve({
                width: image.naturalWidth,
                height: image.naturalHeight,
            });
            URL.revokeObjectURL(url);
        };

        image.onerror = () => {
            URL.revokeObjectURL(url);
            reject(new Error('Failed to load image'));
        };

        image.src = url;
    });

export const matchesAccept = (file: File, accept: string | undefined) => {
    if (!accept || accept === '*') {
        return true;
    }
    const fileName = file.name.toLowerCase();
    const mimeType = file.type.toLowerCase();
    return accept
        .split(',')
        .map((type) => type.trim().toLowerCase())
        .some((type) => {
            if (type.startsWith('.')) {
                return fileName.endsWith(type);
            }
            if (type.endsWith('/*')) {
                return mimeType.startsWith(type.slice(0, -1));
            }
            return mimeType === type;
        });
};

export const createUploadFile = (file: File): UploadFile => {
    const uid = crypto.randomUUID();
    return {
        uid,
        name: file.name,
        size: file.size,
        type: file.type,
        lastModified: file.lastModified,
        status: 'done',
        originFileObj: Object.assign(file, { uid }) as RcFile,
    };
};
