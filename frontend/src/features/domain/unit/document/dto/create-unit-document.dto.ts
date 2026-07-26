import { UploadFile } from 'antd';

export interface CreateUnitDocumentDto {
    name: string;
    description?: string;
    link?: string;
    files?: UploadFile[];
}
