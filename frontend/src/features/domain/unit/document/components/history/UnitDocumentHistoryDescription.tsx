import React from 'react';

import { Typography } from 'antd';

import { isJsonObject } from 'features/json';

import { HistoryDto } from 'features/domain/history';

interface UnitDocumentHistoryDescriptionProps {
    history: HistoryDto;
}

export const UnitDocumentHistoryDescription: React.FC<
    UnitDocumentHistoryDescriptionProps
> = ({ history }) => {
    const change = history.changes?.[0];
    const snapshot = change?.newValue ?? change?.oldValue;
    if (!isJsonObject(snapshot)) {
        return null;
    }
    const name = typeof snapshot.name === 'string' ? snapshot.name : '';
    const fileName =
        typeof snapshot.fileName === 'string' ? snapshot.fileName : undefined;
    const link = typeof snapshot.link === 'string' ? snapshot.link : undefined;
    return (
        <Typography.Text>
            {name}
            {fileName && fileName !== name && ` (${fileName})`}
            {link && (
                <>
                    {' '}
                    <Typography.Link href={link} target="_blank" ellipsis>
                        {link}
                    </Typography.Link>
                </>
            )}
        </Typography.Text>
    );
};
