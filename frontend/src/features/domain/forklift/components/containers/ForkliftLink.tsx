import React from 'react';

import { PATHS } from 'app/router';
import { ForkliftDto } from 'features/domain/forklift';
import { UnitBaseInfoDto, UnitDto } from 'features/domain/unit';

import { LinkText } from 'components/text';

interface ForkliftLinkProps {
    forklift: ForkliftDto | UnitDto | UnitBaseInfoDto;
}

export const ForkliftLink: React.FC<ForkliftLinkProps> = ({
    forklift: { id, model, serialNumber },
}) => (
    <LinkText to={PATHS.FORKLIFTS.DETAIL(id)}>
        {model} #{serialNumber}
    </LinkText>
);
