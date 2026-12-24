import React from 'react';

import { isObject, isString } from 'features/common';
import { JsonValue } from 'features/json';

import { ModelBadge } from 'features/domain/model';

interface HistoryModelValueProps {
    value: JsonValue | undefined;
    old: boolean;
}

export const HistoryModelValue: React.FC<HistoryModelValueProps> = ({
    value,
    old,
}) => {
    const type = old ? 'secondary' : undefined;
    if (isString(value) && value.length > 0) {
        return <ModelBadge model={{ name: value }} type={type} />;
    }
    if (isObject(value) && isString(value.name)) {
        return (
            <ModelBadge
                model={{ name: value.name, deleted: value.deleted === true }}
                type={type}
            />
        );
    }
    return '-';
};
