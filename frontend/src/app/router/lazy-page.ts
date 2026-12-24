import { FC, lazy } from 'react';

export const lazyPage = <
    TName extends string,
    TModule extends Record<TName, FC>,
>(
    load: () => Promise<TModule>,
    name: TName,
) => lazy(async () => ({ default: (await load())[name] }));
