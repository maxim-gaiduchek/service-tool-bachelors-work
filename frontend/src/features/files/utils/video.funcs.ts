import { getBase64FromFile } from './funcs';

export interface VideoMetadata {
    width?: number;
    height?: number;
    duration?: number;
    poster?: Blob;
}

const VIDEO_METADATA_TIMEOUT_MS = 15000;
const VIDEO_POSTER_MAX_SIZE = 1280;
const VIDEO_POSTER_TIME = 0.1;
const VIDEO_POSTER_TYPE = 'image/jpeg';
const VIDEO_POSTER_QUALITY = 0.8;

const captureVideoFrame = (
    video: HTMLVideoElement,
): Promise<Blob | undefined> =>
    new Promise((resolve) => {
        const scale = Math.min(
            VIDEO_POSTER_MAX_SIZE / video.videoWidth,
            VIDEO_POSTER_MAX_SIZE / video.videoHeight,
            1,
        );
        const canvas = document.createElement('canvas');
        canvas.width = Math.round(video.videoWidth * scale);
        canvas.height = Math.round(video.videoHeight * scale);
        const context = canvas.getContext('2d');
        if (!context || !canvas.width || !canvas.height) {
            resolve(undefined);
            return;
        }
        context.drawImage(video, 0, 0, canvas.width, canvas.height);
        canvas.toBlob(
            (blob) => resolve(blob ?? undefined),
            VIDEO_POSTER_TYPE,
            VIDEO_POSTER_QUALITY,
        );
    });

const readDuration = (video: HTMLVideoElement) =>
    Number.isFinite(video.duration) && video.duration > 0
        ? video.duration
        : undefined;

export const getVideoMetadata = (file: Blob): Promise<VideoMetadata> =>
    new Promise((resolve, reject) => {
        const video = document.createElement('video');
        const url = URL.createObjectURL(file);
        let metadata: VideoMetadata = {};
        let timeout: number | undefined;

        const finish = (result?: VideoMetadata) => {
            window.clearTimeout(timeout);
            video.removeAttribute('src');
            video.load();
            URL.revokeObjectURL(url);
            if (result) {
                resolve(result);
            } else {
                reject(new Error('Failed to read video'));
            }
        };
        const finishWithMetadata = () =>
            finish(metadata.duration ? metadata : undefined);

        timeout = window.setTimeout(
            finishWithMetadata,
            VIDEO_METADATA_TIMEOUT_MS,
        );
        video.muted = true;
        video.playsInline = true;
        video.preload = 'metadata';
        video.onloadedmetadata = () => {
            metadata = {
                width: video.videoWidth || undefined,
                height: video.videoHeight || undefined,
                duration: readDuration(video),
            };
            if (!video.videoWidth || !video.videoHeight) {
                finish(metadata);
                return;
            }
            video.currentTime = Math.min(
                VIDEO_POSTER_TIME,
                (metadata.duration ?? 0) / 2,
            );
        };
        video.onseeked = () => {
            captureVideoFrame(video)
                .then((poster) => finish({ ...metadata, poster }))
                .catch(() => finish(metadata));
        };
        video.onerror = finishWithMetadata;
        video.src = url;
    });

export const getVideoPosterDataUrl = async (file: Blob): Promise<string> => {
    const { poster } = await getVideoMetadata(file);
    return poster ? getBase64FromFile(poster) : '';
};
