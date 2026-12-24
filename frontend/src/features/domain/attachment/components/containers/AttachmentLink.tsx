import React from 'react';

import { PATHS } from 'app/router';

import { EntityBadge } from 'components/text';

import { formatUnitTitle, UnitLinkInfo } from 'features/domain/unit';

interface AttachmentLinkProps {
    attachment: UnitLinkInfo;
}

export const AttachmentLink: React.FC<AttachmentLinkProps> = ({
    attachment,
}) => (
    <EntityBadge
        to={PATHS.TRUCKS.ATTACHMENTS.DETAIL(attachment.id)}
        deleted={attachment.deleted}
    >
        {formatUnitTitle(attachment)}
    </EntityBadge>
);
