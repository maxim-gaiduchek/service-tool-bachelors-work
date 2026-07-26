import React from 'react';

import { Button, ButtonProps } from 'antd';

export type SubmitButtonProps = Omit<ButtonProps, 'htmlType'>;

export const SubmitButton: React.FC<SubmitButtonProps> = (
    buttonProps: SubmitButtonProps,
) => <Button type="primary" {...buttonProps} htmlType="submit" />;
