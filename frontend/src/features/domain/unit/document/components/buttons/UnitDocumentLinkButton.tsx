import React from 'react';

import { FileOutlined, LinkOutlined } from '@ant-design/icons';
import { Button } from 'antd';

import { UnitDocumentDto } from 'features/domain/unit/document';

interface UnitDocumentLinkButtonProps {
    unitDocument: UnitDocumentDto;
}

export const UnitDocumentLinkButton: React.FC<UnitDocumentLinkButtonProps> = ({
    unitDocument,
}) => {
    const icon =
        unitDocument.type === 'DOCUMENT' ? <FileOutlined /> : <LinkOutlined />;
    return (
        <Button
            type="primary"
            size="large"
            icon={icon}
            href={unitDocument.link}
            target="_blank"
        />
    );
};
