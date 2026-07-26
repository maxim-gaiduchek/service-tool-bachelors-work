import React from 'react';

import { SwapRightOutlined } from '@ant-design/icons';
import { Col, Form, InputNumber, Row, Typography } from 'antd';

interface NumberRangeInputFormItemProps {
    label?: string;
    minName: string;
    maxName: string;
    placeholderMin?: string;
    placeholderMax?: string;
}

export const NumberRangeInputFormItem: React.FC<
    NumberRangeInputFormItemProps
> = ({ label, minName, maxName, placeholderMin, placeholderMax }) => (
    <>
        {label && (
            <Row>
                <Typography.Text style={{ paddingBottom: 8 }}>
                    {label}
                </Typography.Text>
            </Row>
        )}
        <Row style={{paddingBottom: 24}}>
            <Col span={11}>
                <Form.Item name={minName} noStyle>
                    <InputNumber
                        placeholder={placeholderMin || 'From'}
                        style={{ width: '100%' }}
                        min={0}
                    />
                </Form.Item>
            </Col>
            <Col
                span={2}
                style={{
                    display: 'flex',
                    justifyContent: 'center',
                    alignItems: 'center',
                }}
            >
                <SwapRightOutlined />
            </Col>
            <Col span={11}>
                <Form.Item name={maxName} noStyle>
                    <InputNumber
                        placeholder={placeholderMax || 'To'}
                        style={{ width: '100%' }}
                        min={0}
                    />
                </Form.Item>
            </Col>
        </Row>
    </>
);
