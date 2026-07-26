import React from 'react';

import { ErrorLayout, ErrorLayoutProps } from 'components/layout';

export const SecuredErrorPage: React.FC<ErrorLayoutProps> = (props) => (
    <ErrorLayout {...props} />
);
