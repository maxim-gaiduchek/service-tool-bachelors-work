import { Role, UserSearchParams, UserSortVariant } from 'features/domain/user';
import { BasePageDto } from 'features/search';

import { WorkerDto } from './worker.dto';

export type WorkersSortVariant = 'region' | 'role' | UserSortVariant;

export interface WorkersSearchParams extends UserSearchParams<WorkersSortVariant> {
    regionIds?: number[];
    roles?: Role[];
}

export interface WorkersPageDto extends BasePageDto {
    workers: WorkerDto[];
}
