import React from 'react';

import { LinkOutlined } from '@ant-design/icons';
import { Input, InputProps } from 'antd';

interface LinkInputProps extends Omit<InputProps, 'value' | 'onChange'> {
    value?: string;
    onChange?: (value?: string) => void;
}

const normalizeHttps = (value?: string): string | undefined => {
    if (!value) {
        return undefined;
    }
    const trimmed = value.trim();
    if (!trimmed) {
        return undefined;
    }
    if (/^https?:\/\//i.test(trimmed)) {
        return trimmed;
    }
    return `https://${trimmed}`;
};

export const LinkInput: React.FC<LinkInputProps> = ({
    value,
    onChange,
    onBlur,
    ...props
}) => (
    <Input
        {...props}
        prefix={<LinkOutlined />}
        type="url"
        value={value}
        onChange={(e) => {
            onChange?.(e.target.value);
        }}
        onBlur={(e) => {
            onChange?.(normalizeHttps(e.target.value));
            onBlur?.(e);
        }}
    />
);
