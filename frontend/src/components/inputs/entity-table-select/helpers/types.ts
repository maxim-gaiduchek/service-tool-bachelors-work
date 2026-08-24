import { IdDto } from 'features/common';

import { UseModalHook } from 'components/modal';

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

export interface UseEntityTableSelectModalProps<TEntity extends IdDto> {
    values?: TEntity[];
    onSelect: (values: TEntity[]) => Promise<void>;
    multiple?: boolean;
}

export type UseEntityTableSelectModalResult = UseModalHook;

export type UseEntityTableSelectModal<TEntity extends IdDto> = (
    props: UseEntityTableSelectModalProps<TEntity>,
) => UseEntityTableSelectModalResult;

export const EMPTY_ENTITIES: never[] = [];
