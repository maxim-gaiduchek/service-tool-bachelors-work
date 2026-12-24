import React from 'react';

import { Button, ButtonProps } from 'antd';
import { useNavigate } from 'react-router-dom';

import { isPlainLeftClick } from 'utils/events';

export interface LinkButtonProps extends Omit<ButtonProps, 'href'> {
    to: string;
    replace?: boolean;
}

export const LinkButton: React.FC<LinkButtonProps> = ({
    to,
    replace,
    onClick,
    ...buttonProps
}) => {
    const navigate = useNavigate();

    return (
        <Button
            {...buttonProps}
            href={to}
            onClick={(event) => {
                onClick?.(event);
                if (event.defaultPrevented || !isPlainLeftClick(event)) {
                    return;
                }
                event.preventDefault();
                navigate(to, { replace });
            }}
        />
    );
};
