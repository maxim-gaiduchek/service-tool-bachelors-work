import React from 'react';

import { EntityBadge, EntityBadgeProps } from 'components/text';

import { ModelBaseInfoDto } from 'features/domain/model';

interface ModelBadgeProps extends Omit<
    EntityBadgeProps,
    'deleted' | 'children'
> {
    model: Pick<ModelBaseInfoDto, 'name'> &
        Partial<Pick<ModelBaseInfoDto, 'deleted'>>;
}

export const ModelBadge: React.FC<ModelBadgeProps> = ({
    model: { name, deleted },
    ...badgeProps
}) => (
    <EntityBadge deleted={deleted} {...badgeProps}>
        {name}
    </EntityBadge>
);
