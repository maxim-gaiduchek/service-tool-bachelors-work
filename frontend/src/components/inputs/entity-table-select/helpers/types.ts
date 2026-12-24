import { UseModalHook } from 'components/modal';

import { IdDto } from 'features/common';

export type EntityTableSelectSingleValue<TEntity extends IdDto> =
    | number
    | IdDto
    | TEntity
    | undefined;

export type EntityTableSelectMultipleValue<TEntity extends IdDto> =
    | number[]
    | IdDto[]
    | TEntity[]
    | undefined;

export type EntityTableSelectValue<TEntity extends IdDto> =
    | EntityTableSelectSingleValue<TEntity>
    | EntityTableSelectMultipleValue<TEntity>;

export type EntityTableSelectValueType = 'number' | 'idDto' | 'entity';

export interface UseEntityTableSelectModalProps<
    TEntity extends IdDto,
    TSearchParams extends object = object,
> {
    values?: TEntity[];
    onSelect: (values: TEntity[]) => Promise<void>;
    multiple?: boolean;
    searchParams?: TSearchParams;
}

export type UseEntityTableSelectModalResult = UseModalHook;

export type UseEntityTableSelectModal<
    TEntity extends IdDto,
    TSearchParams extends object = object,
> = (
    props: UseEntityTableSelectModalProps<TEntity, TSearchParams>,
) => UseEntityTableSelectModalResult;

export const EMPTY_ENTITIES: never[] = [];
