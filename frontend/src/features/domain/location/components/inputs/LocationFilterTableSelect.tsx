import React from 'react';

import { Form } from 'antd';

import {
    LocationTableSelect,
    LocationTableSelectProps,
} from './LocationTableSelect';

const toSearchIds = (ids?: number[]) => (ids?.length ? ids : undefined);

export const LocationFilterTableSelect: React.FC<
    Omit<LocationTableSelectProps, 'searchParams'>
> = (props) => {
    const regionIds = Form.useWatch<number[] | undefined>('regionIds');
    const companyIds = Form.useWatch<number[] | undefined>('companyIds');

    return (
        <LocationTableSelect
            {...props}
            searchParams={{
                regionIds: toSearchIds(regionIds),
                companyIds: toSearchIds(companyIds),
            }}
        />
    );
};
