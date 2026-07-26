import { Sex } from 'features/domain/user';
import {
    BaseSearchParams,
    BaseSortVariant,
    SortVariant,
} from 'features/search';

export type UserSortVariant =
    | 'fullName'
    | 'email'
    | 'phone'
    | 'sex'
    | BaseSortVariant;

export interface UserSearchParams<
    TSortVariant extends SortVariant = UserSortVariant,
> extends BaseSearchParams<TSortVariant> {
    sexes?: Sex[];
    email?: string;
    phone?: string;
}
