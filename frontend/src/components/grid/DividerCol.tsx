import React from 'react';

import { Col, ColProps, Divider } from 'antd';

export const DividerCol: React.FC<ColProps> = (props) => {
  return (
      <Col
          flex="none"
          style={{
              display: 'flex',
              justifyContent: 'center',
          }}
          {...props}
      >
          <Divider vertical style={{ height: '100%' }} />
      </Col>
  );
}
