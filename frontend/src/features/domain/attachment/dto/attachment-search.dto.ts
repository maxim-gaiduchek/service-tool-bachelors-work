import { BasePageDto } from 'features/search';

import { UnitsSearchParams, UnitsSortVariant } from 'features/domain/unit';

import { AttachmentDto } from './attachment.dto';

export type AttachmentsSortVariant = 'truck' | UnitsSortVariant;

export interface AttachmentsSearchParams extends UnitsSearchParams<AttachmentsSortVariant> {
    truckIds?: number[];
}

export interface AttachmentsPageDto extends BasePageDto {
    attachments: AttachmentDto[];
}
