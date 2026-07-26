import React, { ReactNode } from 'react';

import { LinkOutlined } from '@ant-design/icons';
import { Link, LinkProps } from 'react-router-dom';

interface LinkIconProps {
    icon?: ReactNode;
}

export const LinkIcon: React.FC<Pick<LinkProps, 'to'> & LinkIconProps> = ({
    to,
    icon = <LinkOutlined />,
}) => <Link to={to}>{icon}</Link>;
