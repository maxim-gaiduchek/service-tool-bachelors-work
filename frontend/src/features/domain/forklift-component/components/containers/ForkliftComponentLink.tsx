import React from 'react';

import { PATHS } from 'app/router';
import { ForkliftComponentDto } from 'features/domain/forklift-component';
import { UnitBaseInfoDto, UnitDto } from 'features/domain/unit';

import { LinkText } from 'components/text';

interface ForkliftComponentLinkProps {
    forkliftComponent: ForkliftComponentDto | UnitDto | UnitBaseInfoDto;
}

export const ForkliftComponentLink: React.FC<ForkliftComponentLinkProps> = ({
    forkliftComponent: { id, model, serialNumber, deleted },
}) => (
    <LinkText to={PATHS.FORKLIFTS.ATTACHMENTS.DETAIL(id)} deleted={deleted}>
        {model} #{serialNumber}
    </LinkText>
);
