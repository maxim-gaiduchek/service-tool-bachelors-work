import React, { forwardRef, PropsWithChildren } from 'react';

import { Divider, theme, Typography } from 'antd';

export interface SystemMessageProps extends PropsWithChildren {
    withDivider?: boolean;
}

export const SystemMessage = forwardRef<
    HTMLDivElement,
    SystemMessageProps
>(
    ({ children, withDivider = false }, ref) => {
        const { token } = theme.useToken();

        const textComponent = (
            <Typography.Text
                strong
                style={{
                    background: token.colorBgBase,
                    border: `1px solid ${token.colorBorder}`,
                    boxShadow: token.boxShadowSecondary,
                    borderRadius: 16,
                    padding: '6px 10px',
                    maxWidth: '50%',
                }}
            >
                {children}
            </Typography.Text>
        );

        return (
            <div
                ref={ref}
                style={{
                    display: 'flex',
                    justifyContent: 'center',
                    padding: '12px 0',
                    width: '100%',
                }}
            >
                {withDivider ? <Divider>{textComponent}</Divider> : textComponent}
            </div>
        );
    },
);
