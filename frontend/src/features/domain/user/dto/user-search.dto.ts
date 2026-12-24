import {
    BaseSearchParams,
    BaseSortVariant,
    SortVariant,
} from 'features/search';

import { Sex } from 'features/domain/user';

export type UserSortVariant =
    | 'fullName'
    | 'email'
    | 'phone'
    | 'sex'
    | 'deleted'
    | BaseSortVariant;

export interface UserSearchParams<
    TSortVariant extends SortVariant = UserSortVariant,
> extends BaseSearchParams<TSortVariant> {
    sexes?: Sex[];
    email?: string;
    phone?: string;
    deleted?: boolean;
}
